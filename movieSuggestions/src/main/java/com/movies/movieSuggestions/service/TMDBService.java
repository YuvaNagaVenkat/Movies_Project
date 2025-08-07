package com.movies.movieSuggestions.service;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class TMDBService {
    private final WebClient webClient;

    @Value("${tmdb.api.token}")
    private String bearerToken;

    public String fetchMovies(String genreId,String language){
        String response = null;
        System.out.println("Calling TMDB API with Genre: " + genreId + ", Language: " + language);
        System.out.println("Bearer token: " + bearerToken);
        for(int attempt=1;attempt<=20;attempt++) {
            try {
                response = webClient.get()
                        .uri(uriBuilder -> {
                            return uriBuilder
                                    .scheme("https")
                                    .host("api.themoviedb.org")
                                    .path("/3/discover/movie")
                                    .queryParam("with_genres", genreId)
                                    .queryParam("with_original_language", language)
                                    .queryParam("sort_by", "popularity.desc")
                                    .build();
                        })
                        .header("Authorization", "Bearer " + bearerToken)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
                System.out.println("Attempt:"+attempt);
                if (response !=null && !response.isEmpty()){
                    return response;
                }
                System.out.println("Attempt:"+attempt);
            }catch (Exception e){
                System.out.println("API call failed for attempt:" + attempt);
//                e.printStackTrace();
            }
        }
        throw new RuntimeException("TMDB failed after 20 attempts.");
    }
}
