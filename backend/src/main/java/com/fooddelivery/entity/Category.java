package com.fooddelivery.entity;
import jakarta.persistence.*; import lombok.*; import java.util.*;
@Entity @Table(name="categories") @Getter @Setter @NoArgsConstructor
public class Category {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true) private String name; @Column(columnDefinition="TEXT") private String description;
 @OneToMany(mappedBy="category") private List<MenuItem> menuItems=new ArrayList<>();
}
