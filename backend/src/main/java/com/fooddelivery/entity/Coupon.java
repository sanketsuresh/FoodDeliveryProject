package com.fooddelivery.entity;
import jakarta.persistence.*; import lombok.*; import java.math.BigDecimal; import java.time.LocalDate;
@Entity @Table(name="coupons") @Getter @Setter @NoArgsConstructor
public class Coupon {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true) private String code;
 @Enumerated(EnumType.STRING) @Column(name="discount_type",nullable=false) private DiscountType discountType;
 @Column(name="discount_value",nullable=false,precision=10,scale=2) private BigDecimal discountValue;
 @Column(name="min_order_amount",nullable=false,precision=10,scale=2) private BigDecimal minOrderAmount=BigDecimal.ZERO;
 @Column(name="first_order_only",nullable=false) private boolean firstOrderOnly;
 @Column(nullable=false) private boolean active=true;
 @Column(name="expiry_date") private LocalDate expiryDate;
}
