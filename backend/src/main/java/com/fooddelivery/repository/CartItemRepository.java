package com.fooddelivery.repository;
import com.fooddelivery.entity.CartItem; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Modifying; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param; import java.util.*;
public interface CartItemRepository extends JpaRepository<CartItem,Long> {
 List<CartItem> findByUserIdOrderByIdAsc(Long userId); Optional<CartItem> findByUserIdAndMenuItemId(Long userId,Long menuItemId);
 @Modifying @Query("delete from CartItem c where c.user.id=:userId") void deleteAllForUser(@Param("userId") Long userId);
}
