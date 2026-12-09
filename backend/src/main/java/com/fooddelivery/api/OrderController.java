package com.fooddelivery.api;
import com.fooddelivery.dto.ApiDtos.*; import com.fooddelivery.service.FoodDeliveryService; import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/orders") public class OrderController {
 private final FoodDeliveryService service; public OrderController(FoodDeliveryService service){this.service=service;}
 @PostMapping public ResponseEntity<OrderDto> place(Authentication auth,@Valid @RequestBody PlaceOrderRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.placeOrder(auth.getName(),request));}
 @GetMapping("/my") public List<OrderDto> mine(Authentication auth){return service.myOrders(auth.getName());}
 @GetMapping("/{id}") public OrderDto detail(Authentication auth,@PathVariable Long id){return service.getOrder(auth.getName(),id);}
}
