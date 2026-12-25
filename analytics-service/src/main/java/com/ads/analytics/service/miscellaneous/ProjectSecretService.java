package com.ads.analytics.service.miscellaneous;

import java.util.Objects;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Getter
public class ProjectSecretService {

  private final String databaseHost;
  private final String databaseUsername;
  private final String databasePassword;
  private final Integer databasePort;
  private final String databaseName;
  private final String gamKeyJson;
  private final String gamAppName;
  private final String gamNetworkCode;
  private final String senderEmail;
  private final String gamClientId;
  private final String gamClientSecret;
  private final String gamRedirectUri;
  private final String sheetsRedirectUri;
  private final String distributionId;
  private final String redisHost;
  private final Integer redisPort;
  private final String redisPassword;
  private final String cognitoClientId;

  public ProjectSecretService(Environment environment) {
    this.databaseHost = environment.getProperty("db_host");
    this.databaseUsername = environment.getProperty("db_username");
    this.databasePassword = environment.getProperty("db_password");
    this.databasePort = Integer.valueOf(Objects.requireNonNull(environment.getProperty("db_port")));
    this.databaseName = environment.getProperty("db_name");
    this.gamKeyJson = environment.getProperty("gam_key_json");
    this.gamAppName = environment.getProperty("gam_app_name");
    this.gamNetworkCode = environment.getProperty("gam_network_code");
    this.senderEmail = environment.getProperty("sender_email");
    this.gamClientId = environment.getProperty("gam_client_id");
    this.gamClientSecret = environment.getProperty("gam_client_secret");
    this.gamRedirectUri = environment.getProperty("gam_redirect_uri");
    this.sheetsRedirectUri = environment.getProperty("sheets_redirect_uri");
    this.distributionId = environment.getProperty("ads_txt_distribution_id");
    this.redisHost = environment.getProperty("redis_host");
    this.redisPort = Integer.valueOf(Objects.requireNonNull(environment.getProperty("redis_port")));
    this.redisPassword = environment.getProperty("redis_password");
    this.cognitoClientId = environment.getProperty("cognito_client_id");
    log.info("AWS secrets have been loaded");
  }
}
