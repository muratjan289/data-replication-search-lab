package com.murat.datapipeline.ingestion.model;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ProductRecord(
        String productId,
        String sellerId,
        String category,
        String title,
        String description,
        BigDecimal price,
        String currency,
        Integer stock,
        OffsetDateTime updatedAt

) {
}
