package com.fooddelivery.entity;
import jakarta.persistence.*; import lombok.*; import java.math.BigDecimal;
@Entity @Table(name="order_items") @Getter @Setter @NoArgsConstructor
public class OrderItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="order_id",nullable=false) private FoodOrder order;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="menu_item_id",nullable=false) private MenuItem menuItem;
 @Column(name="item_name_snapshot",nullable=false) private String itemNameSnapshot;
 @Column(name="unit_price_snapshot",nullable=false,precision=10,scale=2) private BigDecimal unitPriceSnapshot;
 @Column(nullable=false) private int quantity;
}
