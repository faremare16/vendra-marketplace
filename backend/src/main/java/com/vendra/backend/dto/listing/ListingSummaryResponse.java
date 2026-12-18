package com.vendra.backend.dto.listing;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ListingSummaryResponse(
        Long id,
        String title,
        String description,
        BigDecimal price,
        String city,
        String country,
        String condition,
        String status,
        String categoryName,
        String primaryImageUrl,
        LocalDateTime createdAt
) {}
