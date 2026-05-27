package com.murat.datapipeline.ingestion.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hdfs")
public class HdfsProperties {

    private String webhdfsUrl;
    private String user;

    public String getWebhdfsUrl() {
        return webhdfsUrl;
    }

    public void setWebhdfsUrl(String webhdfsUrl) {
        this.webhdfsUrl = webhdfsUrl;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }
}