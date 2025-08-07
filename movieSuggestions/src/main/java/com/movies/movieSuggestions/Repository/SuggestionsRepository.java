package com.movies.movieSuggestions.Repository;

import com.movies.movieSuggestions.model.Suggestions;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SuggestionsRepository extends MongoRepository<Suggestions,String> {
    List<Suggestions> findByUserId(String userId);

    Suggestions findByDetailId(String detailId);
}
