package com.Vikas.Assesment.Repository;

import com.Vikas.Assesment.Entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment,Long> {
}
