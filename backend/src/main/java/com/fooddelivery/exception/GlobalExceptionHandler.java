package com.fooddelivery.exception;
import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*; import org.springframework.http.converter.HttpMessageNotReadableException; import java.util.*; import org.slf4j.Logger; import org.slf4j.LoggerFactory; import org.springframework.security.core.AuthenticationException;
@RestControllerAdvice
public class GlobalExceptionHandler {
 private static final Logger log=LoggerFactory.getLogger(GlobalExceptionHandler.class);
 public record ErrorResponse(String error,Map<String,String> details){}
 @ExceptionHandler(AuthenticationException.class) public ResponseEntity<ErrorResponse> authentication(AuthenticationException ex){return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("Invalid email or password",Map.of()));}
 @ExceptionHandler(ApiException.class) public ResponseEntity<ErrorResponse> api(ApiException ex){return ResponseEntity.status(ex.getStatus()).body(new ErrorResponse(ex.getMessage(),Map.of()));}
 @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex){Map<String,String> errors=new LinkedHashMap<>();ex.getBindingResult().getFieldErrors().forEach(e->errors.put(e.getField(),e.getDefaultMessage()));return ResponseEntity.badRequest().body(new ErrorResponse("Validation failed",errors));}
 @ExceptionHandler(HttpMessageNotReadableException.class) public ResponseEntity<ErrorResponse> unreadable(HttpMessageNotReadableException ex){return ResponseEntity.badRequest().body(new ErrorResponse("Invalid request body or enum value",Map.of()));}
 @ExceptionHandler(Exception.class) public ResponseEntity<ErrorResponse> other(Exception ex){log.error("Unhandled API exception",ex);return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse("An unexpected error occurred",Map.of()));}
}
