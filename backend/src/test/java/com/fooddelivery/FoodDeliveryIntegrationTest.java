package com.fooddelivery;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FoodDeliveryIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void healthCatalogSearchCategoryAndActiveOffers() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        MvcResult categoriesResult=mvc.perform(get("/api/categories")).andExpect(status().isOk()).andExpect(jsonPath("$",hasSize(4))).andReturn();
        JsonNode categories=json.readTree(categoriesResult.getResponse().getContentAsString());
        long mains=0;
        for(JsonNode c:categories) if("Main Course".equals(c.get("name").asText())) mains=c.get("id").asLong();
        mvc.perform(get("/api/menu")).andExpect(status().isOk()).andExpect(jsonPath("$",hasSize(greaterThanOrEqualTo(42))));
        mvc.perform(get("/api/menu").param("search","vEgEtAbLe BiRyAnI")).andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Vegetable Biryani"));
        mvc.perform(get("/api/menu").param("categoryId",String.valueOf(mains))).andExpect(status().isOk()).andExpect(jsonPath("$",hasSize(greaterThan(0))));
        mvc.perform(get("/api/coupons/active")).andExpect(status().isOk()).andExpect(jsonPath("$[*].code",hasItems("FIRST50","SAVE20")));
    }

    @Test
    void phoneOtpRegistrationLoginAndInvalidOtp() throws Exception {
        String phone="+1555"+UUID.randomUUID().toString().replace("-","").substring(0,8);
        mvc.perform(post("/api/auth/otp/send").contentType("application/json").content(json.writeValueAsString(new OtpSend(phone))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.demoCode").value("123456"));
        mvc.perform(post("/api/auth/otp/verify").contentType("application/json").content(json.writeValueAsString(new OtpVerify(phone,"000000"))))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("Invalid OTP"));
        mvc.perform(post("/api/auth/otp/verify").contentType("application/json").content(json.writeValueAsString(new OtpVerify(phone,"123456"))))
            .andExpect(status().isOk());
        String email="otp-"+UUID.randomUUID()+"@example.test";
        mvc.perform(post("/api/auth/register").contentType("application/json").content(json.writeValueAsString(new Register("OTP Customer",email,"customer-pass-123",phone))))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.token",not(isEmptyOrNullString())));
        String token=login(email,"customer-pass-123");
        mvc.perform(get("/api/auth/me").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.email").value(email)).andExpect(jsonPath("$.phone").value(phone));
        mvc.perform(post("/api/auth/login").contentType("application/json").content(json.writeValueAsString(new Login(email,"wrong-password"))))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.error").value("Invalid email or password"));
    }

    @Test
    void mixedRestaurantCartAddressesCouponsCheckoutHistoryAndTracking() throws Exception {
        String email="checkout-"+UUID.randomUUID()+"@example.test";
        String token=register(email,"Checkout Customer",null);
        String auth="Bearer "+token;
        MvcResult menuResult=mvc.perform(get("/api/menu")).andExpect(status().isOk()).andReturn();
        JsonNode menu=json.readTree(menuResult.getResponse().getContentAsString());
        long first=menu.get(0).get("id").asLong(); long firstRestaurant=menu.get(0).get("restaurantId").asLong();
        long second=first;
        for(JsonNode item:menu) if(item.get("restaurantId").asLong()!=firstRestaurant){second=item.get("id").asLong();break;}
        mvc.perform(post("/api/cart/items").header("Authorization",auth).contentType("application/json").content(json.writeValueAsString(new CartAdd(first,2))))
            .andExpect(status().isOk());
        mvc.perform(post("/api/cart/items").header("Authorization",auth).contentType("application/json").content(json.writeValueAsString(new CartAdd(second,1))))
            .andExpect(status().isOk());
        mvc.perform(get("/api/cart").header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$.items",hasSize(2))).andExpect(jsonPath("$.itemCount").value(3));
        mvc.perform(put("/api/cart/items/"+first).header("Authorization",auth).contentType("application/json").content("{\"quantity\":1}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.itemCount").value(2));
        mvc.perform(delete("/api/cart/items/"+first).header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$.items",hasSize(1)));
        mvc.perform(post("/api/cart/items").header("Authorization",auth).contentType("application/json").content(json.writeValueAsString(new CartAdd(first,2))))
            .andExpect(status().isOk());

        mvc.perform(post("/api/coupons/validate").header("Authorization",auth).contentType("application/json").content("{\"code\":\"SAVE20\",\"subtotal\":100}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/api/coupons/validate").header("Authorization",auth).contentType("application/json").content("{\"code\":\"FIRST50\",\"subtotal\":700}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.discountAmount").value(350.0));
        MvcResult addressResult=mvc.perform(post("/api/addresses").header("Authorization",auth).contentType("application/json").content("{\"label\":\"Home\",\"street\":\"12 Test Street\",\"city\":\"Test City\",\"state\":\"Test State\",\"pincode\":\"12345\",\"isDefault\":true}"))
            .andExpect(status().isCreated()).andReturn();
        long addressId=json.readTree(addressResult.getResponse().getContentAsString()).get("id").asLong();
        MvcResult orderResult=mvc.perform(post("/api/orders").header("Authorization",auth).contentType("application/json").content(json.writeValueAsString(new Checkout(addressId,"FIRST50","COD"))))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PLACED")).andExpect(jsonPath("$.items",hasSize(2)))
            .andExpect(jsonPath("$.payment.paymentMethod").value("COD")).andExpect(jsonPath("$.payment.paymentStatus").value("PENDING")).andReturn();
        long orderId=json.readTree(orderResult.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(get("/api/cart").header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$.items",hasSize(0)));
        mvc.perform(get("/api/orders/my").header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(orderId));
        mvc.perform(get("/api/orders/"+orderId).header("Authorization",auth)).andExpect(status().isOk()).andExpect(jsonPath("$.tracking.steps",hasSize(5))).andExpect(jsonPath("$.tracking.currentStep").value(1));

        String admin=login("admin@demo.com","admin123");
        mvc.perform(get("/api/admin/analytics").header("Authorization",auth)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/analytics").header("Authorization","Bearer "+admin)).andExpect(status().isOk()).andExpect(jsonPath("$.totalOrders",greaterThanOrEqualTo(1)));
        for(String next:new String[]{"CONFIRMED","PREPARING","OUT_FOR_DELIVERY","DELIVERED"}) {
            mvc.perform(patch("/api/admin/orders/"+orderId+"/status").header("Authorization","Bearer "+admin).contentType("application/json").content("{\"status\":\""+next+"\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value(next));
        }
        mvc.perform(get("/api/orders/"+orderId).header("Authorization",auth)).andExpect(status().isOk())
            .andExpect(jsonPath("$.payment.paymentStatus").value("PAID")).andExpect(jsonPath("$.tracking.currentStep").value(5));
    }

    @Test
    void adminCanManageMenuAndRestaurants() throws Exception {
        String admin="Bearer "+login("admin@demo.com","admin123");
        MvcResult categories=mvc.perform(get("/api/categories")).andReturn();
        long categoryId=json.readTree(categories.getResponse().getContentAsString()).get(0).get("id").asLong();
        MvcResult rests=mvc.perform(get("/api/admin/restaurants").header("Authorization",admin)).andExpect(status().isOk()).andReturn();
        long restaurantId=json.readTree(rests.getResponse().getContentAsString()).get(0).get("id").asLong();
        String body="{\"restaurantId\":"+restaurantId+",\"categoryId\":"+categoryId+",\"name\":\"Integration Dish\",\"description\":\"Test dish\",\"price\":123.45,\"imageUrl\":\"\",\"available\":true}";
        MvcResult created=mvc.perform(post("/api/admin/menu").header("Authorization",admin).contentType("application/json").content(body)).andExpect(status().isCreated()).andReturn();
        long id=json.readTree(created.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(put("/api/admin/menu/"+id).header("Authorization",admin).contentType("application/json").content(body.replace("123.45","139.00"))).andExpect(status().isOk()).andExpect(jsonPath("$.price").value(139.0));
        mvc.perform(patch("/api/admin/menu/"+id+"/availability").header("Authorization",admin).contentType("application/json").content("{\"available\":false}")).andExpect(status().isOk()).andExpect(jsonPath("$.available").value(false));
        mvc.perform(delete("/api/admin/menu/"+id).header("Authorization",admin)).andExpect(status().isNoContent());
    }

    private String register(String email,String name,String phone) throws Exception {
        MvcResult result=mvc.perform(post("/api/auth/register").contentType("application/json").content(json.writeValueAsString(new Register(name,email,"customer-pass-123",phone))))
            .andExpect(status().isCreated()).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
    private String login(String email,String password) throws Exception {
        MvcResult result=mvc.perform(post("/api/auth/login").contentType("application/json").content(json.writeValueAsString(new Login(email,password))))
            .andExpect(status().isOk()).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
    record Register(String name,String email,String password,String phone) { }
    record Login(String email,String password) { }
    record OtpSend(String phone) { }
    record OtpVerify(String phone,String code) { }
    record CartAdd(long menuItemId,int quantity) { }
    record Checkout(long addressId,String couponCode,String paymentMethod) { }
}
