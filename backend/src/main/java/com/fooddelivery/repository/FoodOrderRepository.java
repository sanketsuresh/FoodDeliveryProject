package com.fooddelivery.repository;
import com.fooddelivery.entity.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import java.util.*;
public interface FoodOrderRepository extends JpaRepository<FoodOrder,Long> {
 List<FoodOrder> findByUserIdOrderByCreatedAtDesc(Long userId);
 long countByUserId(Long userId);
 @Query("select o from FoodOrder o join fetch o.user join fetch o.restaurant join fetch o.address left join fetch o.coupon left join fetch o.payment where (:status is null or o.status=:status) order by o.createdAt desc") List<FoodOrder> adminOrders(@Param("status") OrderStatus status);
 @Query("select oi.menuItem.id, oi.itemNameSnapshot, sum(oi.quantity), sum(oi.unitPriceSnapshot*oi.quantity) from OrderItem oi join oi.order o where o.status= :delivered group by oi.menuItem.id, oi.itemNameSnapshot order by sum(oi.quantity) desc") List<Object[]> topSelling(@Param("delivered") OrderStatus delivered,org.springframework.data.domain.Pageable pageable);
 long countByStatus(OrderStatus status);
 @Query("select coalesce(sum(o.totalAmount),0) from FoodOrder o where o.status=:status") java.math.BigDecimal revenueByStatus(@Param("status") OrderStatus status);
}
