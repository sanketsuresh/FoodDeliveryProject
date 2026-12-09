package com.fooddelivery.config;

import com.fooddelivery.entity.*;
import com.fooddelivery.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Demo data for a fresh database. Menu entries are upserted by restaurant + item name,
 * so the seeder can be restarted without creating duplicate rows.
 *
 * To change a dish photo, edit its imageUrl directly in MENU_ITEMS below.
 * To add a dish, copy a MenuSeed entry and choose an existing restaurant/category name.
 */
@Component
public class DataSeeder implements CommandLineRunner {
    private static final String SPICE_GARDEN = "Spice Garden";
    private static final String OLIVE_STONE = "Olive & Stone";
    private static final String WOK_THIS_WAY = "Wok This Way";

    private static final String STARTERS = "Starters";
    private static final String MAINS = "Main Course";
    private static final String DESSERTS = "Desserts";
    private static final String DRINKS = "Beverages";

    /**
     * Add or edit demo food here.
     * imageUrl must be a direct image URL. The Unsplash URLs below are examples;
     * you can replace any one with your own hosted .jpg/.png/.webp URL.
     */
    private static final List<MenuSeed> MENU_ITEMS = List.of(
        new MenuSeed(SPICE_GARDEN, STARTERS, "Paneer Tikka", "Char-grilled cottage cheese", "249.00", "https://www.indianveggiedelight.com/wp-content/uploads/2021/08/air-fryer-paneer-tikka-featured.jpg"),
        new MenuSeed(SPICE_GARDEN, MAINS, "Butter Chicken", "Creamy tomato curry", "389.00", "https://www.indianhealthyrecipes.com/wp-content/uploads/2023/04/butter-chicken-recipe.jpg"),
        new MenuSeed(SPICE_GARDEN, MAINS, "Vegetable Biryani", "Fragrant basmati rice with vegetables", "299.00", "https://feastwithsafiya.com/wp-content/uploads/2021/10/Veg-Dum-Biryani.jpg"),
        new MenuSeed(SPICE_GARDEN, DESSERTS, "Gulab Jamun", "Warm syrup-soaked dumplings", "99.00", "https://bitesofindiaevan.com/wp-content/uploads/2024/11/Gulab-Jamun.png"),
        new MenuSeed(SPICE_GARDEN, STARTERS, "Samosa Chaat", "Crisp pastry, chickpeas and tangy chutneys", "149.00", "https://images.unsplash.com/photo-1601050690597-df0568f70950?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(SPICE_GARDEN, STARTERS, "Hara Bhara Kebab", "Spinach and green pea patties", "189.00", "https://images.unsplash.com/photo-1606491956689-2ea866880c84?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(SPICE_GARDEN, MAINS, "Dal Makhani", "Slow-cooked black lentils", "279.00", "https://images.unsplash.com/photo-1546833999-b9f581a1996d?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(SPICE_GARDEN, MAINS, "Chicken Tikka Masala", "Tandoori chicken in a rich curry", "399.00", "https://images.unsplash.com/photo-1603360946369-dc9bb6258143?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(SPICE_GARDEN, MAINS, "Palak Paneer", "Cottage cheese in creamy spinach", "319.00", "https://images.unsplash.com/photo-1585937421612-70a008356fbe?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(SPICE_GARDEN, DESSERTS, "Rasmalai", "Soft cheese dumplings in saffron milk", "129.00", "https://images.unsplash.com/photo-1563805042-7684c019e1cb?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(SPICE_GARDEN, MAINS, "Chole Bhature", "Spiced chickpeas with fluffy fried bread", "269.00", "https://images.unsplash.com/photo-1626132647523-66f5bf380027?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(SPICE_GARDEN, MAINS, "Chicken Biryani", "Aromatic basmati rice with slow-cooked chicken", "369.00", "https://images.unsplash.com/photo-1633945274405-b6c8069047b0?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(SPICE_GARDEN, STARTERS, "Aloo Tikki", "Crispy potato patties with mint chutney", "139.00", "https://images.unsplash.com/photo-1601050690117-94f5f6fa8bd7?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(SPICE_GARDEN, DRINKS, "Masala Chai", "Indian spiced tea", "69.00", "https://images.unsplash.com/photo-1571934811356-5cc061b6821f?auto=format&fit=crop&w=900&q=85"),

        new MenuSeed(OLIVE_STONE, STARTERS, "Bruschetta", "Tomato, basil and toasted bread", "189.00", "https://images.unsplash.com/photo-1572695157366-5e585ab2b69f?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, MAINS, "Margherita Pizza", "Tomato, mozzarella and basil", "349.00", "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, MAINS, "Penne Arrabbiata", "Penne in spicy tomato sauce", "329.00", "https://images.unsplash.com/photo-1473093295043-cdd812d0e601?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, DESSERTS, "Tiramisu", "Espresso-soaked mascarpone dessert", "179.00", "https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, STARTERS, "Garlic Bread", "Toasted bread with herbs and garlic", "159.00", "https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, STARTERS, "Caprese Salad", "Tomato, mozzarella and fresh basil", "229.00", "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, MAINS, "Fettuccine Alfredo", "Creamy parmesan pasta", "359.00", "https://images.unsplash.com/photo-1551183053-bf91a1d81141?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, MAINS, "Four Cheese Pizza", "Mozzarella, parmesan, gorgonzola and ricotta", "429.00", "https://images.unsplash.com/photo-1571407970349-bc81e7e96d47?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, MAINS, "Mushroom Risotto", "Creamy arborio rice with mushrooms", "369.00", "https://images.unsplash.com/photo-1476124369491-e7addf5db371?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, DESSERTS, "Panna Cotta", "Vanilla cream with berry compote", "159.00", "https://images.unsplash.com/photo-1488477181946-6428a0291777?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, MAINS, "Lasagna Bolognese", "Slow-braised beef layered with pasta", "389.00", "https://images.unsplash.com/photo-1574894709920-11b28e7367e3?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, MAINS, "Pesto Gnocchi", "Potato dumplings with basil pesto", "339.00", "https://images.unsplash.com/photo-1473093295043-cdd812d0e601?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, STARTERS, "Calamari Fritti", "Crispy calamari with lemon aioli", "279.00", "https://images.unsplash.com/photo-1599487488170-d11ec9c172f0?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(OLIVE_STONE, DRINKS, "Lemon Soda", "Fresh lemon with sparkling soda", "99.00", "https://images.unsplash.com/photo-1544145945-f90425340c7e"),

        new MenuSeed(WOK_THIS_WAY, STARTERS, "Veg Spring Rolls", "Crispy vegetable rolls", "169.00", "https://images.unsplash.com/photo-1544025162-d76694265947?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(WOK_THIS_WAY, MAINS, "Chicken Teriyaki Bowl", "Grilled chicken with steamed rice", "359.00", "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(WOK_THIS_WAY, MAINS, "Chilli Garlic Noodles", "Wok-tossed noodles", "279.00", "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(WOK_THIS_WAY, DRINKS, "Mango Iced Tea", "Fresh brewed iced tea", "89.00", "https://images.unsplash.com/photo-1556679343-c7306c1976bc?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(WOK_THIS_WAY, STARTERS, "Pork Dumplings", "Steamed dumplings with ginger soy", "219.00", "https://images.unsplash.com/photo-1563245372-f21724e3856d?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(WOK_THIS_WAY, STARTERS, "Crispy Tofu Bites", "Golden tofu with sesame dip", "189.00", "https://images.unsplash.com/photo-1546069901-d5bfd2cbfb1f?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(WOK_THIS_WAY, MAINS, "Vegetable Fried Rice", "Wok-tossed rice with seasonal vegetables", "249.00", "https://images.unsplash.com/photo-1512058564366-18510be2db19?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(WOK_THIS_WAY, MAINS, "Kung Pao Chicken", "Chicken, peanuts and dried chillies", "379.00", "https://images.unsplash.com/photo-1603360946369-dc9bb6258143?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(WOK_THIS_WAY, DRINKS, "Lychee Lemonade", "Sparkling lemonade with lychee", "119.00", "https://images.unsplash.com/photo-1544145945-f90425340c7e"),
        new MenuSeed(WOK_THIS_WAY, MAINS, "Schezwan Fried Rice", "Spicy wok-fried rice with vegetables", "269.00", "https://images.unsplash.com/photo-1603133872878-684f208fb84b?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(WOK_THIS_WAY, MAINS, "Pad Thai", "Rice noodles, peanuts and tamarind", "329.00", "https://images.unsplash.com/photo-1559314809-0d155014e29e?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(WOK_THIS_WAY, MAINS, "Crispy Chilli Chicken", "Crunchy chicken in sweet chilli glaze", "349.00", "https://images.unsplash.com/photo-1603360946369-dc9bb6258143?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(WOK_THIS_WAY, MAINS, "Veg Hakka Noodles", "Stir-fried noodles with crisp vegetables", "259.00", "https://images.unsplash.com/photo-1585032226651-759b368d7246?auto=format&fit=crop&w=900&q=85"),
        new MenuSeed(WOK_THIS_WAY, DESSERTS, "Mochi Ice Cream", "Soft rice cakes with ice cream", "149.00", "https://images.unsplash.com/photo-1563805042-7684c019e1cb?auto=format&fit=crop&w=900&q=85")
    );

    private final UserRepository users;
    private final RestaurantRepository restaurants;
    private final CategoryRepository categories;
    private final MenuItemRepository menuItems;
    private final CouponRepository coupons;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository users, RestaurantRepository restaurants, CategoryRepository categories,
                      MenuItemRepository menuItems, CouponRepository coupons, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.restaurants = restaurants;
        this.categories = categories;
        this.menuItems = menuItems;
        this.coupons = coupons;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedDemoUsers();
        seedRestaurants();
        seedCategories();
        seedMenuItems();
        seedCoupons();
    }

    private void seedDemoUsers() {
        if (users.count() > 0) return;
        users.save(user("Demo Admin", "admin@demo.com", "admin123", Role.ADMIN));
        users.save(user("Demo Customer", "customer@demo.com", "demo123", Role.CUSTOMER));
    }

    private User user(String name, String email, String password, Role role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        return user;
    }

    private void seedRestaurants() {
        if (restaurants.count() > 0) return;
        restaurants.saveAll(List.of(
            restaurant(SPICE_GARDEN, "Indian favorites made fresh", "12 Market Street", "Indian", 4.7,
                "https://images.unsplash.com/photo-1585937421612-70a008356fbe?auto=format&fit=crop&w=1000&q=85"),
            restaurant(OLIVE_STONE, "Wood-fired Italian kitchen", "8 Lake Road", "Italian", 4.6,
                "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=1000&q=85"),
            restaurant(WOK_THIS_WAY, "Fast and fresh Asian bowls", "42 Park Avenue", "Asian", 4.5,
                "https://images.unsplash.com/photo-1512058564366-18510be2db19?auto=format&fit=crop&w=1000&q=85")
        ));
    }

    private Restaurant restaurant(String name, String description, String address, String cuisine,
                                  double rating, String imageUrl) {
        Restaurant restaurant = new Restaurant();
        restaurant.setName(name);
        restaurant.setDescription(description);
        restaurant.setAddress(address);
        restaurant.setCuisineType(cuisine);
        restaurant.setRating(rating);
        restaurant.setImageUrl(imageUrl);
        restaurant.setActive(true);
        return restaurant;
    }

    private void seedCategories() {
        if (categories.count() > 0) return;
        categories.saveAll(List.of(
            category(STARTERS, "Small plates and appetizers"),
            category(MAINS, "Hearty meals"),
            category(DESSERTS, "Sweet treats"),
            category(DRINKS, "Drinks and refreshments")
        ));
    }

    private Category category(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return category;
    }

    private void seedMenuItems() {
        Map<String, Restaurant> restaurantByName = restaurants.findAll().stream()
            .collect(Collectors.toMap(Restaurant::getName, Function.identity()));
        Map<String, Category> categoryByName = categories.findAll().stream()
            .collect(Collectors.toMap(Category::getName, Function.identity()));

        // Soft-retire dishes removed from the demo catalog while preserving past order references.
        Restaurant wokThisWay = restaurantByName.get(WOK_THIS_WAY);
        if (wokThisWay != null) {
            menuItems.findByNameIgnoreCaseAndRestaurantId("Beef Ramen", wokThisWay.getId())
                .ifPresent(item -> {
                    item.setAvailable(false);
                    menuItems.save(item);
                });
        }

        for (MenuSeed seed : MENU_ITEMS) {
            Restaurant restaurant = restaurantByName.get(seed.restaurant());
            Category category = categoryByName.get(seed.category());
            if (restaurant == null || category == null) continue;

            MenuItem item = menuItems.findByNameIgnoreCaseAndRestaurantId(seed.name(), restaurant.getId())
                .orElseGet(MenuItem::new);
            boolean isNew = item.getId() == null;
            item.setRestaurant(restaurant);
            item.setCategory(category);
            item.setName(seed.name());
            item.setDescription(seed.description());
            item.setPrice(new BigDecimal(seed.price()));
            item.setImageUrl(seed.imageUrl());
            if (isNew) item.setAvailable(true);
            menuItems.save(item);
        }
    }

    private void seedCoupons() {
        if (coupons.count() > 0) return;
        coupons.saveAll(List.of(
            coupon("FIRST50", DiscountType.PERCENTAGE, "50", BigDecimal.ZERO, true),
            coupon("SAVE20", DiscountType.FLAT, "20", new BigDecimal("300.00"), false)
        ));
    }

    private Coupon coupon(String code, DiscountType type, String value, BigDecimal minimum, boolean firstOrderOnly) {
        Coupon coupon = new Coupon();
        coupon.setCode(code);
        coupon.setDiscountType(type);
        coupon.setDiscountValue(new BigDecimal(value));
        coupon.setMinOrderAmount(minimum);
        coupon.setFirstOrderOnly(firstOrderOnly);
        coupon.setActive(true);
        coupon.setExpiryDate(LocalDate.now().plusYears(1));
        return coupon;
    }

    private record MenuSeed(String restaurant, String category, String name, String description,
                            String price, String imageUrl) { }
}
