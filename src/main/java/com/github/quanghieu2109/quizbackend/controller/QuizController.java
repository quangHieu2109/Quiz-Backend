package com.github.quanghieu2109.quizbackend.controller;

import com.github.quanghieu2109.quizbackend.dto.request.AssigQuizRequest;
import com.github.quanghieu2109.quizbackend.dto.request.CreateQuizRequest;
import com.github.quanghieu2109.quizbackend.dto.request.QuizSubmitRequest;
import com.github.quanghieu2109.quizbackend.dto.request.UpdateQuizRequest;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.service.QuizService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,  makeFinal = true)
@RestController
public class QuizController {
    QuizService quizService;
    @GetMapping("/quiz/{quizId}")
    public ApiResponse getQuiz(@PathVariable long quizId) {
        return quizService.getById(quizId);
    }
    @PostMapping("/quiz")
    public ApiResponse createQuiz(@ModelAttribute CreateQuizRequest request){
        return quizService.createQuiz(request);
    }
    @PutMapping("/quiz")
    public ApiResponse updateQuiz(@Valid @ModelAttribute UpdateQuizRequest request){
        return quizService.updateQuiz(request);
    }
    @DeleteMapping("/quiz/{quizId}")
    public ApiResponse deleteQuiz(@PathVariable("quizId") Long quizId){
        return quizService.deleteQuiz(quizId);
    }
    @PostMapping("/quiz-assign-to-user")
    public ApiResponse assingQuizToUser(@ModelAttribute AssigQuizRequest request) {
        return quizService.assingQuiz(request);
    }
    @PostMapping("/quiz-submit")
    public ApiResponse submitAnswers(@RequestBody QuizSubmitRequest request) {
        return quizService.submitAnswer(request);
    }
}
