package com.ads.analytics.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.Schema;
import org.apache.avro.SchemaBuilder;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.apache.avro.reflect.ReflectData;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.hadoop.conf.Configuration;
import org.apache.parquet.avro.AvroParquetWriter;
import org.apache.parquet.hadoop.ParquetFileWriter;
import org.apache.parquet.hadoop.ParquetWriter;
import org.apache.parquet.hadoop.metadata.CompressionCodecName;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ParquetUtil {

  private final S3Util s3Util;

  public ParquetUtil(S3Util s3Util) {
    this.s3Util = s3Util;
  }

  /**
   * Writes records to Parquet with a dynamic schema derived from the actual keys present in the
   * data. Only columns that exist in the records are included in the Parquet file.
   */
  public void writeDynamic(List<Map<String, Object>> records,
      String bucketName, String prefix, String objectName) {

    if (records == null || records.isEmpty()) {
      log.info("No records. Skip dynamic Parquet write.");
      return;
    }

    Set<String> allKeys = new LinkedHashSet<>();
    for (Map<String, Object> record : records) {
      allKeys.addAll(record.keySet());
    }

    Schema schema = buildDynamicSchema(records, allKeys);

    Path tempFile = null;
    try {
      tempFile = Files.createTempFile("data-", ".parquet");
      Configuration conf = new Configuration();
      org.apache.hadoop.fs.Path hadoopPath = new org.apache.hadoop.fs.Path(tempFile.toUri());

      try (ParquetWriter<GenericRecord> writer =
          AvroParquetWriter.<GenericRecord>builder(hadoopPath)
              .withSchema(schema)
              .withCompressionCodec(CompressionCodecName.SNAPPY)
              .withWriteMode(ParquetFileWriter.Mode.OVERWRITE)
              .withConf(conf)
              .build()) {

        for (Map<String, Object> record : records) {
          GenericRecord genericRecord = new GenericData.Record(schema);
          for (String key : allKeys) {
            Object value = record.get(key);
            if (value instanceof Integer) {
              value = ((Integer) value).longValue();
            } else if (value instanceof Float) {
              value = ((Float) value).doubleValue();
            }
            if (value != null) {
              genericRecord.put(key, value);
            }
          }
          writer.write(genericRecord);
        }
      }

      byte[] data = Files.readAllBytes(tempFile);
      s3Util.putObject(prefix, objectName, data, bucketName);

      log.info("Dynamic Parquet write complete. Records={} Columns={} S3={}/{}{}",
          records.size(), allKeys.size(), bucketName, prefix, objectName);

    } catch (IOException e) {
      log.error("Dynamic Parquet write/upload failed, exception={}",
          ExceptionUtils.getStackTrace(e));
      throw new RuntimeException("Dynamic Parquet write/upload failed", e);
    } finally {
      if (tempFile != null) {
        try {
          Files.deleteIfExists(tempFile);
        } catch (IOException ignored) {
        }
      }
    }
  }

  private Schema buildDynamicSchema(List<Map<String, Object>> records, Set<String> keys) {
    SchemaBuilder.FieldAssembler<Schema> assembler = SchemaBuilder
        .record("DynamicRecord")
        .namespace("com.ads.analytics")
        .fields();

    for (String key : keys) {
      Schema.Type avroType = inferAvroType(records, key);
      switch (avroType) {
        case LONG:
          assembler.optionalLong(key);
          break;
        case DOUBLE:
          assembler.optionalDouble(key);
          break;
        default:
          assembler.optionalString(key);
          break;
      }
    }
    return assembler.endRecord();
  }

  private Schema.Type inferAvroType(List<Map<String, Object>> records, String key) {
    for (Map<String, Object> record : records) {
      Object value = record.get(key);
      if (value != null) {
        if (value instanceof Long || value instanceof Integer) {
          return Schema.Type.LONG;
        } else if (value instanceof Double || value instanceof Float) {
          return Schema.Type.DOUBLE;
        }
        return Schema.Type.STRING;
      }
    }
    return Schema.Type.STRING;
  }

  public <T> void write(List<T> records, Class<T> recordClass,
      String bucketName, String prefix, String objectName) {

    if (records == null || records.isEmpty()) {
      log.info("No records. Skip Parquet write.");
      return;
    }

    Path tempFile = null;

    try {
      tempFile = Files.createTempFile("data-", ".parquet");

      Configuration conf = new Configuration();
      org.apache.hadoop.fs.Path hadoopPath = new org.apache.hadoop.fs.Path(tempFile.toUri());

      try (ParquetWriter<T> writer =
          AvroParquetWriter.<T>builder(hadoopPath)
              .withSchema(ReflectData.get().getSchema(recordClass))
              .withDataModel(ReflectData.get())
              .withCompressionCodec(CompressionCodecName.SNAPPY)
              .withWriteMode(ParquetFileWriter.Mode.OVERWRITE)
              .withConf(conf)
              .build()) {

        for (T record : records) {
          writer.write(record);
        }
      }

      byte[] data = Files.readAllBytes(tempFile);
      s3Util.putObject(prefix, objectName, data, bucketName);

      log.info("Parquet write and upload complete. Records={} S3={}/{}{}",
          records.size(), bucketName, prefix, objectName);

    } catch (IOException e) {
      log.error("Parquet write/upload failed, exception={}", ExceptionUtils.getStackTrace(e));
      throw new RuntimeException("Parquet write/upload failed", e);

    } finally {
      if (tempFile != null) {
        try {
          Files.deleteIfExists(tempFile);
        } catch (IOException ignored) {
        }
      }
    }
  }
}