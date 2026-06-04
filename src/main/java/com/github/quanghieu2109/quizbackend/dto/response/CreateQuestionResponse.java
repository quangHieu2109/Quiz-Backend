package com.github.quanghieu2109.quizbackend.dto.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateQuestionResponse {
    long id;
    long quiz_id;
    String description;
    Instant createdAt;
    Instant updatedAt;
    Instant deletedAt;
}
