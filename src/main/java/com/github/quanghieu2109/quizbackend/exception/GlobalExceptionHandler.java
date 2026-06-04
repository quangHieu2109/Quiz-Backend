package com.github.quanghieu2109.quizbackend.exception;


import com.github.quanghieu2109.quizbackend.component.MessageProvider;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import com.github.quanghieu2109.quizbackend.enums.Difficulty;
import jakarta.validation.ConstraintViolation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.naming.AuthenticationException;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    private static final String[] ATTRIBUTES = {"min", "max", "length"};

    @Autowired
    MessageProvider messageProvider;

    @ExceptionHandler(value = RuntimeException.class)
        // bắt lỗi runtime
    ResponseEntity<ApiResponse> handlingRuntimeException(RuntimeException exception) {
        ErrorCode errorCode = ErrorCode.UNCATEGORIZED_EXCEPTION;
        ApiResponse response = new ApiResponse<>();
        response.setEC(errorCode.getCode());
        response.setDT("");
//        response.setDT("Throw RuntimeException");

        response.setEM(exception.getMessage());
        log.error(exception.toString());
        return ResponseEntity.status(errorCode.getStatusCode()).body(response);
    }

    @ExceptionHandler(value = AppException.class)
        // bắt lỗi tự định nghĩa
    ResponseEntity<ApiResponse> handlingAppException(AppException exception) {
        ErrorCode errorCode = exception.getErrorCode();
//        ErrorCode errorCode = ErrorCode.UNCATEGORIZED_EXCEPTION;

        ApiResponse<String> response = new ApiResponse<>();
        response.setEC(errorCode.getCode());
        response.setDT("");
//        response.setDT("Throw AppException");
        response.setEM(exception.getMessage());

        return ResponseEntity.status(errorCode.getStatusCode()).body(response);

    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiResponse> handlingRequestBodyInvalid(HttpMessageNotReadableException exception) {
        ErrorCode errorCode = ErrorCode.INVALID_REQUEST_BODY;
        ApiResponse<String> response = new ApiResponse<>();
        response.setEC(errorCode.getCode());
        response.setEM(messageProvider.getMessage(errorCode.getMessageKey()));
        response.setDT("");
        return ResponseEntity.status(errorCode.getStatusCode()).body(response);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Object>> handleTypeMismatchException(MethodArgumentTypeMismatchException ex) {

        // Kiểm tra xem có phải lỗi do trường "difficulty" gây ra không
        if ("difficulty".equals(ex.getName()) && ex.getRequiredType() != null && ex.getRequiredType().isEnum()) {
            System.out.println("Độ khó không hợp lệ!!");
            // Lấy ra danh sách các giá trị hợp lệ của Enum (ví dụ: [EASY, MEDIUM, HARD])
            String validValues = Arrays.toString(ex.getRequiredType().getEnumConstants());
            System.out.println("validValues: " + validValues);
            // Tạo thông báo lỗi thân thiện
            String errorMessage = String.format("Độ khó không hợp lệ. Vui lòng chọn một trong các giá trị: %s", validValues);

            // Trả về ApiResponse với mã lỗi âm như bạn cấu hình trước đó (-4000 hoặc mã tự chọn)
            ApiResponse<Object> response = ApiResponse.builder()
                    .EC(-4000)
                    .EM(errorMessage)
                    .DT(null)
                    .build();

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Các lỗi mismatch khác giữ nguyên mặc định
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse> handlingValidation(MethodArgumentNotValidException exception) {
        ApiResponse apiResponse = new ApiResponse();
        FieldError fieldError = exception.getBindingResult().getFieldError();
        String enumKey = exception.getFieldError().getDefaultMessage();
        log.info(">>> check enumKey " + enumKey);
        ErrorCode errorCode = ErrorCode.INVALID_KEY;
        if (Arrays.asList(fieldError.getCodes()).contains("typeMismatch")) {
            if ("difficulty".equals(fieldError.getField())) {
                apiResponse.setEC(-1111);
                apiResponse.setEM("Difficult must in "+Arrays.toString(Difficulty.values()));
            } else {
            }
        } else
            //null validate
            if (enumKey.startsWith("NOT_NULL_")) {
            errorCode = ErrorCode.NOT_NULL_FIELD;
            apiResponse.setEC(errorCode.getCode());
            log.info(">>> check null field " + getNullField(enumKey));
            apiResponse.setEM(messageProvider.getMessage(errorCode.getMessageKey() + getNullField(enumKey)));
        } else {// other validate
            Map<String, Object> attributes = null;
            try {
                errorCode = ErrorCode.valueOf(enumKey);
                var constraintViolation =
                        exception.getBindingResult().getAllErrors().getFirst().unwrap(ConstraintViolation.class);
                attributes = constraintViolation.getConstraintDescriptor().getAttributes();
                apiResponse.setEC(errorCode.getCode());
                String responseMessage = messageProvider.getMessage(errorCode.getMessageKey());
                apiResponse.setDT(
                        Objects.nonNull(attributes)
                                ? mapAttribute(responseMessage, attributes)
                                : responseMessage);
            } catch (IllegalArgumentException e) {

            }
        }
        return ResponseEntity.badRequest().body(apiResponse);
    }

    private String mapAttribute(String message, Map<String, Object> attributes) {
        for (String attribute : ATTRIBUTES) {
            if (attributes.containsKey(attribute)) {
                message = message.replace("{" + attribute + "}", attributes.get(attribute).toString());
            }
        }

        return message;
    }

    private String getNullField(String defaultExceptinMsg) {
        String fieldName = "";
        Pattern pattern = Pattern.compile("NOT_NULL_FIELD_\\{(.+?)\\}");
        Matcher matcher = pattern.matcher(defaultExceptinMsg);
        if (matcher.find()) {
            fieldName = matcher.group(1);
        }
        return fieldName;
    }

    @ExceptionHandler(value = AccessDeniedException.class)
// bắt lỗi 403
    ResponseEntity<ApiResponse> handlingAccessDeniedException(AccessDeniedException exception) {
        ErrorCode errorCode = ErrorCode.UNAUTHORIZED;
        return ResponseEntity.status(errorCode.getStatusCode()).body(
                ApiResponse.builder()

                        .EC(errorCode.getCode())
                        .DT(messageProvider.getMessage(errorCode.getMessageKey()))
                        .build()
        );
    }

    @ExceptionHandler(value = MissingRequestHeaderException.class)
// bắt lỗi 403
    ResponseEntity<ApiResponse> handlingMissingRequestHeaderException(MissingRequestHeaderException exception) {
        ErrorCode errorCode = ErrorCode.ACCESS_TOKEN_INVALID;
        return ResponseEntity.status(errorCode.getStatusCode()).body(
                ApiResponse.builder()

                        .EC(errorCode.getCode())
                        .DT(messageProvider.getMessage(errorCode.getMessageKey()))
                        .build()
        );
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ApiResponse> handleAuthenticationException(AuthenticationException ex) {
        ErrorCode errorCode = ErrorCode.UNAUTHENTICATED;
        // Xử lý lỗi (ví dụ: ghi log, trả về thông báo lỗi)
        return ResponseEntity.status(errorCode.getStatusCode()).body(
                ApiResponse.builder()

                        .EC(errorCode.getCode())
                        .DT(messageProvider.getMessage(errorCode.getMessageKey()))
                        .build()
        );
    }
}
