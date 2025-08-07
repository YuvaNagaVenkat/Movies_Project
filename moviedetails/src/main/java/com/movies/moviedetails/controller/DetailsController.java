package com.movies.moviedetails.controller;

import com.movies.moviedetails.model.Details;
import com.movies.moviedetails.model.RegisterRequest;
import com.movies.moviedetails.service.DetailsService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/details")
@AllArgsConstructor
public class DetailsController {
    private final DetailsService detailsService;
    @PostMapping("/register")
    public ResponseEntity<Details> register(@RequestBody RegisterRequest request){
        return ResponseEntity.ok(detailsService.register(request));
    }

    @GetMapping
    public ResponseEntity<List<Details>> getAllDetails(){
        return ResponseEntity.ok(detailsService.getAllDetails());
    }

    @GetMapping("/{detailId}")
    public ResponseEntity<Details> getDetail(@PathVariable String detailId){
        return ResponseEntity.ok(detailsService.getDetail(detailId));
    }
}
