package com.github.quanghieu2109.quizbackend.controller;

import com.github.quanghieu2109.quizbackend.dto.request.LoginRequest;
import com.github.quanghieu2109.quizbackend.dto.request.RefreshTokenRequest;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.dto.response.LoginResponse;
import com.github.quanghieu2109.quizbackend.service.AuthService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,  makeFinal = true)
public class AuthController {
    AuthService authService;
    @PostMapping("/login")
    public ApiResponse login(@Valid @ModelAttribute LoginRequest request){
        return authService.login(request);
    }
    @PostMapping("/refresh-token")
    public ApiResponse refreshToken(@Valid @ModelAttribute RefreshTokenRequest request){
        return authService.refreshToken(request);
    }
    @GetMapping("/check-token")
    public void check() {
        authService.processQuizLogic();
    }
}
