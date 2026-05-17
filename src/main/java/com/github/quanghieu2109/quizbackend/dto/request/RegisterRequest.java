package com.github.quanghieu2109.quizbackend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RegisterRequest {
    @Email(message = "EMAIL_INVALID_FORMAT")
    String email;
    @NotBlank(message = "NOT_NULL_FIELD_{username}")
    String username;
    @NotBlank(message = "NOT_NULL_FIELD_{password}")
    String password;
}
