package com.movies.movieSuggestions.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.movieSuggestions.model.Details;
import com.movies.movieSuggestions.model.Suggestion;
import com.movies.movieSuggestions.model.Suggestions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProcessResponseService {
    public Suggestions generateSuggestions(Details detail,String response) throws JsonProcessingException {
        Suggestions suggestions = new Suggestions();
        if(detail != null){
            suggestions.setUserId(detail.getUserId());
            suggestions.setDetailId(detail.getId());
        }
        suggestions.setMovies(generateSuggestionList(response));
        return suggestions;
    }
    public List<Suggestion> generateSuggestionList(String response) throws JsonProcessingException {
        List<Suggestion> suggestions = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode = objectMapper.readTree(response);
        JsonNode resultsNode = jsonNode.path("results");
        for(int i=0;i<Math.min(6,resultsNode.size());i++){
            JsonNode movieNode = resultsNode.get(i);

            Suggestion suggestion = new Suggestion();
            suggestion.setId(movieNode.path("id").asText());
            suggestion.setTitle(movieNode.path("title").asText());
            suggestion.setOverview(movieNode.path("overview").asText());
            suggestion.setReleaseDate(movieNode.path("release_date").asText());
            suggestion.setOriginalLanguage(movieNode.path("original_language").asText());
            suggestion.setRating(movieNode.path("vote_average").asDouble());

            suggestions.add(i,suggestion);
        }
        return suggestions;
    }
}
