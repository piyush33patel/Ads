package com.ads.analytics.service.util;

import com.ads.analytics.service.miscellaneous.ProjectSecretService;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cloudfront.CloudFrontClient;
import software.amazon.awssdk.services.cloudfront.model.CreateInvalidationRequest;
import software.amazon.awssdk.services.cloudfront.model.CreateInvalidationResponse;
import software.amazon.awssdk.services.cloudfront.model.InvalidationBatch;
import software.amazon.awssdk.services.cloudfront.model.Paths;

/**
 * Service for invalidating CloudFront cache for given URLs. Accepts a list of URLs and creates a
 * single path invalidation for the corresponding CloudFront distribution.
 */
@Service
@Slf4j
public class CloudFrontCacheInvalidationService {

  private final CloudFrontClient cloudFrontClient;
  private final ProjectSecretService secretService;

  public CloudFrontCacheInvalidationService(CloudFrontClient cloudFrontClient,
      ProjectSecretService secretService) {
    this.cloudFrontClient = cloudFrontClient;
    this.secretService = secretService;
  }

  /**
   * Invalidates the CloudFront cache for the given URLs. Extracts the path from each URL (e.g.
   * https://example.com/ads.txt → /ads.txt) and creates one invalidation for all paths.
   *
   * @param urls Full URLs to invalidate (e.g. https://cdn.example.com/path/to/resource). Invalid or
   *             blank URLs are skipped.
   * @return The invalidation ID if successful, or null if distribution ID is not configured, no
   * valid paths, or invalidation fails
   */
  public String invalidate(List<String> urls) {
    if (secretService.getDistributionId() == null || secretService.getDistributionId().isBlank()) {
      log.warn("CloudFront distribution ID not configured. Skipping invalidation for {} urls",
          urls != null ? urls.size() : 0);
      return null;
    }

    if (urls == null || urls.isEmpty()) {
      log.warn("No URLs provided for CloudFront invalidation");
      return null;
    }

    List<String> paths = urls.stream()
        .map(this::extractPathFromUrl)
        .filter(Objects::nonNull)
        .map(path -> path.startsWith("/") ? path : "/" + path)
        .distinct()
        .toList();

    if (paths.isEmpty()) {
      log.warn("No valid paths extracted from urls={}", urls);
      return null;
    }

    try {
      CreateInvalidationResponse response = cloudFrontClient.createInvalidation(
          CreateInvalidationRequest.builder()
              .distributionId(secretService.getDistributionId())
              .invalidationBatch(
                  InvalidationBatch.builder()
                      .callerReference(String.valueOf(System.currentTimeMillis()))
                      .paths(Paths.builder().items(paths).quantity(paths.size()).build())
                      .build())
              .build());

      String invalidationId = response.invalidation().id();
      log.info("CloudFront invalidation created for {} paths, invalidationId={}", paths.size(),
          invalidationId);
      return invalidationId;
    } catch (Exception e) {
      log.error("Failed to create CloudFront invalidation for paths={} exception={}", paths,
          ExceptionUtils.getStackTrace(e));
      return null;
    }
  }

  /**
   * Extracts the path component from a URL (path + query if any). For invalidation we use only the
   * path; query strings are typically not part of CloudFront cache keys for path-based caching.
   */
  private String extractPathFromUrl(String url) {
    if (Objects.isNull(url) || url.isBlank()) {
      return null;
    }
    try {
      URI uri = new URI(url.trim());
      String path = uri.getPath();
      if (Objects.isNull(path) || path.isBlank()) {
        path = "/";
      }
      return path;
    } catch (URISyntaxException e) {
      log.debug("Invalid URL for path extraction={} and exception={}", url,
          ExceptionUtils.getStackTrace(e));
      return null;
    }
  }
}