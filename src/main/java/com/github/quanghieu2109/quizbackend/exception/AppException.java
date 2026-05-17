package com.github.quanghieu2109.quizbackend.exception;


import com.github.quanghieu2109.quizbackend.component.MessageProvider;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@NoArgsConstructor
//@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AppException extends RuntimeException {
    private ErrorCode errorCode;

    public AppException(MessageProvider messageProvider, ErrorCode errorCode) {
        super(messageProvider.getMessage(errorCode.getMessageKey())); // Lấy thông điệp từ MessageProvider
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}