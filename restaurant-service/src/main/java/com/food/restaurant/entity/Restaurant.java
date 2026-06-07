package com.food.restaurant.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "restaurants")
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String name;
    private String location;
    private String workingHours;
    private Double rating;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<MenuItem> menuItems = new ArrayList<>();

    public Restaurant() {}

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getWorkingHours() { return workingHours; }
    public Double getRating() { return rating; }
    public List<MenuItem> getMenuItems() { return menuItems; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setLocation(String location) { this.location = location; }
    public void setWorkingHours(String workingHours) { this.workingHours = workingHours; }
    public void setRating(Double rating) { this.rating = rating; }
    public void setMenuItems(List<MenuItem> menuItems) { this.menuItems = menuItems; }
}