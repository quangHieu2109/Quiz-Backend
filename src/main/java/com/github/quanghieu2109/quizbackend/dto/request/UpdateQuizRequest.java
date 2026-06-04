package com.github.quanghieu2109.quizbackend.dto.request;

import com.github.quanghieu2109.quizbackend.enums.Difficulty;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateQuizRequest {
    long id;
    String description;
    String name;
    Difficulty difficulty;
    MultipartFile quizImage;
}
