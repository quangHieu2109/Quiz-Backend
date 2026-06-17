package com.github.quanghieu2109.quizbackend.repository;

import com.github.quanghieu2109.quizbackend.entity.AssignQuiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignQuizRepo extends JpaRepository<AssignQuiz, Long> {
    boolean existsByUser_IdAndQuiz_Id(long userId, long quizId);
    List<AssignQuiz> findByUserId(long userId);

}
