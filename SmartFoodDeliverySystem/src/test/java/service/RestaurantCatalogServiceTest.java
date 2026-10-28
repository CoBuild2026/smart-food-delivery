package service;

import domain.MenuItem;
import domain.Restaurant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantCatalogServiceTest {

    private RestaurantCatalogService catalogService;
    private Restaurant openRestaurant;
    private Restaurant closedRestaurant;

    @BeforeEach
    void setUp() {
        openRestaurant = new Restaurant("R1", "Burger House", true);
        closedRestaurant = new Restaurant("R2", "Pizza Palace", false);

        MenuItem item1 = new MenuItem("M1", "Burger", 8.50, true);
        MenuItem item2 = new MenuItem("M2", "Salad", 5.00, false);

        openRestaurant.addMenuItem(item1);
        openRestaurant.addMenuItem(item2);

        List<Restaurant> restaurants = new ArrayList<>();
        restaurants.add(openRestaurant);
        restaurants.add(closedRestaurant);

        catalogService = new RestaurantCatalogService(restaurants);
    }

    @Test
    void testGetOpenRestaurants() {
        List<Restaurant> openList = catalogService.getAvailableRestaurants();
        assertEquals(1, openList.size());
        assertEquals("Burger House", openList.get(0).getName());
    }

    @Test
    void testGetAvailableMenuItems() {
        List<MenuItem> availableItems = catalogService.getAvailableMenuItems(openRestaurant);
        assertEquals(1, availableItems.size());
        assertEquals("Burger", availableItems.get(0).getName());
    }

    @Test
    void testMenuItemPrice() {
        List<MenuItem> availableItems = catalogService.getAvailableMenuItems(openRestaurant);
        assertEquals(8.50, availableItems.get(0).getPrice());
    }
    @Test
    void testClosedRestaurantWithMenuIsNotDisplayed() {
        closedRestaurant.addMenuItem(
            new MenuItem("M3", "Pizza", 10.0, true)
        );

        List<Restaurant> restaurants =
            catalogService.getAvailableRestaurants();

        assertFalse(restaurants.contains(closedRestaurant));
    }
    @Test
    void testGetAvailableMenuItemsWithNullRestaurant() {
        List<MenuItem> items =
            catalogService.getAvailableMenuItems(null);

        assertNotNull(items);
        assertTrue(items.isEmpty());
    }
}