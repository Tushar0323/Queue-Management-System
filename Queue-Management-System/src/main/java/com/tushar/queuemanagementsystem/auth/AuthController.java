package com.tushar.queuemanagementsystem.auth;

import com.tushar.queuemanagementsystem.auth.dto.AuthResponse;
import com.tushar.queuemanagementsystem.auth.dto.OtpSentResponse;
import com.tushar.queuemanagementsystem.auth.dto.SendOtpRequest;
import com.tushar.queuemanagementsystem.auth.dto.VerifyOtpRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/send-otp")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public OtpSentResponse sendOtp(@Valid @RequestBody SendOtpRequest request) {
        return authService.sendOtp(request);
    }

    @PostMapping("/verify-otp")
    public AuthResponse verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return authService.verifyOtp(request);
    }
}
