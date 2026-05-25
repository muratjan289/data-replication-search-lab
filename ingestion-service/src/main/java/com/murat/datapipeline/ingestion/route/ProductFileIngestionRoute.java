package com.murat.datapipeline.ingestion.route;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ProductFileIngestionRoute extends RouteBuilder {
    private final ObjectMapper objectMapper;

    public ProductFileIngestionRoute(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void configure() {
        from("file:../data-samples/input/products?delete=true&include=.*\\.json")
                .routeId("product-file-ingestion-route")
                .log("Product file detected: ${header.CamelFileName}")
                .log("Reading product file from: ${header.CamelFileAbsolutePath}")
                .convertBodyTo(String.class)
                .setHeader("processingDate", method(this, "currentDate"))
                .choice()
                .when(this::isValidJsonContent)
                .log("Product file is valid: ${header.CamelFileName}")
                .toD("file:../data/raw/products/date=${header.processingDate}")
                .log("Product file stored in raw storage for date=${header.processingDate}: ${header.CamelFileName}")
                .otherwise()
                .log("Invalid product file detected: ${header.CamelFileName}")
                .toD("file:../data/error/products/date=${header.processingDate}")
                .log("Invalid product file moved to error storage for date=${header.processingDate}: ${header.CamelFileName}")
                .end();

    }
    private boolean isValidJsonContent(Exchange exchange) {
        String body = exchange.getIn().getBody(String.class);

        if (body == null || body.isBlank()) {
            return false;
        }
        try {

            objectMapper.readTree(body);
            return true;
        } catch (Exception ex) {
            return false;

        }

    }

    public String currentDate(){
        return LocalDate.now().toString();
    }
}