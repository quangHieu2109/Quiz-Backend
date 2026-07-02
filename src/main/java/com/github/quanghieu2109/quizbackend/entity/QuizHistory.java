package com.github.quanghieu2109.quizbackend.entity;

import com.github.quanghieu2109.quizbackend.enums.Role;
import com.github.quanghieu2109.quizbackend.enums.UserStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity(name = "quiz_history")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@EqualsAndHashCode(callSuper = true)
@EntityListeners(AuditingEntityListener.class)
public class QuizHistory extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long id;
    @JoinColumn(nullable = false, name = "participant_id")
    @ManyToOne(fetch = FetchType.LAZY)
    User user;
    @JoinColumn(nullable = false, name = "quiz_id")
    @ManyToOne(fetch = FetchType.LAZY)
    Quiz quiz;
    int total_questions;
    int total_correct;
}
