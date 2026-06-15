package com.utopios.ticket.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.time.Duration;

@Repository
public class TicketS3Repository {

    private final S3Client s3Client;
    private final S3Presigner presigner;
    private final String bucket;
    private final long presignedUrlDurationMinutes;

    public TicketS3Repository(
            S3Client s3Client,
            S3Presigner presigner,
            @Value("${aws.s3.bucket}") String bucket,
            @Value("${aws.s3.presigned-url-duration-minutes}") long presignedUrlDurationMinutes) {
        this.s3Client = s3Client;
        this.presigner = presigner;
        this.bucket = bucket;
        this.presignedUrlDurationMinutes = presignedUrlDurationMinutes;
    }

    public void upload(String key, String content) {
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .contentType("text/plain")
                        .serverSideEncryption(ServerSideEncryption.AES256)
                        .build(),
                RequestBody.fromString(content)
        );
    }

    public String generatePresignedUrl(String key) {
        // Verify object exists
        try {
            s3Client.headObject(HeadObjectRequest.builder().bucket(bucket).key(key).build());
        } catch (NoSuchKeyException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found: " + key);
        }

        return presigner.presignGetObject(GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(presignedUrlDurationMinutes))
                .getObjectRequest(GetObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .build())
                .build())
                .url()
                .toString();
    }
}
