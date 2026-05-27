package com.murat.datapipeline.ingestion.storage;

import com.murat.datapipeline.ingestion.config.HdfsProperties;
import com.murat.datapipeline.ingestion.config.ProductIngestionProperties;
import org.apache.camel.Exchange;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class HdfsStorageService {

    private final HdfsProperties hdfsProperties;
    private final ProductIngestionProperties productIngestionProperties;
    private final RestClient restClient;

    public HdfsStorageService(
            HdfsProperties hdfsProperties,
            ProductIngestionProperties productIngestionProperties,
            RestClient.Builder restClientBuilder
    ) {
        this.hdfsProperties = hdfsProperties;
        this.productIngestionProperties = productIngestionProperties;
        this.restClient = restClientBuilder.build();
    }

    public void storeProductFile(Exchange exchange) {
        String body = exchange.getMessage().getBody(String.class);
        String fileName = exchange.getMessage().getHeader("CamelFileName", String.class);
        String processingDate = exchange.getMessage().getHeader("processingDate", String.class);

        if (body == null || fileName == null || processingDate == null) {
            throw new IllegalArgumentException("Body, fileName and processingDate must not be null");
        }

        String hdfsFilePath = productIngestionProperties.getRawOutputPath()
                + "/date=" + processingDate
                + "/" + fileName;

        createParentDirectoryIfNeeded(processingDate);
        createFile(hdfsFilePath, body);
    }

    private void createParentDirectoryIfNeeded(String processingDate) {
        String directoryPath = productIngestionProperties.getRawOutputPath()
                + "/date=" + processingDate;

        String url = hdfsProperties.getWebhdfsUrl()
                + directoryPath
                + "?op=MKDIRS&user.name=" + encode(hdfsProperties.getUser());

        restClient.put()
                .uri(URI.create(url))
                .retrieve()
                .toBodilessEntity();
    }

    private void createFile(String hdfsFilePath, String body) {
        String createUrl = hdfsProperties.getWebhdfsUrl()
                + hdfsFilePath
                + "?op=CREATE&overwrite=true&user.name=" + encode(hdfsProperties.getUser());

        HttpHeaders headers = restClient.put()
                .uri(URI.create(createUrl))
                .retrieve()
                .onStatus(
                        status -> status.isSameCodeAs(HttpStatus.TEMPORARY_REDIRECT),
                        (request, response) -> {
                        }
                )
                .toBodilessEntity()
                .getHeaders();

        URI uploadUri = headers.getLocation();

        if (uploadUri == null) {
            throw new IllegalStateException("WebHDFS did not return upload location for path: " + hdfsFilePath);
        }

        URI localUploadUri = rewriteDataNodeUriForLocalDocker(uploadUri);

        restClient.put()
                .uri(localUploadUri)
                .body(body.getBytes(StandardCharsets.UTF_8))
                .retrieve()
                .toBodilessEntity();
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private URI rewriteDataNodeUriForLocalDocker(URI originalUri) {
        return URI.create(
                "http://localhost:9864" + originalUri.getRawPath() + "?" + originalUri.getRawQuery()
        );
    }
}