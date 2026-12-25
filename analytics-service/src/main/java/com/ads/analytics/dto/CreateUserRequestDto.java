package com.ads.analytics.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateUserRequestDto {

  @NotBlank(message = "Email is required")
  @Email(message = "Email must be valid")
  private String email;

  @NotBlank(message = "Temporary password is required")
  private String temporaryPassword;

  // Whether to send welcome email with password
  private boolean sendEmail = false;
}