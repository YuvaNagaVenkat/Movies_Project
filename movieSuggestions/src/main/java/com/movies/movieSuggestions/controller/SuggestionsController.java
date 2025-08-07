package com.movies.movieSuggestions.controller;

import com.movies.movieSuggestions.model.Suggestions;
import com.movies.movieSuggestions.service.SuggestionsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/suggestions")
public class SuggestionsController {
    private final SuggestionsService suggestionsService;
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Suggestions>> getUserSuggestions(@PathVariable String userId){
        return ResponseEntity.ok(suggestionsService.getUserSuggestions(userId));
    }

    @GetMapping("/detail/{detailId}")
    public ResponseEntity<Suggestions> getDetailSuggestions(@PathVariable String detailId){
        return ResponseEntity.ok(suggestionsService.getDetailSuggestions(detailId));
    }
}
