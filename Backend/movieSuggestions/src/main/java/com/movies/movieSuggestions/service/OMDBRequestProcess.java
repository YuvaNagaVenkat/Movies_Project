package com.movies.movieSuggestions.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.movieSuggestions.model.Details;
import com.movies.movieSuggestions.model.Suggestion;
import com.movies.movieSuggestions.model.Suggestions;
import com.thoughtworks.xstream.core.util.WeakCache;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OMDBRequestProcess {

    private final WebClient webClient;

    @Value("${omdb.api.key}")
    private String apiKey;

    public Suggestions generateSuggestions(Details detail, String response) throws JsonProcessingException {
        Suggestions suggestions = new Suggestions();
        if(detail != null){
            suggestions.setUserId(detail.getUserId());
            suggestions.setDetailId(detail.getId());
        }
        suggestions.setMovies(generateSuggestionList(response));
        return suggestions;
    }

    private List<Suggestion> generateSuggestionList(String response) throws JsonProcessingException {
        List<Suggestion> suggestions = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode searchJson = objectMapper.readTree(response);
        JsonNode searchResults = searchJson.path("Search");

        for(int i=0;i< Math.min(6,searchResults.size());i++){
            JsonNode movie = searchResults.get(i);
            String imdbId = movie.path("imdbID").asText();
            String detailResponse = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("www.omdbapi.com")
                            .queryParam("apikey", apiKey)
                            .queryParam("i", imdbId)
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode fullMovie = objectMapper.readTree(detailResponse);
            Suggestion suggestion = new Suggestion();
            suggestion.setId(imdbId);
            suggestion.setTitle(fullMovie.path("Title").asText());
            suggestion.setOverview(fullMovie.path("plot").asText());
            suggestion.setReleaseDate(fullMovie.path("Released").asText());
            suggestion.setOriginalLanguage(fullMovie.path("Language").asText());
            suggestion.setRating(fullMovie.path("imdbRating").asDouble());
            suggestions.add(suggestion);
        }
        return suggestions;
    }

}
