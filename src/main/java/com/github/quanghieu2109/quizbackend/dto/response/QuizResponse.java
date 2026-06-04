package com.github.quanghieu2109.quizbackend.dto.response;

import com.github.quanghieu2109.quizbackend.entity.Answer;
import com.github.quanghieu2109.quizbackend.entity.Quiz;
import com.github.quanghieu2109.quizbackend.enums.Difficulty;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QuizResponse {
    long id;
    String description;
    String name;
    Difficulty difficulty;
    String image;
    List<QuestionResponse> questions;
    Instant createdAt;
    Instant updatedAt;
    Instant deletedAt;
    public QuizResponse(Quiz quiz) {
        this.id = quiz.getId();
        this.description = quiz.getDescription();
        this.name = quiz.getName();
        this.difficulty = quiz.getDifficulty();
        this.image = quiz.getQuizImage();
        this.questions = new ArrayList<>();
        this.createdAt = quiz.getCreatedAt();
        this.updatedAt = quiz.getUpdatedAt();
        this.deletedAt = quiz.getDeletedAt();
    }
}
