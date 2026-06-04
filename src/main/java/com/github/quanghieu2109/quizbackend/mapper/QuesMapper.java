package com.github.quanghieu2109.quizbackend.mapper;

import com.github.quanghieu2109.quizbackend.dto.response.CreateQuestionResponse;
import com.github.quanghieu2109.quizbackend.dto.response.QuizResponse;
import com.github.quanghieu2109.quizbackend.entity.Question;
import com.github.quanghieu2109.quizbackend.entity.Quiz;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")

public interface QuesMapper {
    CreateQuestionResponse toQuesResponse(Question ques);

}
