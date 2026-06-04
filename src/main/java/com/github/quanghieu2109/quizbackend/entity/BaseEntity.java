package com.github.quanghieu2109.quizbackend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.Instant;

@MappedSuperclass // Bắt buộc phải có để các Entity khác kế thừa trường
@EntityListeners(AuditingEntityListener.class) // Lắng nghe sự kiện để tự chèn thời gian
@Getter
@Setter
@ToString
public abstract class BaseEntity {

    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    protected Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    protected Instant updatedAt;
    @Column(name = "deleted_at", nullable = true)
    protected Instant deletedAt;
    // Bạn có thể thêm trường người tạo/người sửa nếu dự án yêu cầu quản lý:
    // @CreatedBy
    // @Column(name = "created_by", updatable = false)
    // private String createdBy;

    // @LastModifiedBy
    // @Column(name = "updated_by")
    // private String updatedBy;
}