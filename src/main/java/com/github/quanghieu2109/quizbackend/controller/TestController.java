package com.github.quanghieu2109.quizbackend.controller;

import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.exception.AppException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestController {
    @GetMapping("/app")
    public ResponseEntity<ApiResponse> app () {
       throw new AppException();
    }
    @GetMapping("/run-time")
    public ResponseEntity<ApiResponse> runTime () {
        throw new RuntimeException("Runtime....");
    }
}
