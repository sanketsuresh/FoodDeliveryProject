package com.fooddelivery.entity;
import jakarta.persistence.*; import lombok.*; import java.math.BigDecimal; import java.time.LocalDateTime; import java.util.*;
@Entity @Table(name="orders") @Getter @Setter @NoArgsConstructor
public class FoodOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private User user;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="restaurant_id",nullable=false) private Restaurant restaurant;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="address_id",nullable=false) private Address address;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="coupon_id") private Coupon coupon;
 @Column(nullable=false,precision=10,scale=2) private BigDecimal subtotal;
 @Column(name="discount_amount",nullable=false,precision=10,scale=2) private BigDecimal discountAmount;
 @Column(name="delivery_fee",nullable=false,precision=10,scale=2) private BigDecimal deliveryFee;
 @Column(name="total_amount",nullable=false,precision=10,scale=2) private BigDecimal totalAmount;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private OrderStatus status=OrderStatus.PLACED;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt=LocalDateTime.now();
 @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true) private List<OrderItem> items=new ArrayList<>();
 @OneToOne(mappedBy="order",cascade=CascadeType.ALL) private Payment payment;
}
