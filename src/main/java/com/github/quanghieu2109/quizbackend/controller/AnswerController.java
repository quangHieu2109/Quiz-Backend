package com.github.quanghieu2109.quizbackend.controller;

import com.github.quanghieu2109.quizbackend.dto.request.CreateAnswerRequest;
import com.github.quanghieu2109.quizbackend.dto.request.QuizSubmitRequest;
import com.github.quanghieu2109.quizbackend.dto.request.UpdateAnswerRequest;
import com.github.quanghieu2109.quizbackend.dto.response.AnswerResponse;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.service.AnswerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class AnswerController {

    private final AnswerService answerService;

    @PostMapping("/answer")
    public ApiResponse createAnswer(@ModelAttribute @Valid CreateAnswerRequest request) {
        return answerService.createAnswer(request);
    }

    @PutMapping("/answer")
    public ApiResponse updateAnswer(@ModelAttribute @Valid UpdateAnswerRequest request) {
        return answerService.updateAnswer(request);
    }

    @DeleteMapping("/answer/{id}")
    public ApiResponse<String> deleteAnswer(@PathVariable long id) {
        return answerService.deleteAnswer(id);
    }
    @PostMapping("/quiz-submit")
    public ApiResponse submitAnswers(@RequestBody QuizSubmitRequest request) {
        return answerService.submitAnswer(request);
    }
}
