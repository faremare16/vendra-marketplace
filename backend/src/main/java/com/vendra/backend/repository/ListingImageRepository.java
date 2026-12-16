package com.vendra.backend.repository;

import com.vendra.backend.entity.ListingImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ListingImageRepository extends JpaRepository<ListingImage, Long> {
    List<ListingImage> findByListing_IdOrderBySortOrderAsc(Long listingId);
    Optional<ListingImage> findByListing_IdAndIsPrimary(Long listingId, boolean isPrimary);
}
