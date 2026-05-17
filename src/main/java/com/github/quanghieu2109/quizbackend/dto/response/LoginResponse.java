package com.github.quanghieu2109.quizbackend.dto.response;

import com.github.quanghieu2109.quizbackend.entity.User;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class LoginResponse {
    String username;
    String role;
    String access_token;
    String refresh_token;
    String email;
    String image;
    public LoginResponse (User user){
        this.role= user.getRole().toString();
        this.username=user.getUsername();
        this.image = user.getImage();
        this.email=user.getEmail();
    }
}
