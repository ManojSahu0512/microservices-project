package com.npci.user.service.UserService.impl;

import com.npci.user.service.UserService.entities.Hotel;
import com.npci.user.service.UserService.entities.Rating;
import com.npci.user.service.UserService.entities.User;
import com.npci.user.service.UserService.exceptions.ResourceNotFoundException;
import com.npci.user.service.UserService.external.services.HotelService;
import com.npci.user.service.UserService.repositories.UserRepository;
import com.npci.user.service.UserService.services.UserService;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;


    @Autowired
    RestTemplate restTemplate;

    @Autowired
    private HotelService hotelService;

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    @Override
    public User saveUser(User user) {

        String randomUserId= UUID.randomUUID().toString();
        user.setUserId(randomUserId);
        return userRepository.save(user);
    }

    @Override
    public List<User> getAllUser() {
        return userRepository.findAll();
    }

    @Override
    public User getUser(String userId) {
        //get user from database with the help of user repository
        User user= userRepository.findById(userId).orElseThrow(()->new ResourceNotFoundException("User with given id is not found on server!!:"+userId));
        //fetch rating of the above user from RATING-SERVICE

        Rating[] ratingOfUser=restTemplate.getForObject("http://RATINGSERVICE/ratings/users/"+user.getUserId(),Rating[].class);
        logger.info("Ratings: {}",ratingOfUser);

        List<Rating> ratings= Arrays.stream(ratingOfUser).toList();

        List<Rating> ratingList =ratings.stream().map(rating -> {
            logger.info("Fetching hotel for ratingId={}, hotelId={}", rating.getRatingId(), rating.getHotelId());
            //api call to hotel service to get the hotel
           //http://localhost:8082/hotels/17ef6ad7-762d-4ee2-b2de-00e542a9fc49
           //ResponseEntity<Hotel> forEntity= restTemplate.getForEntity("http://HOTELSERVICE/hotels/17ef6ad7-762d-4ee2-b2de-00e542a9fc49", Hotel.class);

          // Hotel hotel=forEntity.getBody();

            if (rating.getHotelId() == null || rating.getHotelId().isBlank()) {
                logger.warn("Skipping hotel fetch because hotelId is null for rating {}", rating.getRatingId());
                return rating;
            }

            Hotel hotel=hotelService.getHotel(rating.getHotelId());
           //logger.info("response status code: {}",forEntity.getStatusCode());
            //set the hotel to rating

            rating.setHotel(hotel);
            //return the rating
            return rating;
        }).toList();
        user.setRatings(ratingList);
        return  user;

    }
}
