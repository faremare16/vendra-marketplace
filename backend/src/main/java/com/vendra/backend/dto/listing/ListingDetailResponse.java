package com.vendra.backend.dto.listing;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ListingDetailResponse(
        Long id,
        String title,
        String description,
        BigDecimal price,
        String city,
        String country,
        String condition,
        String status,
        Long categoryId,
        String categoryName,
        String categorySlug,
        Long sellerId,
        String sellerUsername,
        String primaryImageUrl,
        List<ListingImageResponse> images,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
