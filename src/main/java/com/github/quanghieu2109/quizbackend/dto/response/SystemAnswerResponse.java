package com.github.quanghieu2109.quizbackend.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SystemAnswerResponse {
    long id;
    @JsonIgnore
    long question_id;
    @JsonProperty("correct_answer") // Thư viện Jackson sẽ tự đổi tên trường này thành correct_answer khi trả về JSON
    private boolean correctAnswer;
    String description;
}
