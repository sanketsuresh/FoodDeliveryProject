package com.fooddelivery.repository;
import com.fooddelivery.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {  }
