package com.fooddelivery.entity;
import jakarta.persistence.*; import lombok.*; import java.math.BigDecimal; import java.util.*;
@Entity @Table(name="menu_items") @Getter @Setter @NoArgsConstructor
public class MenuItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="restaurant_id",nullable=false) private Restaurant restaurant;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="category_id",nullable=false) private Category category;
 @Column(nullable=false) private String name; @Column(columnDefinition="TEXT") private String description;
 @Column(nullable=false,precision=10,scale=2) private BigDecimal price; @Column(name="image_url") private String imageUrl;
 @Column(nullable=false) private boolean available=true;
 @OneToMany(mappedBy="menuItem") private List<CartItem> cartItems=new ArrayList<>();
 @OneToMany(mappedBy="menuItem") private List<OrderItem> orderItems=new ArrayList<>();
}
