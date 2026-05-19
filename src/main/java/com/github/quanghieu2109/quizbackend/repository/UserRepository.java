package com.github.quanghieu2109.quizbackend.repository;

import com.github.quanghieu2109.quizbackend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Integer> {
    Optional<User> findByEmail(String email);
    Optional<User> findById(long id);

    Optional<User> findByUsername(String username);
}
