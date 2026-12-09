package com.fooddelivery.dto;

import com.fooddelivery.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public final class ApiDtos {
 private ApiDtos() {}
 public record CategoryDto(Long id,String name,String description){}
 public record RestaurantDto(Long id,String name,String description,String address,String cuisineType,Double rating,String imageUrl,boolean active, List<MenuItemDto> menuItems){}
 public record MenuItemDto(Long id,Long restaurantId,String restaurantName,Long categoryId,String categoryName,String name,String description,BigDecimal price,String imageUrl,boolean available){}
 public record AddressRequest(@NotBlank String street,@NotBlank String city,String label,String state,String pincode,boolean isDefault){}
 public record AddressDto(Long id,String label,String street,String city,String state,String pincode,boolean isDefault){}
 public record CartAddRequest(@NotNull Long menuItemId,@Min(1) int quantity,boolean replaceCart){}
 public record CartQuantityRequest(int quantity){}
 public record CartLineDto(Long menuItemId,String name,String description,String imageUrl,BigDecimal unitPrice,int quantity,BigDecimal lineTotal,Long restaurantId,String restaurantName){}
 public record CartDto(List<CartLineDto> items,BigDecimal subtotal,BigDecimal deliveryFee,int itemCount){}
 public record CouponValidateRequest(@NotBlank String code,@NotNull @DecimalMin("0.00") BigDecimal subtotal){}
 public record CouponDto(String code,DiscountType discountType,BigDecimal discountValue,BigDecimal minOrderAmount,boolean firstOrderOnly,LocalDate expiryDate){}
 public record CouponValidationDto(String code,BigDecimal discountAmount,BigDecimal deliveryFee,BigDecimal finalTotal){}
 public record PlaceOrderRequest(@NotNull Long addressId,String couponCode,PaymentMethod paymentMethod){}
 public record OrderLineDto(Long menuItemId,String itemName,BigDecimal unitPrice,int quantity,BigDecimal lineTotal){}
 public record PaymentDto(PaymentMethod paymentMethod,PaymentStatus paymentStatus,BigDecimal amount,LocalDateTime paidAt){}
 public record TrackingDto(OrderStatus currentStatus,int currentStep,List<OrderStatus> steps){}
 public record OrderDto(Long id,OrderStatus status,BigDecimal subtotal,BigDecimal discountAmount,BigDecimal deliveryFee,BigDecimal totalAmount,LocalDateTime createdAt,String restaurantName,AddressDto address,List<OrderLineDto> items,PaymentDto payment,TrackingDto tracking){}
 public record RestaurantUpsert(@NotBlank String name,String description,String address,String cuisineType,@DecimalMin("0.0") @DecimalMax("5.0") Double rating,String imageUrl,Boolean active){}
 public record MenuItemUpsert(@NotNull Long restaurantId,@NotNull Long categoryId,@NotBlank String name,String description,@NotNull @DecimalMin(value="0.0",inclusive=false) BigDecimal price,String imageUrl,Boolean available){}
 public record AvailabilityRequest(boolean available){}
 public record OrderStatusRequest(@NotNull OrderStatus status){}
 public record TopSellingItemDto(Long menuItemId,String name,long quantitySold,BigDecimal revenue){}
 public record AnalyticsDto(BigDecimal totalRevenue,long totalOrders,long pendingOrders,long deliveredOrders,Map<OrderStatus,Long> ordersByStatus,List<TopSellingItemDto> topSellingItems){}
}
