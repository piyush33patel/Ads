package com.ads.analytics.service.revenueshare;

import com.ads.analytics.dto.PrebidRevenueShareDto;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import com.opencsv.exceptions.CsvDataTypeMismatchException;
import com.opencsv.exceptions.CsvRequiredFieldEmptyException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

/**
 * Reads, parses, updates and writes the Prebid bidder revenue-share CSV on S3, using the AWS SDK
 * for S3 and OpenCSV for parsing.
 */
@Service
public class PrebidRevenueShareService {

  private final S3Client s3Client;
  private static final String BUCKET_NAME = "ads-analytics-files";
  // Extended (revenue-share + wrapper-naming) CSV. Backs the query_revenue_share_naming Glue table,
  // which is now the single source for both the Prebid revenue-share join and the wrapId name-resolution
  // join. The legacy revenue-share-file/revenue_share.csv + query_bidder_wrapper_revenue_share are
  // retired (no longer written or read).
  private static final String FILE_KEY = "revenue-share-naming-file/revenue_share.csv";

  // Fixed CSV column write order (opencsv would otherwise sort columns alphabetically). Keeping the
  // original four columns in their positions and appending the naming columns at the end means the
  // existing Glue schema keeps reading correctly during the deploy window and the schema update is
  // purely additive (add trailing columns).
  private static final List<String> CSV_COLUMN_ORDER = List.of("BIDDERCODE", "DOMAIN",
      "REVENUESHARE", "WRAPID", "DOMAIN_DISPLAY_NAME", "CLIENT", "ACCOUNT_MANAGER");

  /**
   * Constructs the service and injects the S3 client and WrapperService dependencies.
   *
   * @param s3Client The AWS S3 client instance used for all S3 operations.
   */
  @Autowired
  public PrebidRevenueShareService(S3Client s3Client) {
    this.s3Client = s3Client;
  }

  /**
   * Fetches the CSV from S3 and parses each row into a {@link PrebidRevenueShareDto}. If the file
   * does not exist yet (e.g. on first run) a {@code NoSuchKeyException} is caught and an empty list
   * returned.
   *
   * @return all records from the CSV, or an empty list if the file does not exist.
   */
  public List<PrebidRevenueShareDto> getRevenueShares() {
    try {
      GetObjectRequest getObjectRequest = GetObjectRequest.builder()
          .bucket(BUCKET_NAME)
          .key(FILE_KEY)
          .build();

      InputStreamReader reader = new InputStreamReader(
          s3Client.getObject(getObjectRequest, ResponseTransformer.toInputStream()));

      return new CsvToBeanBuilder<PrebidRevenueShareDto>(reader)
          .withType(PrebidRevenueShareDto.class)
          .build()
          .parse();

    } catch (NoSuchKeyException e) {
      // File doesn't exist yet, return empty list
      return new ArrayList<>();
    }
  }

  /**
   * Updates existing revenue-share records in bulk, matching on bidderCode and wrapId. Existing
   * records are loaded into a Map for lookup. Updates with no matching record in the file are
   * ignored (this only updates, never inserts).
   *
   * @param updates A list of {@link PrebidRevenueShareDto} objects containing the data to be
   *                updated.
   */
  public void bulkUpdateRevenueShares(List<PrebidRevenueShareDto> updates) {
    List<PrebidRevenueShareDto> existingShares = getRevenueShares();
    Map<String, PrebidRevenueShareDto> existingSharesMap = existingShares.stream()
        .collect(
            Collectors.toMap(s -> s.getBidderCode() + ":" + s.getWrapId() + ":" + s.getDomain(),
                Function.identity()));

    for (PrebidRevenueShareDto update : updates) {
      // Update all hosts for this wrapId
      String keyPrefix = update.getBidderCode() + ":" + update.getWrapId() + ":";
      existingSharesMap.entrySet().stream()
          .filter(entry -> entry.getKey().startsWith(keyPrefix))
          .forEach(entry -> entry.getValue().setRevenueShare(update.getRevenueShare()));
    }
    writeRevenueShares(new ArrayList<>(existingSharesMap.values()));
  }

  /**
   * Adds or updates revenue share records in bulk (upsert). This method expands each record to all
   * hosts for the wrapId and upserts them.
   *
   * @param sharesToUpsert A list of {@link PrebidRevenueShareDto} objects to be added or updated.
   */
  public void bulkUpsertRevenueShares(List<PrebidRevenueShareDto> sharesToUpsert) {
    writeRevenueShares(sharesToUpsert);
  }

  /**
   * A private helper method to write a list of revenue share objects back to the CSV file in S3.
   * This method centralizes the write logic to avoid code duplication. It converts the list of
   * {@link PrebidRevenueShareDto} beans into a CSV-formatted string and then uploads this string to
   * S3, completely overwriting the previous version of the file.
   *
   * @param shares The final list of {@link PrebidRevenueShareDto} objects to be written to S3.
   * @throws RuntimeException if there is an error during file writing or S3 upload.
   */
  private void writeRevenueShares(List<PrebidRevenueShareDto> shares) {
    try (StringWriter writer = new StringWriter()) {

      HeaderColumnNameMappingStrategy<PrebidRevenueShareDto> strategy = new HeaderColumnNameMappingStrategy<>();
      strategy.setType(PrebidRevenueShareDto.class);
      strategy.setColumnOrderOnWrite(
          Comparator.comparingInt(header -> CSV_COLUMN_ORDER.indexOf(header.toUpperCase())));

      // Use the default quote char ('"') and quote only fields that need it (commas, quotes,
      // newlines). The naming columns — account_manager (a ", "-joined string), domain_display_name
      // and client (free text) — can contain commas, which would corrupt the CSV if written unquoted.
      // Glue's OpenCSVSerde parses the default double-quote quoting, and the read path
      // (CsvToBeanBuilder) handles quoted fields too.
      StatefulBeanToCsv<PrebidRevenueShareDto> beanToCsv = new StatefulBeanToCsvBuilder<PrebidRevenueShareDto>(
          writer).withMappingStrategy(strategy).withApplyQuotesToAll(false).build();
      beanToCsv.write(shares);

      PutObjectRequest putObjectRequest = PutObjectRequest.builder()
          .bucket(BUCKET_NAME)
          .key(FILE_KEY)
          .build();

      s3Client.putObject(putObjectRequest, RequestBody.fromString(writer.toString()));

    } catch (IOException | CsvDataTypeMismatchException | CsvRequiredFieldEmptyException e) {
      // Consider logging the exception
      throw new RuntimeException("Failed to write revenue shares to S3", e);
    }
  }
}