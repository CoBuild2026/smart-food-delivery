package service;
import domain.MenuItem;
import domain.Restaurant;
import java.util.ArrayList;
import java.util.List;

public class RestaurantCatalogService {
	private List<Restaurant> restaurants;

    public RestaurantCatalogService(List<Restaurant> restaurants) {
        this.restaurants = restaurants;
    }

    /**
     * Returns every restaurant, open or closed (used by managers).
     *
     * @return all restaurants
     */
    public List<Restaurant> getAllRestaurants() {
        return new ArrayList<>(restaurants);
    }
    
    // US1.2
    public List<Restaurant> getAvailableRestaurants() {
        List<Restaurant> openRestaurants = new ArrayList<>();
        for (Restaurant r : restaurants) {
            if (r.isOpen()) {
                openRestaurants.add(r);
            }
        }
        return openRestaurants;
    }

    // US1.3
    public List<MenuItem> getAvailableMenuItems(Restaurant restaurant) {
        List<MenuItem> availableItems = new ArrayList<>();
        if (restaurant != null && restaurant.getMenu() != null) {
            for (MenuItem item : restaurant.getMenu()) {
                if (item.isAvailable()) {
                    availableItems.add(item);
                }
            }
        }
        return availableItems;
    }
}
