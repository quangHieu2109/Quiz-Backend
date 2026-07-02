package com.github.quanghieu2109.quizbackend.repository;

import com.github.quanghieu2109.quizbackend.entity.QuizHistory;
import org.hibernate.boot.models.JpaAnnotations;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizHistoryRepo extends JpaRepository<QuizHistory, Long> {
}
