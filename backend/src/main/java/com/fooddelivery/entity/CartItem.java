package com.fooddelivery.entity;
import jakarta.persistence.*; import lombok.*; import java.time.LocalDateTime;
@Entity @Table(name="cart_items",uniqueConstraints=@UniqueConstraint(columnNames={"user_id","menu_item_id"})) @Getter @Setter @NoArgsConstructor
public class CartItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private User user;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="menu_item_id",nullable=false) private MenuItem menuItem;
 @Column(nullable=false) private int quantity;
 @Column(name="added_at",nullable=false) private LocalDateTime addedAt=LocalDateTime.now();
}
