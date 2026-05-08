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
@Table(name="post")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int authorId;
    private String authorType;
    @Column(columnDefinition = "TEXT")
    private String content;
    private LocalDateTime createdAt;
}