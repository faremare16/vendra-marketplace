package com.vendra.backend.dto.listing;

public record ListingImageResponse(
        Long id,
        String imageUrl,
        boolean isPrimary,
        Integer sortOrder
) {}

