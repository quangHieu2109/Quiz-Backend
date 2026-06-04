package com.github.quanghieu2109.quizbackend.controller;

import com.github.quanghieu2109.quizbackend.dto.request.CreateQuestionReq;
import com.github.quanghieu2109.quizbackend.dto.request.DeleteQuestionRequest;
import com.github.quanghieu2109.quizbackend.dto.request.UpdateQuestionReq;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.service.QuestionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,  makeFinal = true)
@RestController
public class QuestionController {
    QuestionService questionService;
    @PostMapping("/question")
    public ApiResponse createQuestion(@ModelAttribute CreateQuestionReq question) {
        return questionService.createQuestion(question);
    }
    @PutMapping("/question")
    public ApiResponse updateQuestion(@ModelAttribute UpdateQuestionReq question) {
        return questionService.updateQuestion(question);
    }
    @DeleteMapping("/question")
    public ApiResponse deleteQuestion(@ModelAttribute DeleteQuestionRequest request) {
        return questionService.deleteQuestion(request);
    }
    @GetMapping("/question/{quesId}")
    public ApiResponse getQuestion(@PathVariable("quesId") long quesId) {
        return questionService.getById(quesId);
    }
    @GetMapping("/questions-by-quiz")
    public ApiResponse getQuestionByQuiz(@RequestParam("quizId") long quizId) {
        return questionService.getByQuiz(quizId);
    }
}
