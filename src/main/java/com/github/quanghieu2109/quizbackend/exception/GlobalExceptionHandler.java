package com.github.quanghieu2109.quizbackend.exception;


import com.github.quanghieu2109.quizbackend.component.MessageProvider;
import com.github.quanghieu2109.quizbackend.dto.response.ApiResponse;
import jakarta.validation.ConstraintViolation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.naming.AuthenticationException;
import java.beans.PropertyDescriptor;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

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
        ErrorCode errorCode = ErrorCode.INVALID_REQUEST_BODY; // Mặc định là lỗi request không hợp lệ
        String errorMessage = messageProvider.getMessage(errorCode.getMessageKey());

        if (ex.getRequiredType() != null) {
            // Xử lý lỗi chuyển đổi Enum (ví dụ: Difficulty)
            if (ex.getRequiredType().isEnum()) {
                String validValues = Arrays.toString(ex.getRequiredType().getEnumConstants());
                errorMessage = String.format("Giá trị không hợp lệ cho trường '%s'. Vui lòng chọn một trong các giá trị: %s", ex.getName(), validValues);
                // Có thể tạo một ErrorCode cụ thể cho lỗi Enum nếu cần
            }
            // Xử lý lỗi chuyển đổi Boolean
            else if (ex.getRequiredType() == boolean.class || ex.getRequiredType() == Boolean.class) {
                errorCode = ErrorCode.INVALID_BOOLEAN_VALUE;
                errorMessage = messageProvider.getMessage(errorCode.getMessageKey());
            }
            // Xử lý các lỗi chuyển đổi kiểu khác
            else {
                errorMessage = String.format("Giá trị không hợp lệ cho trường '%s'. Yêu cầu kiểu '%s'.", ex.getName(), ex.getRequiredType().getSimpleName());
            }
        }

        ApiResponse<Object> response = ApiResponse.builder()
                .EC(errorCode.getCode())
                .EM(errorMessage)
                .DT(null)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse> handlingValidation(MethodArgumentNotValidException exception) {
        ApiResponse apiResponse = new ApiResponse();
        FieldError fieldError = exception.getBindingResult().getFieldError();
        ErrorCode errorCode = ErrorCode.INVALID_KEY;
        errorCode = ErrorCode.INVALID_REQUEST_BODY; // Hoặc một ErrorCode chung khác
        String enumKey = fieldError.getDefaultMessage(); // Lấy default message từ FieldError
        String errorMessage = "";
        if (Arrays.asList(fieldError.getCodes()).contains("typeMismatch")) {
            errorMessage = handleTypeMissMatch(exception);
            apiResponse.setEC(errorCode.getCode());
            apiResponse.setEM(errorMessage);

        } else if (enumKey != null && enumKey.startsWith("NOT_NULL_")) { // Kiểm tra null trước khi gọi startsWith
            errorCode = ErrorCode.NOT_NULL_FIELD;
            apiResponse.setEC(errorCode.getCode());
            log.info(">>> check null field " + getNullField(enumKey));
            apiResponse.setEM(messageProvider.getMessage(errorCode.getMessageKey() + getNullField(enumKey)));
        } else { // other validate
            Map<String, Object> attributes = null;
            try {
                if (enumKey != null) { // Kiểm tra null trước khi gọi valueOf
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
                } else {
                    // Xử lý trường hợp enumKey là null hoặc không khớp với ErrorCode nào
                    errorCode = ErrorCode.INVALID_REQUEST_BODY; // Hoặc một ErrorCode chung khác
                    apiResponse.setEC(errorCode.getCode());
                    apiResponse.setEM(messageProvider.getMessage(errorCode.getMessageKey()));
                }
            } catch (IllegalArgumentException e) {
                // Xử lý trường hợp enumKey không phải là một ErrorCode hợp lệ
                errorCode = ErrorCode.INVALID_REQUEST_BODY; // Hoặc một ErrorCode chung khác
                apiResponse.setEC(errorCode.getCode());
                apiResponse.setEM(messageProvider.getMessage(errorCode.getMessageKey()));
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

    private String handleTypeMissMatch(MethodArgumentNotValidException exception) {
        // 1. Kiểm tra an toàn (Null-Safe Check) giỏ chứa lỗi của Spring
        BindingResult bindingResult = exception.getBindingResult();
        if (bindingResult == null || bindingResult.getFieldError() == null) {
            return messageProvider.getMessage("data.type.invalid");
        }

        // 2. Lấy ra thông tin thuộc tính (Field) đầu tiên bị lỗi định dạng
        FieldError fieldError = bindingResult.getFieldError();
        String fieldName = fieldError.getField(); // Tên của thuộc tính bị lỗi (Ví dụ: "difficulty")

        try {
            // 3. Trích xuất đối tượng Request DTO thực tế đang nằm trên bộ nhớ RAM
            Object target = bindingResult.getTarget();

            if (target != null) {
                // 4. TỐI ƯU: Sử dụng BeanUtils của Spring để bốc nhanh bộ cấu hình thuộc tính (PropertyDescriptor)
                // Thay vì dùng "new PropertyDescriptor()", cách này sẽ tận dụng bộ nhớ đệm (Cache) của Spring, giúp tăng tốc độ xử lý
                PropertyDescriptor pd = BeanUtils.getPropertyDescriptor(target.getClass(), fieldName);

                if (pd != null) {
                    // 5. Xác định kiểu dữ liệu đích (Class) của thuộc tính bị lỗi
                    Class<?> fieldType = pd.getPropertyType();

                    // 6. Kiểm tra nếu thuộc tính này được lập trình viên định nghĩa bằng kiểu dữ liệu ENUM
                    if (fieldType != null && fieldType.isEnum()) {

                        // 7. Thực hiện Reflection lấy toàn bộ các hằng số hợp lệ bên trong Enum (Tương đương gọi hàm .values())
                        String validValues = Arrays.stream(fieldType.getEnumConstants())
                                .map(Object::toString)
                                .collect(Collectors.joining(", "));

                        // 8. Ráp thành câu thông báo tiếng Việt chỉ dẫn chi tiết cho Frontend
                        return String.format(messageProvider.getMessage("enum.field.invalid"),
                                fieldName, validValues);
                    }
                }
            }

            // Trường hợp không phải là Enum, trả về câu thông báo sai định dạng chung của trường đó
            return String.format(messageProvider.getMessage("other.field.invalid"), fieldName);

        } catch (Exception e) {
            // 9. Tấm lưới bảo hiểm: Nếu có bất kỳ lỗi Reflection đột xuất nào xảy ra (ví dụ: lỗi bảo mật ClassLoader),
            // hệ thống sẽ không bị sập (Crash API) mà lập tức rơi vào đây để trả về câu thông báo an toàn.
            return String.format(messageProvider.getMessage("other.field.invalid"), fieldName);
        }
    }

}
