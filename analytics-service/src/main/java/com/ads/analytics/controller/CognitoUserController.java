package com.ads.analytics.controller;

import com.ads.analytics.annotation.AdminOnly;
import com.ads.analytics.dto.CreateUserRequestDto;
import com.ads.analytics.dto.CreateUserResponseDto;
import com.ads.analytics.service.impl.CognitoService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import software.amazon.awssdk.services.cognitoidentityprovider.model.CognitoIdentityProviderException;

/**
 * Controller for managing Cognito users. Provides endpoints for creating and deleting users in AWS
 * Cognito user pool.
 */
@Slf4j
@RequestMapping("/api/cognito/users")
@RestController
public class CognitoUserController {

  private final CognitoService cognitoService;

  public CognitoUserController(CognitoService cognitoService) {
    this.cognitoService = cognitoService;
  }

  /**
   * Creates a new user in Cognito with the provided temporary password.
   *
   * @param request The create user request containing email, temporaryPassword, and sendEmail flag
   * @return ResponseEntity with user creation details including the temporary password
   */
  @AdminOnly
  @PostMapping
  public ResponseEntity<CreateUserResponseDto> createUser(
      @Valid @RequestBody CreateUserRequestDto request) {
    try {
      log.info("Received request to create user={}", request.getEmail());
      // Create user with provided password
      String username;
      if (request.isSendEmail()) {
        username = cognitoService.createUserWithEmail(request.getEmail(),
            request.getTemporaryPassword());
      } else {
        username = cognitoService.createUser(request.getEmail(), request.getTemporaryPassword());
      }
      CreateUserResponseDto response = CreateUserResponseDto.builder()
          .username(username)
          .email(request.getEmail())
          .temporaryPassword(request.getTemporaryPassword())
          .message("User created successfully")
          .success(true)
          .build();
      return new ResponseEntity<>(response, HttpStatus.CREATED);
    } catch (CognitoIdentityProviderException e) {
      log.error("Failed to create user={}", e.awsErrorDetails().errorMessage());
      CreateUserResponseDto response = CreateUserResponseDto.builder()
          .email(request.getEmail())
          .message("Failed to create user=" + e.awsErrorDetails().errorMessage())
          .success(false)
          .build();
      return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    } catch (Exception e) {
      log.error("Unexpected error creating user={}", ExceptionUtils.getStackTrace(e));
      CreateUserResponseDto response = CreateUserResponseDto.builder()
          .email(request.getEmail())
          .message("Unexpected error=" + e.getMessage())
          .success(false)
          .build();
      return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  /**
   * Deletes a user from the Cognito user pool.
   *
   * @param username The username (email) of the user to delete
   * @return ResponseEntity with 204 No Content status on success
   */
  @AdminOnly
  @DeleteMapping("/{username}")
  public ResponseEntity<Void> deleteUser(@PathVariable String username) {
    try {
      log.info("Received request to delete user={}", username);
      cognitoService.deleteUser(username);
      return ResponseEntity.noContent().build();
    } catch (CognitoIdentityProviderException e) {
      log.error("Failed to delete user={}", e.awsErrorDetails().errorMessage());
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    } catch (Exception e) {
      log.error("Unexpected error deleting user={}", ExceptionUtils.getStackTrace(e));
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }
}