package com.ads.analytics.service;

import com.ads.analytics.dto.WrapperBidderOwnershipCsvDto;
import com.opencsv.CSVWriter;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import com.opencsv.exceptions.CsvDataTypeMismatchException;
import com.opencsv.exceptions.CsvRequiredFieldEmptyException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

/**
 * Service for managing wrapper bidder ownership records stored as a CSV file on Amazon S3. Handles
 * reading, parsing, and writing the CSV data using AWS SDK for S3 and the OpenCSV library.
 */
@Service
@Slf4j
public class WrapperBidderOwnershipS3Service {

  private final S3Client s3Client;
  private static final String BUCKET_NAME = "ads-analytics-files";
  private static final String FILE_KEY = "ownership-file/bidder_ownership.csv";

  @Autowired
  public WrapperBidderOwnershipS3Service(S3Client s3Client) {
    this.s3Client = s3Client;
  }

  /**
   * Retrieves the complete list of bidder ownership records from the CSV file in S3. Returns an
   * empty list if the file does not yet exist.
   *
   * @return all ownership records from the CSV, or an empty list if the file is absent.
   */
  public List<WrapperBidderOwnershipCsvDto> getOwnerships() {
    try {
      GetObjectRequest getObjectRequest = GetObjectRequest.builder()
          .bucket(BUCKET_NAME)
          .key(FILE_KEY)
          .build();

      InputStreamReader reader = new InputStreamReader(
          s3Client.getObject(getObjectRequest, ResponseTransformer.toInputStream()));

      return new CsvToBeanBuilder<WrapperBidderOwnershipCsvDto>(reader)
          .withType(WrapperBidderOwnershipCsvDto.class)
          .build()
          .parse();

    } catch (NoSuchKeyException e) {
      return new ArrayList<>();
    }
  }

  /**
   * Writes the full list of ownership records to the CSV file in S3, completely replacing its
   * previous contents.
   *
   * @param ownerships the ownership records to write.
   */
  public void bulkUpsertOwnerships(List<WrapperBidderOwnershipCsvDto> ownerships) {
    writeOwnerships(ownerships);
  }

  private void writeOwnerships(List<WrapperBidderOwnershipCsvDto> ownerships) {
    try (StringWriter writer = new StringWriter()) {

      StatefulBeanToCsv<WrapperBidderOwnershipCsvDto> beanToCsv =
          new StatefulBeanToCsvBuilder<WrapperBidderOwnershipCsvDto>(writer)
              .withQuotechar(CSVWriter.NO_QUOTE_CHARACTER)
              .build();
      beanToCsv.write(ownerships);

      PutObjectRequest putObjectRequest = PutObjectRequest.builder()
          .bucket(BUCKET_NAME)
          .key(FILE_KEY)
          .build();

      s3Client.putObject(putObjectRequest, RequestBody.fromString(writer.toString()));
      log.info("Successfully wrote {} ownership records to S3", ownerships.size());

    } catch (IOException | CsvDataTypeMismatchException | CsvRequiredFieldEmptyException e) {
      throw new RuntimeException("Failed to write bidder ownership CSV to S3", e);
    }
  }
}
