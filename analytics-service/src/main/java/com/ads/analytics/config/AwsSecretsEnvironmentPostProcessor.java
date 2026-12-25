package com.ads.analytics.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

@Slf4j
public class AwsSecretsEnvironmentPostProcessor implements EnvironmentPostProcessor {

  @Override
  public void postProcessEnvironment(ConfigurableEnvironment environment,
      SpringApplication application) {
    String secretName = environment.getProperty("aws.secret.name");
    String region = environment.getProperty("spring.cloud.aws.secretsmanager.region", "us-east-1");

    if (secretName == null) {
      log.warn("AWS secret name not provided, skipping secrets fetch.");
      return;
    }

    try (SecretsManagerClient secretsManagerClient = SecretsManagerClient.builder()
        .region(Region.of(region))
        .build()) {

      GetSecretValueRequest request = GetSecretValueRequest.builder()
          .secretId(secretName)
          .build();

      GetSecretValueResponse response = secretsManagerClient.getSecretValue(request);

      ObjectMapper objectMapper = new ObjectMapper();
      Map<String, Object> secrets = objectMapper.readValue(response.secretString(),
          new TypeReference<>() {
          });

      environment.getPropertySources().addFirst(new MapPropertySource("aws-secrets", secrets));
      log.info("AWS secrets loaded successfully before bean creation.");

    } catch (Exception e) {
      log.error("Failed to load AWS secrets={}", ExceptionUtils.getStackTrace(e));
    }
  }
}