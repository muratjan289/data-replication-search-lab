package com.murat.datapipeline.ingestion.validation;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.murat.datapipeline.ingestion.model.ProductRecord;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
public class ProductFileValidator {

    private final ObjectMapper objectMapper;

    public ProductFileValidator(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public boolean isValidProductFile(String body) {
        if (body == null || body.isBlank()) {
            return false;
        }

        try {
            String trimmedBody = body.trim();

            if (trimmedBody.startsWith("[")) {
                return validateJsonArray(trimmedBody);
            }

            return validateJsonLines(trimmedBody);

        } catch (Exception ex) {
            return false;
        }
    }

    private boolean validateJsonArray(String body) throws Exception {
        List<ProductRecord> products = objectMapper.readValue(
                body,
                new TypeReference<List<ProductRecord>>() {
                }
        );

        if (products.isEmpty()) {
            return false;
        }

        return products.stream().allMatch(this::isValidProduct);
    }

    private boolean validateJsonLines(String body) {
        List<String> lines = Arrays.stream(body.split("\\R"))
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .toList();

        if (lines.isEmpty()) {
            return false;
        }

        return lines.stream().allMatch(this::isValidProductLine);
    }

    private boolean isValidProductLine(String line) {
        try {
            ProductRecord product = objectMapper.readValue(line, ProductRecord.class);
            return isValidProduct(product);
        } catch (Exception ex) {
            return false;
        }
    }

    private boolean isValidProduct(ProductRecord product) {
        if (product == null) {
            return false;
        }

        return hasText(product.productId())
                && hasText(product.sellerId())
                && hasText(product.category())
                && hasText(product.title())
                && product.price() != null
                && product.price().compareTo(BigDecimal.ZERO) >= 0
                && hasText(product.currency())
                && product.stock() != null
                && product.stock() >= 0
                && product.updatedAt() != null;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}