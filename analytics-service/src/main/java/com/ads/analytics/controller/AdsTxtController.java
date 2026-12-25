package com.ads.analytics.controller;

import com.ads.analytics.annotation.Authenticate;
import com.ads.analytics.dto.AdsTxtUpdateRequest;
import com.ads.analytics.service.AdsTxtCrawlerService;
import com.ads.analytics.service.AdsTxtS3Service;
import com.ads.analytics.service.ManagedAdsTxtService;
import com.ads.analytics.service.util.CloudFrontCacheInvalidationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Optional;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/ads-txt")
public class AdsTxtController {

  private final AdsTxtCrawlerService crawlerService;
  private final AdsTxtS3Service storageService;
  private final ManagedAdsTxtService managedAdsTxtService;
  private final CloudFrontCacheInvalidationService cacheInvalidationService;

  public AdsTxtController(AdsTxtCrawlerService crawlerService, AdsTxtS3Service storageService,
      ManagedAdsTxtService managedAdsTxtService,
      CloudFrontCacheInvalidationService cacheInvalidationService) {
    this.crawlerService = crawlerService;
    this.storageService = storageService;
    this.managedAdsTxtService = managedAdsTxtService;
    this.cacheInvalidationService = cacheInvalidationService;
  }

  @Authenticate
  @GetMapping
  public ResponseEntity<List<String>> fetchAdsTxt(@RequestParam("url") @NotBlank String siteUrl) {
    List<String> lines = crawlerService.fetchAdsTxtLines(siteUrl);
    return ResponseEntity.ok(lines);
  }

  @Authenticate
  @GetMapping(value = "/storage", produces = MediaType.TEXT_PLAIN_VALUE)
  public ResponseEntity<String> getStoredAdsTxt() {
    Optional<String> content = storageService.readFile();
    return content
        .map(body -> ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body(body))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @Authenticate
  @PutMapping(value = "/storage", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Void> updateAdsTxt(@Valid @RequestBody AdsTxtUpdateRequest request) {
    storageService.writeFile(request.getContent());
    return ResponseEntity.noContent().build();
  }

  @Authenticate
  @GetMapping(value = "/managed/{domainDisplayName}", produces = MediaType.TEXT_PLAIN_VALUE)
  public ResponseEntity<String> getManagedAdsTxt(@PathVariable @NotBlank String domainDisplayName) {
    Optional<String> content = managedAdsTxtService.readFile(domainDisplayName);
    return content
        .map(body -> ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body(body))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @Authenticate
  @PutMapping(value = "/managed/{domainDisplayName}", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Void> updateManagedAdsTxt(@PathVariable @NotBlank String domainDisplayName,
      @Valid @RequestBody AdsTxtUpdateRequest request) {
    managedAdsTxtService.writeFile(domainDisplayName, request.getContent());
    String url = String.format("https://ads-txt.example.com/%s/ads.txt", domainDisplayName);
    cacheInvalidationService.invalidate(List.of(url));
    return ResponseEntity.noContent().build();
  }
}