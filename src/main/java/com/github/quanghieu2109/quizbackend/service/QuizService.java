package com.github.quanghieu2109.quizbackend.service;

import com.github.quanghieu2109.quizbackend.component.MessageProvider;
import com.github.quanghieu2109.quizbackend.dto.request.*;
import com.github.quanghieu2109.quizbackend.dto.response.*;
import com.github.quanghieu2109.quizbackend.entity.*;
import com.github.quanghieu2109.quizbackend.enums.QuizStatus;
import com.github.quanghieu2109.quizbackend.exception.AppException;
import com.github.quanghieu2109.quizbackend.exception.ErrorCode;
import com.github.quanghieu2109.quizbackend.mapper.AnswerMapper;
import com.github.quanghieu2109.quizbackend.mapper.QuizMapper;
import com.github.quanghieu2109.quizbackend.repository.*;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class QuizService {
    QuizRepo quizRepo;
    QuizMapper quizMapper;
    MessageProvider  messageProvider;
    AssignQuizRepo assignQuizRepo;
    QuestionRepo questionRepo;
    AnswerRepo answerRepo;
    UserRepository userRepository;
    AnswerMapper answerMapper;
    QuizHistoryRepo quizHistoryRepo;
    AuthService authService;
    public ApiResponse<QuizResponse> getById(long quizId) {
        Quiz quiz= quizRepo.findById(quizId).orElseThrow(() -> new AppException(messageProvider, ErrorCode.QUIZ_NOT_EXISTS));
        return new ApiResponse<>(quizMapper.toQuizResponse(quiz));
    }

    public ApiResponse<QuizResponse> createQuiz(CreateQuizRequest request){
        //check difficulty - @Valid
        try {
            Quiz quiz = quizMapper.createQuiz(request);
            quiz.setStatus(QuizStatus.ACTIVE);
            processAndSetQuizImage(request.getQuizImage(), quiz); // Use helper method
            quizRepo.save(quiz);
            return new ApiResponse<>(quizMapper.toQuizResponse(quiz), HttpStatus.CREATED.value(), messageProvider.getMessage("quiz.create.successful"));
        } catch (IOException e) { // Catching specific IOException
            log.error("Error creating quiz due to image processing: {}", e.getMessage()); // Log the error
            throw new AppException(messageProvider, ErrorCode.SERVER_ERROR); // Re-throwing as AppException
        }
    }

    public ApiResponse<QuizResponse> updateQuiz(UpdateQuizRequest request){
        Quiz quiz= quizRepo.findById(request.getId()).orElseThrow(() -> new AppException(messageProvider, ErrorCode.QUIZ_NOT_EXISTS));
        quiz.setName(request.getName());
        quiz.setDescription(request.getDescription());
        quiz.setDifficulty(request.getDifficulty());
        try {
            processAndSetQuizImage(request.getQuizImage(), quiz); // Use helper method
            quiz =  quizRepo.save(quiz);
            return new ApiResponse<>(quizMapper.toQuizResponse(quiz), HttpStatus.OK.value(), messageProvider.getMessage("quiz.update.successful"));
        } catch (IOException e) {
            throw new AppException(messageProvider, ErrorCode.SERVER_ERROR); // Consistent error handling
        }
    }

    public ApiResponse<String> deleteQuiz(Long quizId){
        Quiz quiz = quizRepo.findById(quizId).orElseThrow(() -> new AppException(messageProvider, ErrorCode.QUIZ_NOT_EXISTS));
        quizRepo.delete(quiz);
        return new ApiResponse<>(messageProvider.getMessage("quiz.delete.successful"));
    }

    // Helper method to process and set quiz image
    private void processAndSetQuizImage(MultipartFile quizImageFile, Quiz quiz) throws IOException {
        if(quizImageFile != null && !quizImageFile.isEmpty()){
            quiz.setQuizImage(Base64.getEncoder().encodeToString(quizImageFile.getBytes()));
        }
    }
    public ApiResponse assingQuiz(AssigQuizRequest request){
        User user = userRepository.findById(request.getUserId()).orElseThrow(() -> new AppException(messageProvider, ErrorCode.USER_NOT_EXISTS));
        Quiz quiz = quizRepo.findById(request.getQuizId()).orElseThrow(() -> new AppException(messageProvider, ErrorCode.QUIZ_NOT_EXISTS));
        if(assignQuizRepo.existsByUser_IdAndQuiz_Id(request.getUserId(), request.getQuizId()))
            throw new AppException(messageProvider, ErrorCode.QUIZ_ALREADY_ASSIGNED);
        AssignQuiz assignQuiz = new AssignQuiz();
        assignQuiz.setUser(user);
        assignQuiz.setQuiz(quiz);
        assignQuiz = assignQuizRepo.save(assignQuiz);
        return new ApiResponse<>(assignQuiz, 201, messageProvider.getMessage("quiz.assign.successful") );
    }
    public ApiResponse submitAnswer(QuizSubmitRequest request) {
        // 1. Lấy Quiz ra trước
        Quiz quiz = quizRepo.findById(request.getQuizId())
                .orElseThrow(() -> new AppException(messageProvider, ErrorCode.QUIZ_NOT_EXISTS));

        // 2. Tối ưu N+1: Chuyển danh sách câu hỏi của Quiz thành Map để tra cứu nhanh bằng RAM
        Map<Long, Question> questionMap = quiz.getQuestions().stream()
                .collect(Collectors.toMap(Question::getId, question -> question));

        // 3. Xử lý Stream đúng cách, không dùng side-effect
        List<QuizData> quizData = request.getAnswers().stream()
                .map(questionAnswersRequest -> checkAnswers(questionAnswersRequest, questionMap))
                .filter(Objects::nonNull) // Tránh NullPointerException nếu request gửi ID câu hỏi lạ
                .collect(Collectors.toList());

        // 4. Đếm số câu đúng trực tiếp bằng stream count (nhanh hơn tạo list mới rồi lấy size)
        long countCorrect = quizData.stream().filter(QuizData::isCorrect).count();

        //Save history
        QuizHistory quizHistory = new QuizHistory();
        quizHistory.setQuiz(quiz);
        quizHistory.setTotal_correct((int)countCorrect);
        quizHistory.setUser(authService.getCurrentUser());
        quizHistory.setTotal_questions(quiz.getQuestions().size());
        quizHistoryRepo.save(quizHistory);
        //Convert response
        QuizSubmitResponse res = new QuizSubmitResponse();
        res.setCountTotal(quiz.getQuestions().size());
        res.setCountCorrect((int) countCorrect);
        res.setQuizData(quizData);

        return new ApiResponse(res);
    }

    private QuizData checkAnswers(QuestionAnswersRequest request, Map<Long, Question> questionMap) {
        // Tìm câu hỏi từ Map trong RAM, không gọi DB nữa
        Question question = questionMap.get(request.getQuestionId());
        if (question == null) {
            throw new AppException(messageProvider, ErrorCode.QUESTION_NOT_EXISTS);
        }

        // Lấy danh sách câu trả lời đúng từ DB (Chỉ duyệt qua câu trả lời 1 lần duy nhất)
        List<Answer> correctAnswers = question.getAnswers().stream()
                .filter(Answer::isCorrectAnswer)
                .collect(Collectors.toList());

        // Gom các ID đáp án đúng của hệ thống vào Set để so sánh
        Set<Long> systemAnswers = correctAnswers.stream()
                .map(Answer::getId)
                .collect(Collectors.toSet());

        // Đáp án của người dùng
        List<Long> userAnswers = request.getUserAnswerId();

        // So sánh: Nếu không quan tâm thứ tự chọn, chỉ cần kiểm tra kích thước và chứa đủ phần tử
        boolean isCorrect = userAnswers != null
                && userAnswers.size() == systemAnswers.size()
                && systemAnswers.containsAll(userAnswers);
        log.info("correctAnswers: "+ correctAnswers.toString());
        return QuizData.builder()
                .questionId(question.getId())
                .isCorrect(isCorrect)
                .userAnswers(userAnswers)
                .systemAnswers(answerMapper.toSystemAnswerResponseList(correctAnswers))
                .build();
    }
}
