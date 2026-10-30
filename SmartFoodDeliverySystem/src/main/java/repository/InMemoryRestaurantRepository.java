package repository;

import domain.Restaurant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRestaurantRepository implements RestaurantRepository {
    private final Map<String, Restaurant> restaurants = new HashMap<>();

    @Override
    public void save(Restaurant restaurant) {
        restaurants.put(restaurant.getId(), restaurant); 
    }

    @Override
    public Optional<Restaurant> findById(String restaurantId) {
        return Optional.ofNullable(restaurants.get(restaurantId));
    }

    @Override
    public List<Restaurant> findAll() {
        return new ArrayList<>(restaurants.values());
    }
}