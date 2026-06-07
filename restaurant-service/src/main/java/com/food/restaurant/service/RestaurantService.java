package com.food.restaurant.service;

import com.food.restaurant.entity.MenuItem;
import com.food.restaurant.entity.Restaurant;
import com.food.restaurant.repository.RestaurantRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    public Restaurant findById(String id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Restaurant not found: " + id));
    }

    public List<Restaurant> findAll() {
        return restaurantRepository.findAll();
    }

    public Restaurant save(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }

    public MenuItem addMenuItem(String restaurantId, MenuItem item) {
        Restaurant restaurant = findById(restaurantId);
        restaurant.getMenuItems().add(item);
        restaurantRepository.save(restaurant);
        return item;
    }

    public List<MenuItem> getMenu(String restaurantId) {
        return findById(restaurantId).getMenuItems();
    }

    public MenuItem getMenuItem(String restaurantId, String itemId) {
        return getMenu(restaurantId).stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Menu item not found"));
    }
}