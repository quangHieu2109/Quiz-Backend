package com.github.quanghieu2109.quizbackend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "questions")
@EqualsAndHashCode(callSuper = true)
@EntityListeners(AuditingEntityListener.class)
public class Question extends BaseEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id") // Tạo cột quiz_id làm khóa ngoại dưới DB
    @ToString.Exclude
    Quiz quiz;
    String description;
    @Column(columnDefinition = "LONGTEXT")
    String questionImage;
    @OneToMany(mappedBy = "question",  cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    List<Answer> answers;
}
