package com.ads.analytics.controller;

import com.ads.analytics.dto.AuthRequestDto;
import com.ads.analytics.dto.AuthResponseDto;
import com.ads.analytics.service.impl.CognitoService;
import jakarta.validation.Valid;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import software.amazon.awssdk.services.cognitoidentityprovider.model.CognitoIdentityProviderException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.TooManyRequestsException;

@Slf4j
@RequestMapping("/api/v1/auth")
@RestController
public class AuthController {

  private final CognitoService cognitoService;

  public AuthController(CognitoService cognitoService) {
    this.cognitoService = cognitoService;
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<AuthResponseDto> handleValidationException(
      MethodArgumentNotValidException ex) {
    String message = ex.getBindingResult().getFieldErrors().stream()
        .map(DefaultMessageSourceResolvable::getDefaultMessage)
        .collect(Collectors.joining(", "));
    AuthResponseDto errorResponse = AuthResponseDto.builder()
        .success(false)
        .message(message)
        .build();
    return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
  }

  @PostMapping("/token")
  public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody AuthRequestDto request) {
    try {
      log.info("Access token request made by requestEmail={}", request.getEmail());
      AuthResponseDto response = cognitoService.authenticate(request.getEmail(),
          request.getPassword());
      return new ResponseEntity<>(response, HttpStatus.OK);
    } catch (TooManyRequestsException e) {
      log.warn("Rate limited by Cognito for user={}: {}", request.getEmail(),
          e.awsErrorDetails().errorMessage());
      AuthResponseDto errorResponse = AuthResponseDto.builder()
          .success(false)
          .message("Too many requests. Please try again later.")
          .build();
      return new ResponseEntity<>(errorResponse, HttpStatus.TOO_MANY_REQUESTS);
    } catch (CognitoIdentityProviderException e) {
      log.error("Authentication failed for user={}: {}", request.getEmail(),
          e.awsErrorDetails().errorMessage());
      AuthResponseDto errorResponse = AuthResponseDto.builder()
          .success(false)
          .message(e.awsErrorDetails().errorMessage())
          .build();
      return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    } catch (Exception e) {
      log.error("Unexpected error during authentication for user={}", request.getEmail(), e);
      AuthResponseDto errorResponse = AuthResponseDto.builder()
          .success(false)
          .message("An unexpected error occurred")
          .build();
      return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }
}