package com.github.quanghieu2109.quizbackend.service;

import com.github.quanghieu2109.quizbackend.component.MessageProvider;
import com.github.quanghieu2109.quizbackend.dto.request.*;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.entity.User;
import com.github.quanghieu2109.quizbackend.enums.Role;
import com.github.quanghieu2109.quizbackend.exception.AppException;
import com.github.quanghieu2109.quizbackend.exception.ErrorCode;
import com.github.quanghieu2109.quizbackend.mapper.UserMapper;
import com.github.quanghieu2109.quizbackend.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserService {
    UserRepository userRepository;
    MessageProvider messageProvider;
    PasswordEncoder passwordEncoder;
    AuthService authService;
    UserMapper userMapper;

    public ApiResponse<String> register(RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setRole(Role.USER);
        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            Pattern pattern = Pattern.compile("Duplicate entry '(.+?)' for key");
            Matcher matcher = pattern.matcher(e.getMessage());
            if (matcher.find()) {
                throw new AppException(messageProvider, getDuplicateEntryError(user, e.getMessage())); // phần "string"
            } else {
                throw new AppException(messageProvider, ErrorCode.SERVER_ERROR);
            }

        }

        return new ApiResponse(messageProvider.getMessage("user.register.success"));
    }

    private ErrorCode getDuplicateEntryError(User user, String message) {
        Map<String, ErrorCode> uniqueKeys = new HashMap<>();
        uniqueKeys.put(user.getUsername(), ErrorCode.USERNAME_EXISTED);
        uniqueKeys.put(user.getEmail(), ErrorCode.EMAIL_EXISTED);
        Pattern pattern = Pattern.compile("Duplicate entry '(.+?)' for key");
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            return uniqueKeys.get(matcher.group(1));  // phần "string"
        }
        return null;
    }

    public ApiResponse changPassword(ChangePasswordRequest request) {
        User user = userRepository.findById(authService.getUserId()).orElseThrow(() -> new AppException(messageProvider, ErrorCode.USER_NOT_EXISTS));
        if (!passwordEncoder.matches(request.getCurrent_password(), user.getPassword())) {
            throw new AppException(messageProvider, ErrorCode.PASSWORD_INCORRECT);
        }
        user.setPassword(passwordEncoder.encode(request.getNew_password()));
        userRepository.save(user);
        return new ApiResponse(messageProvider.getMessage("user.change_password.successful"));
    }

    public ApiResponse updateProfile(UpdateProfileRequest request) {
        User user = userRepository.findById(authService.getUserId()).orElseThrow(() -> new AppException(messageProvider, ErrorCode.USER_NOT_EXISTS));
        try {
            if (request.getUserImage() != null && !request.getUserImage().isEmpty()) {
                user.setImage(new String(Base64.getEncoder().encode(request.getUserImage().getBytes())));
            }
        } catch (Exception e) {
            throw new AppException(messageProvider, ErrorCode.SERVER_ERROR);
        }
        if (request.getUsername() != null && !request.getUsername().isEmpty()) {
            user.setUsername(request.getUsername());
        }
        userRepository.save(user);
        return new ApiResponse(messageProvider.getMessage("user.update.successful"));
    }
    public ApiResponse getAllParticipants(){
        return new ApiResponse(userMapper.toUserResponseList(userRepository.findAll()));
    }
    public ApiResponse getParticipantPaginate(int page, int limit){
        Pageable pageable = PageRequest.of(page-1, limit);
        List<User> usersWithPage = userRepository.findAll(pageable).toList();
        return new ApiResponse(userMapper.toUserResponseList(usersWithPage));
    }
    public ApiResponse deleteParticipant(long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new AppException(messageProvider, ErrorCode.USER_NOT_EXISTS));
        userRepository.delete(user);
        return new ApiResponse(messageProvider.getMessage("user.delete.successful"));
    }
    public ApiResponse addParticipant(AddParticipantRequest request){
        User user = userMapper.toUser(request);
        user.setRole(request.getRole());
        userRepository.save(user);
        return new ApiResponse(messageProvider.getMessage("user.add.successful"));
    }
    public ApiResponse updateParticipant(UpdateParticipantRequset requset){
        User user = userRepository.findById(requset.getId()).orElseThrow(() -> new AppException(messageProvider, ErrorCode.USER_NOT_EXISTS));
        user = userMapper.toUser(requset, user);
        user = userRepository.save(user);
        return new ApiResponse(userMapper.toUserResponse(user));
    }
}
