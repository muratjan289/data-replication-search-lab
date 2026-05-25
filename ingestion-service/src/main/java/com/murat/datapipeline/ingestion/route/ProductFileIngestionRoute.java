package com.murat.datapipeline.ingestion.route;

import com.murat.datapipeline.ingestion.config.ProductIngestionProperties;
import com.murat.datapipeline.ingestion.validation.ProductFileValidator;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ProductFileIngestionRoute extends RouteBuilder {

    private final ProductFileValidator productFileValidator;
    private final ProductIngestionProperties properties;

    public ProductFileIngestionRoute(
            ProductFileValidator productFileValidator,
            ProductIngestionProperties properties

    ) {

        this.productFileValidator = productFileValidator;
        this.properties = properties;

    }

    @Override
    public void configure() {

        from(properties.getInputUri())
                .routeId("product-file-ingestion-route")
                .log("Product file detected: ${header.CamelFileName}")
                .log("Reading product file from: ${header.CamelFileAbsolutePath}")
                .convertBodyTo(String.class)
                .setHeader("processingDate", method(this, "currentDate"))
                .choice()
                .when(this::isValidProductFile)
                .log("Product file passed business validation: ${header.CamelFileName}")
                .toD("file:../data/raw/products/date=${header.processingDate}")
                .log("Product file stored in raw storage for date=${header.processingDate}: ${header.CamelFileName}")
                .otherwise()
                .log("Product file failed business validation: ${header.CamelFileName}")
                .toD("file:../data/error/products/date=${header.processingDate}")
                .log("Invalid product file moved to error storage for date=${header.processingDate}: ${header.CamelFileName}")
                .end();
    }

    private boolean isValidProductFile(Exchange exchange) {
        String body = exchange.getMessage().getBody(String.class);
        return productFileValidator.isValidProductFile(body);
    }

    public String currentDate() {
        return LocalDate.now().toString();
    }
}