package com.Vikas.Assesment.Service;

import com.Vikas.Assesment.Entity.CreateUserRequest;
import com.Vikas.Assesment.Entity.User;
import com.Vikas.Assesment.Repository.UserRepository;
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
