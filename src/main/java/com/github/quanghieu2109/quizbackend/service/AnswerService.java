package com.github.quanghieu2109.quizbackend.service;

import com.github.quanghieu2109.quizbackend.component.MessageProvider;
import com.github.quanghieu2109.quizbackend.dto.request.CreateAnswerRequest;
import com.github.quanghieu2109.quizbackend.dto.request.QuizSubmitRequest;
import com.github.quanghieu2109.quizbackend.dto.request.UpdateAnswerRequest;
import com.github.quanghieu2109.quizbackend.dto.response.AnswerResponse;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.entity.Answer;
import com.github.quanghieu2109.quizbackend.entity.Question;
import com.github.quanghieu2109.quizbackend.exception.AppException;
import com.github.quanghieu2109.quizbackend.exception.ErrorCode;
import com.github.quanghieu2109.quizbackend.mapper.AnswerMapper;
import com.github.quanghieu2109.quizbackend.repository.AnswerRepo;
import com.github.quanghieu2109.quizbackend.repository.QuestionRepo;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AnswerService {
    AnswerRepo answerRepo;
    AnswerMapper answerMapper;
    private final QuestionRepo questionRepo;
    private final MessageProvider messageProvider;

    public ApiResponse<AnswerResponse> createAnswer(CreateAnswerRequest request){
        Question question = questionRepo.findById(request.getQuestion_id()).orElseThrow(() -> new AppException(
                messageProvider, ErrorCode.QUESTION_NOT_EXISTS
        ));
        Answer answer = answerMapper.createAnswer(request);
        answer.setQuestion(question);
        answer= answerRepo.save(answer);
        return new ApiResponse<>(answerMapper.toAnswerResponse(answer));
    }
    public ApiResponse<AnswerResponse> updateAnswer(UpdateAnswerRequest request){
        Answer answer = answerRepo.findById(request.getAnswer_id()).orElseThrow(() ->
                new AppException(messageProvider, ErrorCode.ANSWER_NOT_EXISTS));
        Question question = questionRepo.findById(request.getQuestion_id()).orElseThrow(() -> new AppException(messageProvider, ErrorCode.QUESTION_NOT_EXISTS));
        if(!answer.getQuestion().getId().equals(question.getId())) throw new AppException(messageProvider, ErrorCode.QUESTION_ID_MISMATCH);
        answer = answerMapper.updateAnswer(request);
        answer.setQuestion(question);
        answer = answerRepo.save(answer);
        return new ApiResponse<>(answerMapper.toAnswerResponse(answer));
    }
    public ApiResponse<String> deleteAnswer(long id) {
        Answer answer = answerRepo.findById(id).orElseThrow(() ->
                new AppException(messageProvider, ErrorCode.ANSWER_NOT_EXISTS));
        answerRepo.delete(answer);
        return new ApiResponse<>(messageProvider.getMessage("answer.delete.successful"));
    }
    public ApiResponse submitAnswer(QuizSubmitRequest request) {
        return null;
    }
}
