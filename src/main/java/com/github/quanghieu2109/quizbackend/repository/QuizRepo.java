package com.github.quanghieu2109.quizbackend.repository;

import com.github.quanghieu2109.quizbackend.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuizRepo extends JpaRepository<Quiz, Long> {

}
