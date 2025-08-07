package com.movies.moviedetails.repository;

import com.movies.moviedetails.model.Details;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetailsRepository extends MongoRepository<Details,String> {

}
