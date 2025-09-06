package com.npci.user.service.UserService.external.services;

import com.npci.user.service.UserService.entities.Rating;
import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;


@FeignClient(name = "RATINGSERVICE")
public interface RatingService {
    //get

    //POST
    @PostMapping("/ratings")
    public Rating createRating(Rating value); //this url end points comes from rating microservice

    //PUT
    @PutMapping("/ratings/{ratingId}")
    public Rating updateRating(@PathVariable String ratingId, Rating rating);

    @DeleteMapping("/ratings/{ratingId}")
    public void deleteRating(@PathVariable String ratingId);

}

