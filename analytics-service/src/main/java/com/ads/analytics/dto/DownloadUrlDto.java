package com.ads.analytics.dto;

/**
 * CSV download response for the serverless path: the presigned S3 {@code url} and the ISO-8601
 * {@code expiryDate} after which the client must request a fresh one.
 */
public record DownloadUrlDto(String url, String expiryDate) {

}
