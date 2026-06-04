package com.github.quanghieu2109.quizbackend.mapper;

import com.github.quanghieu2109.quizbackend.dto.request.CreateQuizRequest;
import com.github.quanghieu2109.quizbackend.dto.request.UpdateQuizRequest;
import com.github.quanghieu2109.quizbackend.dto.response.QuizResponse;
import com.github.quanghieu2109.quizbackend.entity.Quiz;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List; // Import List

@Mapper(componentModel = "spring")
public interface QuizMapper {
    @Mapping(target = "quizImage", ignore = true)
    Quiz createQuiz(CreateQuizRequest request);
    @Mapping(target = "quizImage", ignore = true)
    Quiz updateQuiz(UpdateQuizRequest request);

    QuizResponse toQuizResponse(Quiz quiz);

    // Thêm phương thức để map danh sách Quiz sang danh sách QuizResponse
    List<QuizResponse> toQuizResponseList(List<Quiz> quizzes);
}
