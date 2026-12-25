package com.ads.analytics.controller;

import com.ads.analytics.service.ManagedAdsTxtService;
import jakarta.validation.constraints.NotBlank;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
public class PublicAdsTxtController {

  private final ManagedAdsTxtService managedAdsTxtService;

  public PublicAdsTxtController(ManagedAdsTxtService managedAdsTxtService) {
    this.managedAdsTxtService = managedAdsTxtService;
  }

  @GetMapping(value = "/{displayDomainName}/ads.txt", produces = MediaType.TEXT_PLAIN_VALUE)
  public ResponseEntity<String> getAdsTxt(@PathVariable @NotBlank String displayDomainName) {
    Optional<String> content = managedAdsTxtService.readFile(displayDomainName);
    return content.map(body -> ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).cacheControl(
            CacheControl.maxAge(1, TimeUnit.HOURS).cachePublic().sMaxAge(1, TimeUnit.DAYS)).body(body))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }
}