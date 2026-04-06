package com.tushar.queuemanagementsystem.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.tushar.queuemanagementsystem.dtos.auth.AuthResponse;
import com.tushar.queuemanagementsystem.dtos.auth.OtpSentResponse;
import com.tushar.queuemanagementsystem.dtos.auth.SendOtpRequest;
import com.tushar.queuemanagementsystem.dtos.auth.VerifyOtpRequest;
import com.tushar.queuemanagementsystem.service.AuthService;

import jakarta.validation.Valid;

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


