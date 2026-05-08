package com.Vikas.RedisGuard.Service;

import com.Vikas.RedisGuard.Entity.CreateUserRequest;
import com.Vikas.RedisGuard.Entity.User;
import com.Vikas.RedisGuard.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public User createUser(CreateUserRequest request){
        User user=User.builder().username(request.getUsername()).is_premium(request.is_premium()).build();
       return userRepository.save(user);

    }
}
