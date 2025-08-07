package com.movies.moviedetails.model;

import lombok.Data;

import java.util.List;

@Data
public class RegisterRequest {
    private String userId;
    private String preferredLanguage;
    private String preferredGenre;
}
