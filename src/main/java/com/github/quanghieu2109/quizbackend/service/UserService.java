package com.github.quanghieu2109.quizbackend.service;

import com.github.quanghieu2109.quizbackend.component.MessageProvider;
import com.github.quanghieu2109.quizbackend.dto.request.RegisterRequest;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.entity.User;
import com.github.quanghieu2109.quizbackend.enums.Role;
import com.github.quanghieu2109.quizbackend.exception.AppException;
import com.github.quanghieu2109.quizbackend.exception.ErrorCode;
import com.github.quanghieu2109.quizbackend.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE,  makeFinal = true)
@RequiredArgsConstructor
public class UserService {
    UserRepository userRepository;
    MessageProvider messageProvider;
    PasswordEncoder passwordEncoder;

    public ApiResponse<String> register (RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setRole(Role.USER);
        try {
            user = userRepository.save(user);
        }catch (DataIntegrityViolationException e) {
            Pattern pattern = Pattern.compile("Duplicate entry '(.+?)' for key");
            Matcher matcher = pattern.matcher(e.getMessage());
            if (matcher.find()) {
                throw new AppException(messageProvider, getDuplicateEntryError(user, e.getMessage())); // phần "string"
            }else{
                throw new AppException(messageProvider,ErrorCode.SERVER_ERROR);
            }

        }

        return new ApiResponse(messageProvider.getMessage("user.register.success"));
    }
    private ErrorCode getDuplicateEntryError(User user, String message){
        Map<String, ErrorCode> uniqueKeys = new HashMap<>();
        uniqueKeys.put( user.getUsername(),  ErrorCode.USERNAME_EXISTED);
        uniqueKeys.put(user.getEmail(), ErrorCode.EMAIL_EXISTED);
        Pattern pattern = Pattern.compile("Duplicate entry '(.+?)' for key");
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            return uniqueKeys.get(matcher.group(1));  // phần "string"
        }
        return null;
    }


}
