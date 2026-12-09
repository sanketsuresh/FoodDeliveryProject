package com.fooddelivery.api;
import com.fooddelivery.dto.ApiDtos.*; import com.fooddelivery.entity.OrderStatus; import com.fooddelivery.service.FoodDeliveryService; import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/admin") public class AdminController {
 private final FoodDeliveryService service; public AdminController(FoodDeliveryService service){this.service=service;}
 @GetMapping("/restaurants") public List<RestaurantDto> restaurants(){return service.adminRestaurants();}
 @PostMapping("/restaurants") public ResponseEntity<RestaurantDto> createRestaurant(@Valid @RequestBody RestaurantUpsert request){return ResponseEntity.status(HttpStatus.CREATED).body(service.saveRestaurant(request,null));}
 @PutMapping("/restaurants/{id}") public RestaurantDto updateRestaurant(@PathVariable Long id,@Valid @RequestBody RestaurantUpsert request){return service.saveRestaurant(request,id);}
 @DeleteMapping("/restaurants/{id}") public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id){service.deleteRestaurant(id);return ResponseEntity.noContent().build();}
 @GetMapping("/menu") public List<MenuItemDto> menu(){return service.adminMenu();}
 @PostMapping("/menu") public ResponseEntity<MenuItemDto> createMenuItem(@Valid @RequestBody MenuItemUpsert request){return ResponseEntity.status(HttpStatus.CREATED).body(service.saveMenuItem(request,null));}
 @PutMapping("/menu/{id}") public MenuItemDto updateMenuItem(@PathVariable Long id,@Valid @RequestBody MenuItemUpsert request){return service.saveMenuItem(request,id);}
 @DeleteMapping("/menu/{id}") public ResponseEntity<Void> deleteMenuItem(@PathVariable Long id){service.deleteMenuItem(id);return ResponseEntity.noContent().build();}
 @PatchMapping("/menu/{id}/availability") public MenuItemDto availability(@PathVariable Long id,@Valid @RequestBody AvailabilityRequest request){return service.availability(id,request.available());}
 @GetMapping("/orders") public List<OrderDto> orders(@RequestParam(required=false) OrderStatus status){return service.adminOrders(status);}
 @PatchMapping("/orders/{id}/status") public OrderDto status(@PathVariable Long id,@Valid @RequestBody OrderStatusRequest request){return service.updateOrderStatus(id,request.status());}
 @GetMapping("/analytics") public AnalyticsDto analytics(){return service.analytics();}
}
