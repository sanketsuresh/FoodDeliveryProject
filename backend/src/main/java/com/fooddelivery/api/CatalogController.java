package com.fooddelivery.api;
import com.fooddelivery.dto.ApiDtos.*; import com.fooddelivery.service.FoodDeliveryService; import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController public class CatalogController {
 private final FoodDeliveryService service; public CatalogController(FoodDeliveryService service){this.service=service;}
 @GetMapping("/api/restaurants") public List<RestaurantDto> restaurants(@RequestParam(required=false) String search,@RequestParam(required=false) String cuisine){return service.restaurants(search,cuisine);}
 @GetMapping("/api/restaurants/{id}") public RestaurantDto restaurant(@PathVariable Long id){return service.restaurantDetails(id);}
 @GetMapping("/api/categories") public List<CategoryDto> categories(){return service.categories();}
 @GetMapping("/api/menu") public List<MenuItemDto> menu(@RequestParam(required=false) String search,@RequestParam(required=false) Long categoryId,@RequestParam(required=false) Long restaurantId){return service.menu(search,categoryId,restaurantId);}
 @GetMapping("/api/addresses") public List<AddressDto> addresses(Authentication auth){return service.addresses(auth.getName());}
 @PostMapping("/api/addresses") public ResponseEntity<AddressDto> createAddress(Authentication auth,@Valid @RequestBody AddressRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.createAddress(auth.getName(),request));}
 @PutMapping("/api/addresses/{id}") public AddressDto updateAddress(Authentication auth,@PathVariable Long id,@Valid @RequestBody AddressRequest request){return service.updateAddress(auth.getName(),id,request);}
 @DeleteMapping("/api/addresses/{id}") public ResponseEntity<Void> deleteAddress(Authentication auth,@PathVariable Long id){service.deleteAddress(auth.getName(),id);return ResponseEntity.noContent().build();}
}
