package com.Vikas.RedisGuard.Repository;

import com.Vikas.RedisGuard.Entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment,Long> {
}
