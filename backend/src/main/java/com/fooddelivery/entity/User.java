package com.fooddelivery.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity @Table(name="users") @Getter @Setter @NoArgsConstructor
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name;
 @Column(nullable=false, unique=true) private String email;
 @Column(name="password_hash", nullable=false) private String passwordHash;
 private String phone;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role=Role.CUSTOMER;
 @Column(name="created_at", nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 @OneToMany(mappedBy="user") private List<Address> addresses=new ArrayList<>();
 @OneToMany(mappedBy="user") private List<CartItem> cartItems=new ArrayList<>();
 @OneToMany(mappedBy="user") private List<FoodOrder> orders=new ArrayList<>();
}
