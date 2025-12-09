package com.webapp.refermart.service;

import com.webapp.refermart.configuration.AppConfig;
import com.webapp.refermart.exception.InvalidInputException;
import com.webapp.refermart.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.Map;

import static com.webapp.refermart.util.FileUtil.createTimestampedFilename;

@Service
public class FileService {

    private final AppConfig appConfig;
    private final S3Presigner s3Presigner;
    private final S3Client s3Client;

    @Autowired
    public FileService(final S3Presigner s3Presigner, final AppConfig appConfig, final S3Client s3Client) {
        this.s3Presigner = s3Presigner;
        this.appConfig = appConfig;
        this.s3Client = s3Client;
    }

    /**
     * Generates a pre-signed URL for downloading a file from S3.
     */
    public String generateGetPresignedUrl(String filePath) {
        String sanitizedFilePath = validateAndSanitize(filePath);
        try {
            GetObjectRequest objectRequest = GetObjectRequest.builder()
                .bucket(appConfig.getS3BucketName())
                .key(sanitizedFilePath)
                .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(appConfig.getS3SignatureDurationInMinutes()))
                .getObjectRequest(objectRequest)
                .build();

            return s3Presigner.presignGetObject(presignRequest).url().toExternalForm();
        } catch (Exception e) {
            throw new ServiceException("Failed to generate GET pre-signed URL.", e, "Could not generate download link.");
        }
    }

    /**
     * Generates a pre-signed URL for uploading a file to S3.
     */
    public Map<String, Object> generatePutPresignedUrl(String filePath) {
        String sanitizedFilepath = createTimestampedFilename(validateAndSanitize(filePath));
        try {
            PutObjectRequest objectRequest = PutObjectRequest.builder()
                .bucket(appConfig.getS3BucketName())
                .key(sanitizedFilepath)
                .build();

            PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(appConfig.getS3SignatureDurationInMinutes()))
                .putObjectRequest(objectRequest)
                .build();

            String presignedUrl = s3Presigner.presignPutObject(presignRequest).url().toExternalForm();

            return Map.of("url", presignedUrl, "file", sanitizedFilepath);
        } catch (Exception e) {
            throw new ServiceException("Failed to generate PUT pre-signed URL.", e, "Could not generate upload link.");
        }
    }

    /**
     * Validates that the file path is not null or empty and trims leading/trailing whitespace.
     */
    private String validateAndSanitize(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new InvalidInputException("Invalid file path.", "The file name provided is invalid.");
        }
        return filePath.trim();
    }

    /**
     * Downloads a file from S3 and returns its contents as a byte array.
     */
    public byte[] downloadFileAsBytes(String filePath) {
        String sanitizedFilepath = validateAndSanitize(filePath);

        try {
            GetObjectRequest objectRequest = GetObjectRequest.builder()
                .key(sanitizedFilepath)
                .bucket(appConfig.getS3BucketName())
                .build();

            ResponseBytes<GetObjectResponse> objectBytes = s3Client.getObject(objectRequest, ResponseTransformer.toBytes());

            return objectBytes.asByteArray();
        } catch (S3Exception e) {
            throw new ServiceException("Failed to get object bytes from S3.", e, "Could not retrieve object from bucket.");
        }
    }
}
