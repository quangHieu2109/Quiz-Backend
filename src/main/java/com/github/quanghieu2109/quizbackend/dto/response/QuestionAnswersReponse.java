package com.github.quanghieu2109.quizbackend.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QuestionAnswersReponse {
    long questionId;
    boolean isCorrect;
    List<Long> userAnswers;
    List<SystemAnswers> systemAnswers;

}
