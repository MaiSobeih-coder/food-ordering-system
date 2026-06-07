package com.food.restaurant.controller;

import com.food.restaurant.entity.MenuItem;
import com.food.restaurant.entity.Restaurant;
import com.food.restaurant.service.RestaurantService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping("/{id}")
    public Restaurant getRestaurant(@PathVariable String id) {
        return restaurantService.findById(id);
    }

    @GetMapping
    public List<Restaurant> getAllRestaurants() {
        return restaurantService.findAll();
    }

    @PostMapping
    public Restaurant createRestaurant(@RequestBody Restaurant restaurant) {
        return restaurantService.save(restaurant);
    }

    @GetMapping("/{id}/menu")
    public List<MenuItem> getMenu(@PathVariable String id) {
        return restaurantService.getMenu(id);
    }

    @GetMapping("/{id}/menu/{itemId}")
    public MenuItem getMenuItem(@PathVariable String id, @PathVariable String itemId) {
        return restaurantService.getMenuItem(id, itemId);
    }

    @PostMapping("/{id}/menu")
    public MenuItem addMenuItem(@PathVariable String id, @RequestBody MenuItem item) {
        return restaurantService.addMenuItem(id, item);
    }
}