package com.Vikas.RedisGuard.Repository;

import com.Vikas.RedisGuard.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {
}
