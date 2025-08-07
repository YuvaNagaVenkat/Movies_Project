package com.movies.movieSuggestions.model;

import lombok.Data;


@Data
public class Suggestion {
    private String id;
    private String title;
    private String overview;
    private String releaseDate;
    private String originalLanguage;
    private double rating;
}
