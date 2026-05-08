package com.Vikas.Assesment.Repository;

import com.Vikas.Assesment.Entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post,Long> {
}
