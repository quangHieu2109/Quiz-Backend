package com.github.quanghieu2109.quizbackend.dto.request;

import com.github.quanghieu2109.quizbackend.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
public class AddParticipantRequest {
    @NotBlank(message = "NOT_NULL_FIELD_{username}")
    String username;
    @Email(message = "EMAIL_INVALID_FORMAT")
    String email;
    @NotBlank(message = "NOT_NULL_FIELD_{username}")
    String password;
    MultipartFile userImage;
    Role role;
}
