package com.ads.analytics.exception;

import com.ads.analytics.dto.ApiErrorResponse;
import java.util.concurrent.CompletionException;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiErrorResponse> handleValidationException(
      MethodArgumentNotValidException ex) {
    String message = ex.getBindingResult().getFieldErrors().stream()
        .map(DefaultMessageSourceResolvable::getDefaultMessage)
        .collect(Collectors.joining(", "));
    return buildResponse(HttpStatus.BAD_REQUEST, message);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiErrorResponse> handleHttpMessageNotReadable(
      HttpMessageNotReadableException ex) {
    log.warn("Malformed request body: {}", ExceptionUtils.getStackTrace(ex));
    return buildResponse(HttpStatus.BAD_REQUEST, "Malformed JSON request body");
  }

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ApiErrorResponse> handleResponseStatusException(
      ResponseStatusException ex) {
    HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
    return buildResponse(status, ex.getReason());
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiErrorResponse> handleIllegalArgumentException(
      IllegalArgumentException ex) {
    log.warn("IllegalArgumentException: {}", ExceptionUtils.getStackTrace(ex));
    return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
  }

  @ExceptionHandler(TooManyRowsException.class)
  public ResponseEntity<ApiErrorResponse> handleTooManyRows(TooManyRowsException ex) {
    log.warn("TooManyRowsException: {}", ex.getMessage());
    return buildResponse(HttpStatus.PAYLOAD_TOO_LARGE, ex.getMessage());
  }

  @ExceptionHandler(CompletionException.class)
  public ResponseEntity<ApiErrorResponse> handleCompletionException(CompletionException ex) {
    // Reports are fetched on an async executor, so a TooManyRowsException raised
    // inside a report surfaces here wrapped in a CompletionException; unwrap it
    // so the client still gets the 413 instead of a generic 500.
    if (ex.getCause() instanceof TooManyRowsException tooManyRows) {
      return handleTooManyRows(tooManyRows);
    }
    log.error("Unhandled CompletionException: {}", ExceptionUtils.getStackTrace(ex));
    return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
  }

  @ExceptionHandler(RuntimeException.class)
  public ResponseEntity<ApiErrorResponse> handleRuntimeException(RuntimeException ex) {
    log.error("Unhandled RuntimeException: {}", ExceptionUtils.getStackTrace(ex));
    return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiErrorResponse> handleException(Exception ex) {
    log.error("Unhandled Exception: {}", ExceptionUtils.getStackTrace(ex));
    return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
  }

  private ResponseEntity<ApiErrorResponse> buildResponse(HttpStatus status, String message) {
    ApiErrorResponse body = ApiErrorResponse.builder()
        .message(message)
        .build();
    return new ResponseEntity<>(body, status);
  }
}