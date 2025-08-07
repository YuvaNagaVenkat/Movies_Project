package com.movies.movieSuggestions.service;

import com.movies.movieSuggestions.Repository.SuggestionsRepository;
import com.movies.movieSuggestions.model.Suggestions;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class SuggestionsService {
    private final SuggestionsRepository suggestionsRepository;
    public List<Suggestions> getUserSuggestions(String userId) {
        return suggestionsRepository.findByUserId(userId);
    }

    public Suggestions getDetailSuggestions(String detailId) {
        return suggestionsRepository.findByDetailId(detailId);
    }
}
