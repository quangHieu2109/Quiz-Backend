package com.github.quanghieu2109.quizbackend.dto.response;

import com.github.quanghieu2109.quizbackend.entity.QuizHistory;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QuizHistoryResponse {
    long id;
    long participant_id;
    long quiz_id;
    int total_questions;
    int total_correct;
    QuizHistoryRes quizHistory;
    Instant createdAt;
    Instant updatedAt;
    Instant deletedAt;

public QuizHistoryResponse(QuizHistory quizHistory) {
    this.id = quizHistory.getId();
    this.participant_id = quizHistory.getUser().getId();
    this.quiz_id = quizHistory.getQuiz().getId();
    this.total_questions = quizHistory.getTotal_questions();
    this.total_correct = quizHistory.getTotal_correct();
    this.createdAt = quizHistory.getCreatedAt();
    this.updatedAt = quizHistory.getUpdatedAt();
    this.deletedAt = quizHistory.getDeletedAt();
    this.quizHistory = QuizHistoryRes.builder()
            .id(quizHistory.getQuiz().getId())
            .name(quizHistory.getQuiz().getName())
            .description(quizHistory.getQuiz().getDescription())
            .build();
}



}
@Builder
class QuizHistoryRes {
    long id;
    String name;
    String description;
}