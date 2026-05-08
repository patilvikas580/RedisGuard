package com.Vikas.Assesment.Controller;

import com.Vikas.Assesment.Entity.CreateUserRequest;
import com.Vikas.Assesment.Entity.User;
import com.Vikas.Assesment.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping
    private User createU(@RequestBody CreateUserRequest request){
        return userService.createUser(request);
    }
}
