package com.murat.datapipeline.ingestion.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pipeline.products")
public class ProductIngestionProperties {

    private String inputUri;
    private String rawOutputPath;
    private String errorOutputUri;

    public String getInputUri() {
        return inputUri;
    }

    public void setInputUri(String inputUri) {
        this.inputUri = inputUri;
    }

    public String getRawOutputPath() {
        return rawOutputPath;
    }

    public void setRawOutputPath(String rawOutputPath) {
        this.rawOutputPath = rawOutputPath;
    }

    public String getErrorOutputUri() {
        return errorOutputUri;
    }

    public void setErrorOutputUri(String errorOutputUri) {
        this.errorOutputUri = errorOutputUri;
    }
}