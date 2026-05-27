package com.murat.datapipeline.ingestion;

import com.murat.datapipeline.ingestion.config.HdfsProperties;
import com.murat.datapipeline.ingestion.config.ProductIngestionProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({ProductIngestionProperties.class,
        HdfsProperties.class
})

public class IngestionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(IngestionServiceApplication.class, args);
    }

}
