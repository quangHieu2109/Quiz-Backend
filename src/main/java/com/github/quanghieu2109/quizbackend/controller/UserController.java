package com.github.quanghieu2109.quizbackend.controller;

import com.github.quanghieu2109.quizbackend.dto.request.*;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.service.UserService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class UserController {
    UserService userService;
    @PostMapping("/register")
    public ApiResponse register(@Valid @ModelAttribute RegisterRequest reqest){
        return  userService.register(reqest);
    }
    @PostMapping ("/change-password")
    public ApiResponse changePassword(@Valid @ModelAttribute ChangePasswordRequest reqest){
        return userService.changPassword(reqest);
    }
    @PostMapping(value = "/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse changeProfile(@Valid @ModelAttribute UpdateProfileRequest request){
        return userService.updateProfile(request);
    }
    @GetMapping("/participant/all")
    public ApiResponse getAllPaticipants(){
        return userService.getAllParticipants();
    }
    @GetMapping("/participant")
    public ApiResponse getPaticipantsByPage(@RequestParam int page,@RequestParam int limit){
        return userService.getParticipantPaginate(page, limit);
    }
    @PostMapping("/participant")
    public ApiResponse addPaticipantsByPage(@ModelAttribute AddParticipantRequest request){
        return userService.addParticipant(request);
    }
    @PutMapping("/participant")
    public ApiResponse updatePaticipantsByPage(@ModelAttribute UpdateParticipantRequset request){
        return userService.updateParticipant(request);
    }
    @DeleteMapping("/participant/{id}")
    public ApiResponse deleteParticipant(@PathVariable long id){
       return userService.deleteParticipant(id);
    }
}
