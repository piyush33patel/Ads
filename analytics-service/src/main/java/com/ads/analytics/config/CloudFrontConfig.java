package com.ads.analytics.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cloudfront.CloudFrontClient;

@Configuration
public class CloudFrontConfig {

  @Value("${aws.cloudfront.region:us-east-1}")
  private String region;

  @Bean
  public CloudFrontClient cloudFrontClient() {
    return CloudFrontClient.builder()
        .region(Region.of(region))
        .build();
  }
}