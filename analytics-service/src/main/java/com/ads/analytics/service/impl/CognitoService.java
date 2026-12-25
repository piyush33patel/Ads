package com.ads.analytics.service.impl;

import com.ads.analytics.dto.AuthResponseDto;
import com.ads.analytics.service.miscellaneous.ProjectSecretService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminCreateUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminCreateUserResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminDeleteUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminInitiateAuthRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminInitiateAuthResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthFlowType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.CognitoIdentityProviderException;
import software.amazon.awssdk.services.cognitoidentityprovider.model.DeliveryMediumType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.GroupType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListGroupsRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListGroupsResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersInGroupRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersInGroupResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.MessageActionType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserType;

@Slf4j
@Service
public class CognitoService {

  @Value("${aws.cognito.user.pool.id}")
  private String userPoolId;

  private final String ADMIN_GROUP_NAME = "admin";
  private final String EMAIL_KEY = "email";

  private final CognitoIdentityProviderClient cognitoClient;
  private final ProjectSecretService secretService;

  public CognitoService(CognitoIdentityProviderClient cognitoClient, ProjectSecretService secretService) {
    this.cognitoClient = cognitoClient;
    this.secretService = secretService;
  }

  public List<String> listUsers() {
    ListUsersRequest request = ListUsersRequest.builder()
        .userPoolId(userPoolId)
        .build();
    ListUsersResponse response = cognitoClient.listUsers(request);
    List<String> emails = new ArrayList<>();

    for (UserType user : response.users()) {
      for (AttributeType attr : user.attributes()) {
        if (EMAIL_KEY.equals(attr.name())) {
          emails.add(attr.value());
          break;
        }
      }
    }
    return emails;
  }

  public List<String> listGroups() {
    ListGroupsRequest request = ListGroupsRequest.builder()
        .userPoolId(userPoolId)
        .build();
    ListGroupsResponse response = cognitoClient.listGroups(request);
    return response.groups().stream().map(GroupType::groupName).collect(Collectors.toList());
  }

  public List<String> getAdminUsers() {
    ListUsersInGroupRequest usersRequest = ListUsersInGroupRequest.builder()
        .userPoolId(userPoolId)
        .groupName(ADMIN_GROUP_NAME)
        .build();

    ListUsersInGroupResponse usersResponse = cognitoClient.listUsersInGroup(usersRequest);
    List<UserType> users = usersResponse.users();

    List<String> adminUsers = new ArrayList<>();
    for (UserType user : users) {
      String email = null;
      for (AttributeType attr : user.attributes()) {
        if (EMAIL_KEY.equals(attr.name())) {
          email = attr.value();
          break;
        }
      }
      adminUsers.add(email);
    }
    return adminUsers;
  }

  /**
   * Creates a new user in Cognito with email and a temporary password.
   * The user will be required to change their password on first login.
   *
   * @param email The email address of the user to create
   * @param temporaryPassword The temporary password for the user
   * @return The username of the created user
   * @throws CognitoIdentityProviderException if user creation fails
   */
  public String createUser(String email, String temporaryPassword) {
    try {
      log.info("Creating user with email: {}", email);

      AttributeType emailAttribute = AttributeType.builder()
          .name(EMAIL_KEY)
          .value(email)
          .build();

      AttributeType emailVerifiedAttribute = AttributeType.builder()
          .name("email_verified")
          .value("true")
          .build();

      AdminCreateUserRequest createUserRequest = AdminCreateUserRequest.builder()
          .userPoolId(userPoolId)
          .username(email)
          .temporaryPassword(temporaryPassword)
          .userAttributes(emailAttribute, emailVerifiedAttribute)
          .messageAction(MessageActionType.SUPPRESS) // Suppress sending welcome email
          .desiredDeliveryMediums(DeliveryMediumType.EMAIL)
          .build();

      AdminCreateUserResponse response = cognitoClient.adminCreateUser(createUserRequest);

      log.info("User created successfully: {}", response.user().username());
      return response.user().username();

    } catch (CognitoIdentityProviderException e) {
      log.error("Error creating user with email: {}. Error: {}", email, e.awsErrorDetails().errorMessage());
      throw e;
    }
  }

  /**
   * Creates a new user in Cognito with email and sends a temporary password via email.
   * This method sends the welcome email with the temporary password.
   *
   * @param email The email address of the user to create
   * @param temporaryPassword The temporary password for the user
   * @return The username of the created user
   * @throws CognitoIdentityProviderException if user creation fails
   */
  public String createUserWithEmail(String email, String temporaryPassword) {
    try {
      log.info("Creating user with email and sending welcome email: {}", email);

      AttributeType emailAttribute = AttributeType.builder()
          .name(EMAIL_KEY)
          .value(email)
          .build();

      AttributeType emailVerifiedAttribute = AttributeType.builder()
          .name("email_verified")
          .value("true")
          .build();

      AdminCreateUserRequest createUserRequest = AdminCreateUserRequest.builder()
          .userPoolId(userPoolId)
          .username(email)
          .temporaryPassword(temporaryPassword)
          .userAttributes(emailAttribute, emailVerifiedAttribute)
          .desiredDeliveryMediums(DeliveryMediumType.EMAIL)
          .build();

      AdminCreateUserResponse response = cognitoClient.adminCreateUser(createUserRequest);

      log.info("User created successfully with welcome email sent: {}", response.user().username());
      return response.user().username();

    } catch (CognitoIdentityProviderException e) {
      log.error("Error creating user with email: {}. Error: {}", email, e.awsErrorDetails().errorMessage());
      throw e;
    }
  }

  /**
   * Deletes a user from the Cognito user pool.
   *
   * @param username The username (typically email) of the user to delete
   * @throws CognitoIdentityProviderException if user deletion fails
   */
  public void deleteUser(String username) {
    try {
      log.info("Deleting user: {}", username);

      AdminDeleteUserRequest deleteUserRequest = AdminDeleteUserRequest.builder()
          .userPoolId(userPoolId)
          .username(username)
          .build();

      cognitoClient.adminDeleteUser(deleteUserRequest);

      log.info("User deleted successfully: {}", username);

    } catch (CognitoIdentityProviderException e) {
      log.error("Error deleting user: {}. Error: {}", username, e.awsErrorDetails().errorMessage());
      throw e;
    }
  }

  public AuthResponseDto authenticate(String email, String password) {
    try {
      log.info("Initiating authentication for user: {}", email);

      AdminInitiateAuthRequest authRequest = AdminInitiateAuthRequest.builder()
          .authFlow(AuthFlowType.ADMIN_USER_PASSWORD_AUTH)
          .userPoolId(userPoolId)
          .clientId(secretService.getCognitoClientId())
          .authParameters(Map.of(
              "USERNAME", email,
              "PASSWORD", password
          ))
          .build();

      AdminInitiateAuthResponse authResponse = cognitoClient.adminInitiateAuth(authRequest);

      if (authResponse.challengeName() != null) {
        log.info("Auth challenge received for user: {}, challenge: {}", email, authResponse.challengeNameAsString());
        return AuthResponseDto.builder()
            .success(false)
            .message("Authentication challenge required: " + authResponse.challengeNameAsString())
            .build();
      }

      AuthenticationResultType result = authResponse.authenticationResult();
      log.info("User authenticated successfully: {}", email);

      return AuthResponseDto.builder()
          .accessToken(result.accessToken())
          .idToken(result.idToken())
          .refreshToken(result.refreshToken())
          .tokenType(result.tokenType())
          .expiresIn(result.expiresIn())
          .success(true)
          .message("Authentication successful")
          .build();

    } catch (CognitoIdentityProviderException e) {
      log.error("Cognito authentication failed for user: {}. Error: {}", email, e.awsErrorDetails().errorMessage());
      throw e;
    }
  }

}