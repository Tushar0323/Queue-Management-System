package com.tushar.queuemanagementsystem.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.tushar.queuemanagementsystem.config.AppProperties;
import com.tushar.queuemanagementsystem.dtos.auth.OtpSentResponse;
import com.tushar.queuemanagementsystem.dtos.auth.SendOtpRequest;
import com.tushar.queuemanagementsystem.repository.UserAccountRepository;
import com.tushar.queuemanagementsystem.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private MockSmsService mockSmsService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        AppProperties appProperties = new AppProperties();
        appProperties.getAuth().setOtpTtlSeconds(300L);
        appProperties.getAuth().setMaxOtpPerWindow(3);
        appProperties.getAuth().setOtpWindowSeconds(600L);

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doThrow(new DataAccessResourceFailureException("Redis down")).when(valueOperations)
                .set(anyString(), anyString(), any());
        when(valueOperations.increment(anyString())).thenThrow(new DataAccessResourceFailureException("Redis down"));

        authService = new AuthService(
                userAccountRepository,
                passwordEncoder,
                jwtService,
                redisTemplate,
                mockSmsService,
                appProperties
        );
    }

    @Test
    void sendOtp_shouldSucceedWhenRedisIsUnavailable() {
        OtpSentResponse response = authService.sendOtp(new SendOtpRequest("9876543210"));

        assertNotNull(response);
        assertEquals("9876543210", response.phone());
        verify(mockSmsService).sendOtp(eq("9876543210"), anyString());
    }
}
