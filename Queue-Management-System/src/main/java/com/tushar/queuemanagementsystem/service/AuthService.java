package com.tushar.queuemanagementsystem.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tushar.queuemanagementsystem.common.ApiException;
import com.tushar.queuemanagementsystem.config.AppProperties;
import com.tushar.queuemanagementsystem.dtos.auth.AuthResponse;
import com.tushar.queuemanagementsystem.dtos.auth.OtpSentResponse;
import com.tushar.queuemanagementsystem.dtos.auth.SendOtpRequest;
import com.tushar.queuemanagementsystem.dtos.auth.VerifyOtpRequest;
import com.tushar.queuemanagementsystem.model.UserAccount;
import com.tushar.queuemanagementsystem.model.enums.UserRole;
import com.tushar.queuemanagementsystem.repository.UserAccountRepository;
import com.tushar.queuemanagementsystem.security.JwtService;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final Map<String, OtpRecord> otpMemoryStore = new ConcurrentHashMap<>();
    private final Map<String, Integer> otpRateMemoryStore = new ConcurrentHashMap<>();

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StringRedisTemplate redisTemplate;
    private final MockSmsService mockSmsService;
    private final AppProperties appProperties;

    public AuthService(UserAccountRepository userAccountRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       StringRedisTemplate redisTemplate,
                       MockSmsService mockSmsService,
                       AppProperties appProperties) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.redisTemplate = redisTemplate;
        this.mockSmsService = mockSmsService;
        this.appProperties = appProperties;
    }

    public OtpSentResponse sendOtp(SendOtpRequest request) {
        String phone = request.phone().trim();
        enforceRateLimit(phone);

        String otp = String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1_000_000));
        storeOtp(phone, otp);

        mockSmsService.sendOtp(phone, otp);
        return new OtpSentResponse(
                phone,
                (int) appProperties.getAuth().getOtpTtlSeconds(),
                appProperties.getAuth().getMaxOtpPerWindow(),
                "OTP sent successfully"
        );
    }

    @Transactional
    public AuthResponse verifyOtp(VerifyOtpRequest request) {
        String phone = request.phone().trim();
        String storedOtpHash = readOtpHash(phone);
        if (storedOtpHash == null) {
            throw new ApiException("OTP expired or not requested");
        }

        String providedHash = hashOtp(request.otp());
        if (!storedOtpHash.equals(providedHash)) {
            throw new ApiException("Invalid OTP");
        }

        clearOtp(phone);

        UserAccount user = userAccountRepository.findByPhone(phone)
                .orElseGet(() -> createNewOtpUser(request, phone));

        if ((user.getFullName() == null || user.getFullName().isBlank()) && request.fullName() != null && !request.fullName().isBlank()) {
            user.setFullName(request.fullName().trim());
            user = userAccountRepository.save(user);
        }

        return buildResponse(user);
    }

    private AuthResponse buildResponse(UserAccount user) {
        String token = jwtService.generateToken(
                user.getPhone(),
                Map.of(
                        "role", user.getRole().name(),
                        "uid", user.getId()
                )
        );

        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getPhone(),
                user.getFullName(),
                user.getRole()
        );
    }

    private void enforceRateLimit(String phone) {
        String rateKey = rateKey(phone);
        try {
            Long count = redisTemplate.opsForValue().increment(rateKey);
            if (count != null && count == 1L) {
                redisTemplate.expire(rateKey, Duration.ofSeconds(appProperties.getAuth().getOtpWindowSeconds()));
            }

            if (count != null && count > appProperties.getAuth().getMaxOtpPerWindow()) {
                throw new ApiException("OTP request limit reached. Please try again later.");
            }
            return;
        } catch (RuntimeException ex) {
            log.warn("Redis unavailable for OTP rate limiting; using in-memory fallback for phone {}", phone, ex);
        }

        int count = otpRateMemoryStore.getOrDefault(phone, 0) + 1;
        otpRateMemoryStore.put(phone, count);
        if (count > appProperties.getAuth().getMaxOtpPerWindow()) {
            throw new ApiException("OTP request limit reached. Please try again later.");
        }
    }

    private void storeOtp(String phone, String otp) {
        try {
            redisTemplate.opsForValue().set(
                    otpKey(phone),
                    hashOtp(otp),
                    Duration.ofSeconds(appProperties.getAuth().getOtpTtlSeconds())
            );
            return;
        } catch (RuntimeException ex) {
            log.warn("Redis unavailable for OTP storage; using in-memory fallback for phone {}", phone, ex);
        }

        otpMemoryStore.put(
                phone,
                new OtpRecord(hashOtp(otp), System.currentTimeMillis() + Duration.ofSeconds(appProperties.getAuth().getOtpTtlSeconds()).toMillis())
        );
    }

    private String readOtpHash(String phone) {
        try {
            String stored = redisTemplate.opsForValue().get(otpKey(phone));
            if (stored != null) {
                return stored;
            }
        } catch (RuntimeException ex) {
            log.warn("Redis unavailable while reading OTP for phone {}; using in-memory fallback", phone, ex);
        }

        OtpRecord record = otpMemoryStore.get(phone);
        if (record == null || record.expiresAt() <= System.currentTimeMillis()) {
            otpMemoryStore.remove(phone);
            return null;
        }
        return record.hashedOtp();
    }

    private void clearOtp(String phone) {
        try {
            redisTemplate.delete(otpKey(phone));
            redisTemplate.delete(rateKey(phone));
        } catch (RuntimeException ex) {
            log.warn("Redis unavailable while clearing OTP state for phone {}", phone, ex);
        }
        otpMemoryStore.remove(phone);
        otpRateMemoryStore.remove(phone);
    }

    private UserAccount createNewOtpUser(VerifyOtpRequest request, String phone) {
        UserAccount user = new UserAccount();
        String defaultName = (request.fullName() == null || request.fullName().isBlank())
                ? "Citizen " + phone.substring(phone.length() - 4)
                : request.fullName().trim();
        user.setFullName(defaultName);
        user.setPhone(phone);
        user.setEmail(phone + "@otp.local");
        user.setPasswordHash(passwordEncoder.encode("otp-login-user"));
        user.setRole(UserRole.USER);
        user.setEnabled(true);
        return userAccountRepository.save(user);
    }

    private String otpKey(String phone) {
        return "qms:auth:otp:" + phone;
    }

    private String rateKey(String phone) {
        return "qms:auth:otp:rate:" + phone;
    }

    private String hashOtp(String otp) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(otp.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(hashed.length * 2);
            for (byte value : hashed) {
                builder.append(String.format("%02x", value));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not supported", e);
        }
    }

    private record OtpRecord(String hashedOtp, long expiresAt) {
    }
}


