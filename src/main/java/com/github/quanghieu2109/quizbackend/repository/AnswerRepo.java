package com.github.quanghieu2109.quizbackend.repository;

import com.github.quanghieu2109.quizbackend.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface AnswerRepo extends JpaRepository<Answer, Long> {
    Optional<Answer> findById(Long id);
    List<Answer> findByQuestionId(Long questionId);

}
