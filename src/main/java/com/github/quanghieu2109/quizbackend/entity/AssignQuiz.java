package com.github.quanghieu2109.quizbackend.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
@Data
@Entity
@Table(name = "assign_quiz")
@EntityListeners(AuditingEntityListener.class)
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = true)
public class AssignQuiz extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(fetch = FetchType.LAZY) // Hoặc EAGER tùy theo nhu cầu
    @JoinColumn(name = "quiz_id") // Tên cột khóa ngoại trong bảng assign_quiz
    Quiz quiz;
    @ManyToOne(fetch = FetchType.LAZY) // Hoặc EAGER tùy theo nhu cầu
    @JoinColumn(name = "user_id") // Tên cột khóa ngoại trong bảng assign_quiz
    User user;
}
