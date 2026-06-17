package com.github.quanghieu2109.quizbackend.mapper;

import com.github.quanghieu2109.quizbackend.dto.request.CreateAnswerRequest;
import com.github.quanghieu2109.quizbackend.dto.request.UpdateAnswerRequest;
import com.github.quanghieu2109.quizbackend.dto.response.AnswerResponse;
import com.github.quanghieu2109.quizbackend.entity.Answer;
import com.github.quanghieu2109.quizbackend.entity.Question; // Cần import Question để ánh xạ question.id

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AnswerMapper {

    @Mapping(target = "question", ignore = true) // Service sẽ thiết lập Question entity dựa trên question_id
    @Mapping(target = "id", ignore = true) // ID được tạo bởi DB
    @Mapping(target = "createdAt", ignore = true) // Được xử lý bởi BaseEntity/DB
    @Mapping(target = "updatedAt", ignore = true) // Được xử lý bởi BaseEntity/DB
    @Mapping(target = "deletedAt", ignore = true) // Được xử lý bởi BaseEntity/DB
    Answer createAnswer(CreateAnswerRequest request);


    @Mapping(target = "question", ignore = true) // Service sẽ thiết lập Question entity dựa trên question_id
    @Mapping(target = "createdAt", ignore = true) // Được xử lý bởi BaseEntity/DB
    @Mapping(target = "updatedAt", ignore = true) // Được xử lý bởi BaseEntity/DB
    @Mapping(target = "deletedAt", ignore = true) // Được xử lý bởi BaseEntity/DB
    Answer updateAnswer(UpdateAnswerRequest request);

    @Mapping(source = "answer.question.id", target = "question_id")
    AnswerResponse toAnswerResponse(Answer answer);

    List<AnswerResponse> toAnswerResponseList(List<Answer> answers);
}
