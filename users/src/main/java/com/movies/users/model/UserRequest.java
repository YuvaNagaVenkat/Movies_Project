package com.movies.users.model;

import lombok.Data;

import java.util.List;

@Data
public class UserRequest {
    private String username;
    private String password;
}
