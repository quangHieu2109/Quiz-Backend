package com.github.quanghieu2109.quizbackend.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AnswerResponse {
    long id;
    long question_id;
    boolean correct_answer;
    String description;
    Instant updatedAt;
    Instant createdAt;
    Instant deletedAt;
}
