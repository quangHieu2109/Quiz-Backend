package com.github.quanghieu2109.quizbackend.entity;

import com.github.quanghieu2109.quizbackend.enums.Difficulty;
import com.github.quanghieu2109.quizbackend.enums.QuizStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.List;

@Entity // Đánh dấu là một Entity JPA
@Table(name = "quizzes") // Đặt tên bảng chính xác dưới MySQL
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true) // Chuẩn xác khi kế thừa BaseEntity
@FieldDefaults(level = AccessLevel.PRIVATE)
@ToString(callSuper = true)
@EntityListeners(AuditingEntityListener.class)
public class Quiz extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id; // Đổi sang kiểu Wrapper 'Long' để tối ưu cho JPA
    String name;
    String description;
    @Enumerated(EnumType.STRING)
    Difficulty difficulty;
    @Lob // Nên thêm @Lob đi kèm với LONGTEXT để Hibernate xử lý chuỗi Base64 mượt hơn
    @Column(columnDefinition = "LONGTEXT")
    String quizImage;
    @Enumerated(EnumType.STRING)
    QuizStatus status;
    // mappedBy = "quiz" nghĩa là mối quan hệ này được quản lý bởi biến 'quiz' nằm bên trong class Question.
    // cascade = CascadeType.ALL giúp khi xóa Quiz thì tự động xóa hết các Question thuộc về Quiz đó.
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    List<Question> questions;


}