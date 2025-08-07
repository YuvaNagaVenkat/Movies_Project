package com.movies.movieSuggestions.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class OMDBService {
    private final WebClient webClient;

    @Value("${omdb.api.key}")
    private String apiKey;

    public String fetchMovies(String genre){
        String response = null;
        try{
            response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("www.omdbapi.com")
                            .queryParam("apikey",apiKey)
                            .queryParam("s",genre)
                            .queryParam("type","movie")
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

        } catch (Exception e) {
            System.out.println("OMDb fallback failed: " + e.getMessage());
            e.printStackTrace();
        }
        return response;
    }
}
