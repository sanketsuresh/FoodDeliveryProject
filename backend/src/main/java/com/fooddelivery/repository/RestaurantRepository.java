package com.fooddelivery.repository;
import com.fooddelivery.entity.Restaurant;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface RestaurantRepository extends JpaRepository<Restaurant,Long> {
 @Query("select r from Restaurant r where r.active=true and (:search = '' or lower(r.name) like concat('%',:search,'%') or lower(r.description) like concat('%',:search,'%')) and (:cuisine = '' or lower(r.cuisineType)=:cuisine)")
 List<Restaurant> searchActive(@Param("search") String search,@Param("cuisine") String cuisine);
}
