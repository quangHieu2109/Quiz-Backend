package com.github.quanghieu2109.quizbackend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QuizData {
    long questionId;
    @JsonProperty("isCorrect")
    boolean isCorrect;
    List<Long> userAnswers;
    List<SystemAnswerResponse> systemAnswers;

}