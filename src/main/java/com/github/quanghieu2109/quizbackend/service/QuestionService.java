package com.github.quanghieu2109.quizbackend.service;

import com.github.quanghieu2109.quizbackend.component.MessageProvider;
import com.github.quanghieu2109.quizbackend.dto.request.CreateQuestionReq;
import com.github.quanghieu2109.quizbackend.dto.request.DeleteQuestionRequest;
import com.github.quanghieu2109.quizbackend.dto.request.UpdateQuestionReq;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.dto.response.QuestionResponse;
import com.github.quanghieu2109.quizbackend.entity.Question;
import com.github.quanghieu2109.quizbackend.entity.Quiz;
import com.github.quanghieu2109.quizbackend.exception.AppException;
import com.github.quanghieu2109.quizbackend.exception.ErrorCode;
import com.github.quanghieu2109.quizbackend.mapper.QuesMapper;
import com.github.quanghieu2109.quizbackend.repository.QuestionRepo;
import com.github.quanghieu2109.quizbackend.repository.QuizRepo;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestionService {
    QuestionRepo questionRepo;
    QuizRepo quizRepo;
    private final MessageProvider messageProvider;
    private final QuesMapper quesMapper;

    public ApiResponse createQuestion(CreateQuestionReq request) {
        Quiz quiz = quizRepo.findById(request.getQuiz_id()).orElseThrow(() ->
                new AppException(messageProvider, ErrorCode.QUIZ_NOT_EXISTS));
        Question question = new Question();
        question.setQuiz(quiz);
        question.setDescription(request.getDescription());
        if (request.getQuestionImage() != null) {
            try {
                question.setQuestionImage(Base64.getEncoder().encodeToString(request.getQuestionImage().getBytes()));

            } catch (Exception e) {
                throw new AppException(messageProvider, ErrorCode.SERVER_ERROR);
            }
        }
        question = questionRepo.save(question);
        System.out.println(">>> check ques: "+question);
//        quiz.getQuestions().add(question);
        return new ApiResponse(quesMapper.toQuesResponse(question), 201, messageProvider.getMessage("question.create.successful"));
    }
    public ApiResponse updateQuestion(UpdateQuestionReq request) {
        Quiz quiz = quizRepo.findById(request.getQuiz_id()).orElseThrow(() ->
                new AppException(messageProvider, ErrorCode.QUIZ_NOT_EXISTS));
        Question question = questionRepo.findById(request.getId()).orElseThrow(() -> new AppException(messageProvider, ErrorCode.QUES_NOT_EXISTS));
        question.setQuiz(quiz);
        question.setDescription(request.getDescription());
        if (request.getQuestionImage() != null) {
            try {
                question.setQuestionImage(Base64.getEncoder().encodeToString(request.getQuestionImage().getBytes()));

            } catch (Exception e) {
                throw new AppException(messageProvider, ErrorCode.SERVER_ERROR);
            }
        }
        question = questionRepo.save(question);
        return new ApiResponse(new QuestionResponse(question), 201, messageProvider.getMessage("question.update.successful"));
    }
    public ApiResponse deleteQuestion(DeleteQuestionRequest request) {
        Question question = questionRepo.findById(request.getId()).orElseThrow(() -> new AppException(messageProvider, ErrorCode.QUES_NOT_EXISTS));
        Quiz quiz = quizRepo.findById(request.getQuizId()).orElseThrow(() -> new AppException(messageProvider, ErrorCode.QUIZ_NOT_EXISTS));
        questionRepo.delete(question);
        return new ApiResponse(messageProvider.getMessage("question.delete.successful"));
    }
    public ApiResponse getById(long id){
        Question question = questionRepo.findById(id).orElseThrow(() -> new AppException(messageProvider, ErrorCode.QUES_NOT_EXISTS));
        return new ApiResponse(new QuestionResponse(question), 200, "");
    }
    public ApiResponse getByQuiz(long quizId) {
        Quiz quiz = quizRepo.findById(quizId).orElseThrow(() -> new AppException(messageProvider, ErrorCode.QUIZ_NOT_EXISTS));

        List<Question> questions = questionRepo.findByQuiz(quiz);
        List<QuestionResponse> res = new ArrayList<>();
        questions.stream().map(question -> new QuestionResponse(question)).forEach(res::add);
        return new ApiResponse(res, 200, "");
    }
}
