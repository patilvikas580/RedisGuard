package com.Vikas.RedisGuard.Repository;

import com.Vikas.RedisGuard.Entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post,Long> {
}
