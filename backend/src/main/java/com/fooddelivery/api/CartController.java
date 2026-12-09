package com.fooddelivery.api;
import com.fooddelivery.dto.ApiDtos.*; import com.fooddelivery.service.FoodDeliveryService; import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/cart") public class CartController {
 private final FoodDeliveryService service; public CartController(FoodDeliveryService service){this.service=service;}
 @GetMapping public CartDto get(Authentication auth){return service.getCart(auth.getName());}
 @PostMapping("/items") public CartDto add(Authentication auth,@Valid @RequestBody CartAddRequest request){return service.addCartItem(auth.getName(),request);}
 @PutMapping("/items/{menuItemId}") public CartDto update(Authentication auth,@PathVariable Long menuItemId,@RequestBody CartQuantityRequest request){return service.updateCartItem(auth.getName(),menuItemId,request.quantity());}
 @DeleteMapping("/items/{menuItemId}") public CartDto remove(Authentication auth,@PathVariable Long menuItemId){return service.removeCartItem(auth.getName(),menuItemId);}
 @DeleteMapping public ResponseEntity<Void> clear(Authentication auth){service.clearCart(auth.getName());return ResponseEntity.noContent().build();}
}
