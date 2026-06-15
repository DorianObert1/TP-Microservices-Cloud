package com.utopios.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.ServerSideEncryption;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportJob {

    private static final Logger log = LoggerFactory.getLogger(ReportJob.class);

    public static void main(String[] args) {
        String region = getEnv("AWS_REGION", "eu-west-3");
        String bookingsTable = getEnv("DYNAMODB_TABLE_BOOKINGS", "utopios-bookings");
        String reportsBucket = getEnv("S3_BUCKET_REPORTS", "utopios-reports-local");

        log.info("Starting report job — table={} bucket={}", bookingsTable, reportsBucket);

        DynamoDbClient dynamoDb = DynamoDbClient.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();

        S3Client s3 = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();

        // Scan all bookings
        List<Map<String, Object>> bookings = dynamoDb
                .scan(ScanRequest.builder().tableName(bookingsTable).build())
                .items()
                .stream()
                .map(ReportJob::toPlainMap)
                .toList();

        log.info("Scanned {} bookings", bookings.size());

        // Build report
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("generatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        report.put("date", date);
        report.put("totalBookings", bookings.size());
        report.put("totalRevenue", bookings.stream()
                .mapToDouble(b -> ((Number) b.getOrDefault("amount", 0)).doubleValue())
                .sum());
        report.put("bookings", bookings);

        // Serialize to JSON
        ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        String json;
        try {
            json = mapper.writeValueAsString(report);
        } catch (Exception e) {
            log.error("Failed to serialize report", e);
            System.exit(1);
            return;
        }

        // Upload to S3
        String s3Key = "reports/" + date + "/report-" + timestamp + ".json";
        s3.putObject(
                PutObjectRequest.builder()
                        .bucket(reportsBucket)
                        .key(s3Key)
                        .contentType("application/json")
                        .serverSideEncryption(ServerSideEncryption.AES256)
                        .build(),
                RequestBody.fromString(json)
        );

        log.info("Report uploaded to s3://{}/{}", reportsBucket, s3Key);
        log.info("Done — {} bookings, total revenue: {}", bookings.size(),
                report.get("totalRevenue"));
    }

    private static Map<String, Object> toPlainMap(Map<String, AttributeValue> item) {
        Map<String, Object> map = new LinkedHashMap<>();
        item.forEach((key, value) -> {
            if (value.s() != null) map.put(key, value.s());
            else if (value.n() != null) map.put(key, Double.parseDouble(value.n()));
            else map.put(key, value.toString());
        });
        return map;
    }

    private static String getEnv(String name, String defaultValue) {
        String value = System.getenv(name);
        return (value != null && !value.isBlank()) ? value : defaultValue;
    }
}
