package com.github.quanghieu2109.quizbackend.dto.response;

import com.github.quanghieu2109.quizbackend.entity.Question;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QuestionResponse {
    long id;
    String description;
    String image;
    List<AnswerResponse> answers;
    Instant createdAt;
    Instant updatedAt;
    Instant deletedAt;
    public QuestionResponse(Question question) {
        this.id = question.getId();
        this.description = question.getDescription();
        this.image = question.getQuestionImage();
        this.answers = new ArrayList<>();
        this.createdAt = question.getCreatedAt();
        this.updatedAt = question.getUpdatedAt();
        this.deletedAt = question.getDeletedAt();
    }
}
