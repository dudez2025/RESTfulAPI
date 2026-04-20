package com.example.bffservice.controller;

import com.example.bffservice.model.Order;
import com.example.bffservice.model.User;
import com.example.bffservice.model.UserProfile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/site-bff")
public class BffController {
    
    private final WebClient userWebClient;
    private final WebClient orderWebClient;
    
    @Autowired
    public BffController(
            @Value("${user.service.url}") String userServiceUrl,
            @Value("${order.service.url}") String orderServiceUrl) {
        this.userWebClient = WebClient.builder()
                .baseUrl(userServiceUrl)
                .build();
        this.orderWebClient = WebClient.builder()
                .baseUrl(orderServiceUrl)
                .build();
    }
    
    @GetMapping("/user/{userId}")
    public Mono<ResponseEntity<UserProfile>> getUserProfile(@PathVariable Long userId) {
        Mono<User> userMono = userWebClient.get()
                .uri("/api/users/{userId}", userId)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        response -> Mono.error(new RuntimeException("User service error")))
                .bodyToMono(User.class)
                .onErrorResume(e -> Mono.empty());
        
        Mono<List<Order>> ordersMono = orderWebClient.get()
                .uri("/api/orders/by-user/{userId}", userId)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        response -> Mono.error(new RuntimeException("Order service error")))
                .bodyToMono(new ParameterizedTypeReference<List<Order>>() {})
                .onErrorResume(e -> Mono.just(List.of()));
        
        return Mono.zip(userMono, ordersMono)
                .map(tuple -> {
                    User user = tuple.getT1();
                    List<Order> orders = tuple.getT2();
                    
                    if (user == null) {
                        return ResponseEntity.notFound().build();
                    }
                    
                    UserProfile userProfile = new UserProfile(user, orders);
                    return ResponseEntity.ok(userProfile);
                });
    }
}