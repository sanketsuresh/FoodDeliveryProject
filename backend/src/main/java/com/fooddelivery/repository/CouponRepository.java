package com.fooddelivery.repository;
import com.fooddelivery.entity.Coupon; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import java.time.LocalDate; import java.util.*;
public interface CouponRepository extends JpaRepository<Coupon,Long> {
 Optional<Coupon> findByCodeIgnoreCase(String code);
 @Query("select c from Coupon c where c.active=true and (c.expiryDate is null or c.expiryDate>=:today)") List<Coupon> findActive(@Param("today") LocalDate today);
}
