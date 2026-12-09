package com.fooddelivery.repository;
import com.fooddelivery.entity.MenuItem;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface MenuItemRepository extends JpaRepository<MenuItem,Long> {
 @Query("select m from MenuItem m join fetch m.restaurant join fetch m.category where m.available=true and m.restaurant.active=true and (:search = '' or lower(m.name) like concat('%',:search,'%') or lower(m.description) like concat('%',:search,'%')) and (:categoryId is null or m.category.id=:categoryId) and (:restaurantId is null or m.restaurant.id=:restaurantId) order by m.id asc")
 List<MenuItem> searchAvailable(@Param("search") String search,@Param("categoryId") Long categoryId,@Param("restaurantId") Long restaurantId);
 List<MenuItem> findByRestaurantIdAndAvailableTrue(Long restaurantId);
 java.util.Optional<MenuItem> findByNameIgnoreCaseAndRestaurantId(String name,Long restaurantId);
}
