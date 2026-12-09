package com.fooddelivery.repository;
import com.fooddelivery.entity.Address; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface AddressRepository extends JpaRepository<Address,Long> { List<Address> findByUserIdOrderByIdDesc(Long userId); Optional<Address> findByIdAndUserId(Long id,Long userId); }
