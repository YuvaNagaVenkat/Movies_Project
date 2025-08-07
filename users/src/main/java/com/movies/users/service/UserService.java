package com.movies.users.service;

import com.movies.users.model.User;
import com.movies.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private  UserRepository userRepository;

    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public String signup(String username, String password) {
        if(userRepository.findByUsername(username) != null){
            return "Username already exists";
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);
        return "User Registered Successfully";
    }

    public String login(String username,String password){
        User user = userRepository.findByUsername(username);
        if(user != null){
            if(passwordEncoder.matches(password,user.getPassword())){
                return "login successful";
            }
            return "Password is Incorrect";
        }
        return "User not found";
    }

    public Boolean isValidUser(String userId) {
        return userRepository.existsById(userId);
    }

    public boolean existsByUsername(String username) {
        if(userRepository.findByUsername(username)!=null){
            return true;
        }
        return false;
    }
}
