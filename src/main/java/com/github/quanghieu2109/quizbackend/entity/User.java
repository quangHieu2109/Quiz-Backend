package com.github.quanghieu2109.quizbackend.entity;

import com.github.quanghieu2109.quizbackend.enums.Role;
import com.github.quanghieu2109.quizbackend.enums.Status;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity(name = "users")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long id;
    @Column(unique = true, nullable = false)
    String email;
    @Column(unique = true, nullable = false)
    String username;
    String password;
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    String image;
    @Enumerated(EnumType.STRING)
    Status status;
    @Column
    Instant createdAt;
    @Column
    Instant updatedAt;
    @Enumerated(EnumType.STRING)
    Role role;
}
