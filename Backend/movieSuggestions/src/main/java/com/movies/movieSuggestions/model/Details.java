package com.movies.movieSuggestions.model;


import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;


@Data
public class Details {
    private String id;
    private String userId;
    private String preferredLanguage;
    private String preferredGenre;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
