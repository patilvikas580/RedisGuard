package com.Vikas.RedisGuard.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name="comment")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long postId;
    private Long authorId;
    private String authorType;
    @Column(columnDefinition = "TEXT")
    private String content;
    private LocalDateTime createdAt;
    private Long parentCommentId;
    private Integer depthLevel;
}