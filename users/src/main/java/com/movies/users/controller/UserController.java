package com.movies.users.controller;


import com.movies.users.model.User;
import com.movies.users.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("api/users")
@AllArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestParam String username,@RequestParam String password){
        String response = userService.signup(username,password);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String username,@RequestParam String password){
        String response = userService.login(username,password);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/{userId}/validate")
    public ResponseEntity<Boolean> isValidUser(@PathVariable String userId){
        return ResponseEntity.ok(userService.isValidUser(userId));
    }
    @GetMapping("/existsByUsername/{username}")
    public ResponseEntity<Boolean> existsByUsername(@PathVariable String username) {
        boolean exists = userService.existsByUsername(username);
        return ResponseEntity.ok(exists);
    }


}
