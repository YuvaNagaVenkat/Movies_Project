package com.movies.moviedetails.service;

import com.movies.moviedetails.model.Details;
import com.movies.moviedetails.model.RegisterRequest;
import com.movies.moviedetails.repository.DetailsRepository;
import lombok.AllArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class DetailsService {
    private final DetailsRepository detailsRepository;
    private final UserValidationService userValidationService;
    private final RabbitTemplate rabbitTemplate;

    public Details register(RegisterRequest request) {
        if(!userValidationService.isValidUser(request.getUserId())) {
            throw new RuntimeException("Invalid User");
        }
        Details details = new Details();
        details.setUserId(request.getUserId());
        details.setPreferredGenre(request.getPreferredGenre());
        details.setPreferredLanguage(request.getPreferredLanguage());
        Details savedDetails = detailsRepository.save(details);
        //RabbitMq call
        rabbitTemplate.convertAndSend("detail.queue",savedDetails);
        return savedDetails;
    }

    public List<Details> getAllDetails() {
        return detailsRepository.findAll();
    }

    public Details getDetail(String id) {
        return detailsRepository.findById(id).orElse(null);
    }
}
