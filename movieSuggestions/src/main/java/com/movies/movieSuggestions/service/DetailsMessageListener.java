package com.movies.movieSuggestions.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.movies.movieSuggestions.Repository.SuggestionsRepository;
import com.movies.movieSuggestions.model.Details;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DetailsMessageListener {
    private final ConvertingDetail convertingDetail;
    private final TMDBService tmdbService;
    private final ProcessResponseService processResponseService;
    private final SuggestionsRepository suggestionsRepository;
    private final OMDBService omdbService;
    private final OMDBRequestProcess omdbRequestProcess;

    @RabbitListener(queues = "detail.queue")
    public void processDetail(Details detail) throws JsonProcessingException {
        System.out.println("Message Received");
        String genreId = convertingDetail.convertingGenre(detail.getPreferredGenre());
        String language = convertingDetail.convertingLanguage(detail.getPreferredLanguage());
        String response = null;
        boolean fallbackToOmdb = false;
        try {
            String tmdbResponse = tmdbService.fetchMovies(genreId, language);
            suggestionsRepository.save(processResponseService.generateSuggestions(detail, tmdbResponse));
            System.out.println("TMDB response saved successfully.");
        } catch (Exception e) {
            System.out.println("TMDB failed: " + e.getMessage());

            // Fallback to OMDb
            try {
                System.out.println("Falling back to OMDB...");
                String omdbResponse = omdbService.fetchMovies(detail.getPreferredGenre());
                suggestionsRepository.save(omdbRequestProcess.generateSuggestions(detail, omdbResponse));
                System.out.println("OMDB response saved successfully.");
            } catch (Exception omdbEx) {
                System.out.println("OMDB also failed: " + omdbEx.getMessage());
            }
        }
    }
}
