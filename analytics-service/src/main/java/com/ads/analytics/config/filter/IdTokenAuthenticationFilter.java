package com.ads.analytics.config.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;
import java.util.List;


@Slf4j
public class IdTokenAuthenticationFilter extends OncePerRequestFilter {

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {
    String idToken = request.getHeader("X-ID-Token");

    if (idToken != null && !idToken.isEmpty()) {
      try {
        String[] parts = idToken.split("\\.");
        if (parts.length == 3) {
          String payload = new String(Base64.getUrlDecoder().decode(parts[1]));
          Map<String, Object> claims = objectMapper.readValue(payload, Map.class);
          String email = (String) claims.get("email");
          List<String> groups = (List<String>) claims.get("cognito:groups");


          if (email != null) {
            request.setAttribute("user_email", email);
          }
          boolean isAdmin = groups != null && groups.contains("admin");
          request.setAttribute("is_admin", isAdmin);
        }
      } catch (Exception e) {
        log.error("Error decoding ID token", e);
      }
    }

    filterChain.doFilter(request, response);
  }
}
