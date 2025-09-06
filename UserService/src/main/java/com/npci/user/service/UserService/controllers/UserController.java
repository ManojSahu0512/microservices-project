package com.npci.user.service.UserService.controllers;

import com.npci.user.service.UserService.entities.User;
import com.npci.user.service.UserService.services.UserService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Slf4j
@RestController
@RequestMapping("/users")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

   @Autowired
    private UserService userService;

   @PostMapping
   public ResponseEntity<User> createUser(@RequestBody User user){
       User user1=userService.saveUser(user);

       return ResponseEntity.status(HttpStatus.CREATED).body(user1);
   }
   // int retryCount=1;
   @GetMapping("/{userId}")
   @CircuitBreaker(name = "ratingHotelBreaker",fallbackMethod = "ratingHotelFallback")
   //@Retry(name = "ratingHotelService",fallbackMethod = "ratingHotelFallback")
  // @RateLimiter(name = "userRateLimiter",fallbackMethod = "ratingHotelFallback")
   public ResponseEntity<User> getSingleUser(@PathVariable  String userId){

       //logger.info("Retry count: {}",retryCount);
       //retryCount++;

       User user=userService.getUser(userId);


       return ResponseEntity.ok(user);

   }


   //creating fallback method for circuit breaker
    public ResponseEntity<User> ratingHotelFallback(String userId,Exception ex){

       logger.info("fallback is executed because service is down"+ex.getMessage());


       User user=User.builder()
               .email("dummy@gmail.com")
               .name("dummy")
               .about("this user is created dummy because some services down")
               .build();
       return new ResponseEntity<>(user,HttpStatus.OK);
    }

   @GetMapping
   public ResponseEntity<List<User>> getAllUser(){
      List<User> allUser= userService.getAllUser();
      return ResponseEntity.ok(allUser);
   }
}
