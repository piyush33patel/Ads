package com.ads.analytics.service;

import com.ads.analytics.exception.AdsTxtCrawlException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Fetches and parses ads.txt files for a given site.
 */
@Service
public class AdsTxtCrawlerService {

  private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);
  private static final String USER_AGENT = "AdsTxtCrawler/1.0";

  private final HttpClient httpClient;

  public AdsTxtCrawlerService() {
    this.httpClient = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS)
        .connectTimeout(REQUEST_TIMEOUT).version(HttpClient.Version.HTTP_2).build();
  }

  /**
   * Fetches the ads.txt file for the provided site and returns the meaningful lines.
   *
   * @param siteUrl Domain or URL pointing to a site (with or without protocol).
   * @return Non-empty ads.txt lines with comments removed.
   */
  public List<String> fetchAdsTxtLines(String siteUrl) {
    if (siteUrl == null || siteUrl.isBlank()) {
      throw new IllegalArgumentException("siteUrl must not be blank.");
    }

    URI adsTxtUri = buildAdsTxtUri(siteUrl);
    HttpRequest request =
        HttpRequest.newBuilder(adsTxtUri).GET().timeout(REQUEST_TIMEOUT)
            .header("User-Agent", USER_AGENT).header("Accept", "text/plain, */*").build();

    try {
      HttpResponse<String> response = httpClient.send(request,
          HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (response.statusCode() >= 200 && response.statusCode() < 300) {
        return extractLines(response.body());
      }

      throw new AdsTxtCrawlException(
          "Unexpected HTTP status %d while fetching %s".formatted(response.statusCode(),
              adsTxtUri));
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new AdsTxtCrawlException("Request interrupted while calling " + adsTxtUri, e);
    } catch (IOException e) {
      throw new AdsTxtCrawlException("Failed to fetch ads.txt from " + adsTxtUri, e);
    }
  }

  private List<String> extractLines(String rawBody) {
    return Arrays.stream(rawBody.split("\\R")).map(this::stripComments).map(String::trim)
        .filter(line -> !line.isEmpty()).collect(Collectors.toList());
  }

  private String stripComments(String line) {
    if (line == null) {
      return "";
    }
    int commentIndex = line.indexOf('#');
    String withoutComments = commentIndex >= 0 ? line.substring(0, commentIndex) : line;
    return withoutComments.trim();
  }

  private URI buildAdsTxtUri(String siteUrl) {
    String sanitized = siteUrl.trim();
    if (!sanitized.startsWith("http://") && !sanitized.startsWith("https://")) {
      sanitized = "https://" + sanitized;
    }

    URI uri = URI.create(sanitized);
    if (hasAdsTxtSuffix(uri.getPath())) {
      return uri;
    }

    StringBuilder builder = new StringBuilder();
    builder.append(uri.getScheme()).append("://").append(uri.getAuthority());
    String path = uri.getPath();
    if (path == null || path.isBlank() || "/".equals(path)) {
      builder.append("/ads.txt");
    } else {
      String normalizedPath = path.endsWith("/") ? path : path + "/";
      builder.append(normalizedPath).append("ads.txt");
    }
    return URI.create(builder.toString());
  }

  private boolean hasAdsTxtSuffix(String path) {
    if (path == null) {
      return false;
    }
    String normalized = path.toLowerCase(Locale.ROOT);
    return normalized.endsWith("ads.txt");
  }
}