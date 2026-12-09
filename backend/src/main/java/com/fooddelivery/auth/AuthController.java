package com.fooddelivery.auth;

import com.fooddelivery.entity.*;
import com.fooddelivery.repository.UserRepository;
import com.fooddelivery.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import com.fooddelivery.exception.ApiException;
import java.util.Map;
import java.util.UUID;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final Set<String> verifiedPhones=ConcurrentHashMap.newKeySet();
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt; private final String googleClientId; private final boolean otpDemoMode;
 public AuthController(UserRepository users,PasswordEncoder encoder,JwtService jwt,@Value("${app.google.client-id:}") String googleClientId,@Value("${app.otp.demo-mode:false}") boolean otpDemoMode){this.users=users;this.encoder=encoder;this.jwt=jwt;this.googleClientId=googleClientId;this.otpDemoMode=otpDemoMode;}
 public record RegisterRequest(@NotBlank String name,@Email @NotBlank String email,@NotBlank @Size(min=8) String password,String phone){}
 public record LoginRequest(@Email @NotBlank String email,@NotBlank String password){}
 public record GoogleRequest(@NotBlank String credential){}
 public record OtpSendRequest(@NotBlank String phone){}
 public record OtpVerifyRequest(@NotBlank String phone,@NotBlank String code){}
 public record OtpResponse(String message,String demoCode){}
 public record UserResponse(Long id,String name,String email,String phone,Role role){}
 public record AuthResponse(String token,UserResponse user){}
 @PostMapping("/otp/send") public ResponseEntity<OtpResponse> sendOtp(@Valid @RequestBody OtpSendRequest req){
  if(!otpDemoMode) return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new OtpResponse("Phone OTP delivery is not configured",null));
  verifiedPhones.remove(req.phone());
  return ResponseEntity.ok(new OtpResponse("Demo OTP sent", "123456"));
 }
 @PostMapping("/otp/verify") public ResponseEntity<OtpResponse> verifyOtp(@Valid @RequestBody OtpVerifyRequest req){
  if(!otpDemoMode) return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new OtpResponse("Phone OTP verification is not configured",null));
  if(!"123456".equals(req.code())) throw ApiException.badRequest("Invalid OTP");
  verifiedPhones.add(req.phone());
  return ResponseEntity.ok(new OtpResponse("Phone verified",null));
 }
 @PostMapping("/register") public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req){
  if(req.phone()!=null&&!req.phone().isBlank()&&otpDemoMode&&!verifiedPhones.remove(req.phone())) throw ApiException.badRequest("Verify your phone number before registering");
  if(users.existsByEmail(req.email().toLowerCase())) return ResponseEntity.status(HttpStatus.CONFLICT).build();
  User u=new User();u.setName(req.name());u.setEmail(req.email().toLowerCase());u.setPasswordHash(encoder.encode(req.password()));u.setPhone(req.phone());u.setRole(Role.CUSTOMER);u=users.save(u);
  return ResponseEntity.status(HttpStatus.CREATED).body(response(u));
 }
 @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest req){
  User user=users.findByEmail(req.email().trim().toLowerCase()).orElse(null);
  if(user==null || user.getPasswordHash()==null || !encoder.matches(req.password(),user.getPasswordHash())) {
   throw new ApiException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
  }
  return response(user);
 }
 @PostMapping("/google") public AuthResponse google(@Valid @RequestBody GoogleRequest request){
  if(googleClientId.isBlank()) throw ApiException.badRequest("Google sign-in is not configured on the server");
  Map<?,?> claims;
  try { claims=RestClient.create().get().uri("https://oauth2.googleapis.com/tokeninfo?id_token={token}",request.credential()).retrieve().body(Map.class); }
  catch(Exception ex){ throw ApiException.badRequest("Google credential is invalid or expired"); }
  if(claims==null) throw ApiException.badRequest("Google returned an empty credential response");
  String audience=String.valueOf(claims.get("aud"));
  if(!googleClientId.trim().equals(audience)) throw ApiException.badRequest("Google Client ID mismatch. Set the same Client ID in frontend VITE_GOOGLE_CLIENT_ID and backend GOOGLE_CLIENT_ID.");
  Object verified=claims.get("email_verified");
  if(!(Boolean.TRUE.equals(verified) || "true".equalsIgnoreCase(String.valueOf(verified)))) throw ApiException.badRequest("Google requires a verified email address for sign-in");
  Object emailClaim=claims.get("email");
  if(emailClaim==null || String.valueOf(emailClaim).isBlank()) throw ApiException.badRequest("Google did not provide an email address");
  String email=String.valueOf(emailClaim).trim().toLowerCase();
  User u=users.findByEmail(email).orElseGet(()->{User created=new User();created.setName(String.valueOf(claims.containsKey("name")?claims.get("name"):email));created.setEmail(email);created.setPasswordHash(encoder.encode(UUID.randomUUID().toString()));created.setRole(Role.CUSTOMER);return users.save(created);});
  if(u.getRole()!=Role.CUSTOMER) throw new ApiException(HttpStatus.FORBIDDEN,"Google sign-in is unavailable for administrator accounts");
  return response(u);
 }
 @GetMapping("/me") public UserResponse me(Authentication authentication){return userResponse(users.findByEmail(authentication.getName()).orElseThrow());}
 private AuthResponse response(User user){return new AuthResponse(jwt.generateToken(user.getEmail()),userResponse(user));}
 private UserResponse userResponse(User u){return new UserResponse(u.getId(),u.getName(),u.getEmail(),u.getPhone(),u.getRole());}
}
