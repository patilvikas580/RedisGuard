package com.Vikas.Assesment.Repository;

import com.Vikas.Assesment.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {
}
