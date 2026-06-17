package com.github.quanghieu2109.quizbackend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
@Getter
public enum ErrorCode {
    // --- 4xx Series (Authentication & Client Errors) ---
    UNAUTHENTICATED(-401, "unauthenticated", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(-403, "unauthorized", HttpStatus.FORBIDDEN),

    INVALID_REQUEST_BODY(-4000, "incorrect.request.body", HttpStatus.BAD_REQUEST),
    NOT_FOUND(-4001, "not.found", HttpStatus.BAD_REQUEST),
    NOT_NULL_FIELD(-4002, "not.null.field", HttpStatus.BAD_REQUEST),

    USERNAME_INVALID_SIZE(-4003, "user.username.invalid.size", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID_SIZE(-4004, "user.password.invalid.size", HttpStatus.BAD_REQUEST),
    EMAIL_INVALID_FORMAT(-4005, "user.email.invalid", HttpStatus.BAD_REQUEST),
    PHONENUMBER_INVALID(-4006, "user.phone_number.invalid", HttpStatus.BAD_REQUEST),

    // Conflict (409) for existing resources
    USERNAME_EXISTED(-4007, "user.username.duplicate", HttpStatus.CONFLICT),
    EMAIL_EXISTED(-4008, "user.email.duplicate", HttpStatus.CONFLICT),
    PHONE_NUMBER_EXISTED(-4009, "user.phone_number.duplicate", HttpStatus.CONFLICT),
    QUIZ_ALREADY_ASSIGNED(-4023, "quiz.already.assigned", HttpStatus.CONFLICT), // Mã lỗi mới

    // Not Found (404) for non-existent resources
    USER_NOT_EXISTS(-4010, "user.not.exists", HttpStatus.NOT_FOUND),
    EMAIL_NOT_EXISTS(-4088, "user.email.not.exists", HttpStatus.NOT_FOUND),
    QUIZ_NOT_EXISTS(-4017,  "quiz.not.exists", HttpStatus.NOT_FOUND),
    QUESTION_NOT_EXISTS(-4018, "question.not.exists", HttpStatus.NOT_FOUND),
    ANSWER_NOT_EXISTS(-4019, "answer.not.exists", HttpStatus.NOT_FOUND),

    // Unauthorized (401) for authentication/token issues
    PASSWORD_INCORRECT(-4011, "user.password.incorrect", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_NOT_FOUND(-4012, "refresh.token.not.found", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_INVALID(-4013, "user.refresh_token.invalid", HttpStatus.UNAUTHORIZED),
    ACCESS_TOKEN_INVALID(-4014, "user.access_token.invalid", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID(-4015, "user.token.invalid", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_EXPIRED(-4016, "user.refresh_token.expired",  HttpStatus.UNAUTHORIZED),

    // Bad Request (400) for specific validation issues
    QUESTION_ID_MISMATCH(-4020, "question.id.mismatch", HttpStatus.BAD_REQUEST),
    INVALID_BOOLEAN_VALUE(-4021, "invalid.boolean.value", HttpStatus.BAD_REQUEST),
    INVALID_ENUM_VALUE(-4022, "invalid.enum.value", HttpStatus.BAD_REQUEST),

    // --- Role Errors ---
    ROLE_INVALID(-4104, "user.role.invalid", HttpStatus.BAD_REQUEST),
    CANT_CHANGE_ADMIN_ROLE(-4105, "user.role.admin", HttpStatus.BAD_REQUEST),
    ROLE_NO_HAVE_CHANGE(-4106, "user.role.no.have.change", HttpStatus.BAD_REQUEST),

    // --- 5xx Series (Server Errors) ---
    UNCATEGORIZED_EXCEPTION(-500, "uncategorized.exception", HttpStatus.INTERNAL_SERVER_ERROR),
    SERVER_ERROR(-5000, "server.error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(-5002, "message.key.invalid", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String messageKey;
    private final HttpStatus statusCode;

    ErrorCode(int code, String messageKey, HttpStatus statusCode) {
        this.code = code;
        this.messageKey = messageKey;
        this.statusCode = statusCode;
    }

    public int getCode() {
        return code;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public HttpStatus getStatusCode() {
        return statusCode;
    }
}
