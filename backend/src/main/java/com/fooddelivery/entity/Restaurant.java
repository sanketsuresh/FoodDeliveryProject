package com.fooddelivery.entity;

import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime; import java.util.*;
@Entity @Table(name="restaurants") @Getter @Setter @NoArgsConstructor
public class Restaurant {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name; @Column(columnDefinition="TEXT") private String description; private String address;
 @Column(name="cuisine_type") private String cuisineType; private Double rating; @Column(name="image_url") private String imageUrl;
 @Column(nullable=false) private boolean active=true; @Column(name="created_at",nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 @OneToMany(mappedBy="restaurant") private List<MenuItem> menuItems=new ArrayList<>();
 @OneToMany(mappedBy="restaurant") private List<FoodOrder> orders=new ArrayList<>();
}
