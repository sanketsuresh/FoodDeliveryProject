package com.fooddelivery.api;
import com.fooddelivery.dto.ApiDtos.*; import com.fooddelivery.service.FoodDeliveryService; import jakarta.validation.Valid; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/coupons") public class CouponController {
 private final FoodDeliveryService service; public CouponController(FoodDeliveryService service){this.service=service;}
 @GetMapping("/active") public List<CouponDto> active(){return service.activeCoupons();}
 @PostMapping("/validate") public CouponValidationDto validate(Authentication auth,@Valid @RequestBody CouponValidateRequest request){return service.validateCoupon(auth.getName(),request.code(),request.subtotal());}
}
