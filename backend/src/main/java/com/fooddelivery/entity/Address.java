package com.fooddelivery.entity;
import jakarta.persistence.*; import lombok.*; import java.util.*;
@Entity @Table(name="addresses") @Getter @Setter @NoArgsConstructor
public class Address {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private User user;
 private String label; @Column(nullable=false) private String street; @Column(nullable=false) private String city; private String state; private String pincode;
 @Column(name="is_default",nullable=false) private boolean isDefault;
 @OneToMany(mappedBy="address") private List<FoodOrder> orders=new ArrayList<>();
}
