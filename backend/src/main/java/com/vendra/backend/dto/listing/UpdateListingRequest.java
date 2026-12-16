package com.vendra.backend.dto.listing;

import com.vendra.backend.entity.Listing;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateListingRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 100, message = "Title must not exceed 100 characters")
        String title,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
        BigDecimal price,

        @NotNull(message = "Condition is required")
        Listing.ListingCondition condition,

        @NotNull(message = "Status is required")
        Listing.ListingStatus status,

        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City must not exceed 100 characters")
        String city,

        @NotNull(message = "Category ID is required")
        @Positive(message = "Category ID must be a positive number")
        Long categoryId
) {}
