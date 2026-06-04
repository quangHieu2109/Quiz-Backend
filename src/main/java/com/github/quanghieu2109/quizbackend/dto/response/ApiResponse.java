package com.github.quanghieu2109.quizbackend.dto.response;


import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;
import lombok.experimental.FieldDefaults;


// annotation tạo getter và setter cho các field private, tự tạo hàm toString, equals ...
@Data
// annotation giúp khởi tại đối tượng
@Builder
// annotation tạo constructor
@NoArgsConstructor
@AllArgsConstructor
// annotation định nghĩa field mặc định của biến
@FieldDefaults(level = AccessLevel.PRIVATE) // mặc định là private nếu k tự định nghĩa
// annotation thể hiện là 1 bảng trong db
//@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({ "EC", "EM", "DT" }) // Đặt thứ tự các trường
public class ApiResponse<T> {
    T DT;
    @Builder.Default
    int EC=0;
    @Builder.Default
    String EM="";
    public ApiResponse(T DT) {
        this.EC =0;
        this.EM = "";
        this.DT = DT;
    }
    public Object getDT() {
        return this.DT == null ? "" : this.DT;
    }
}
