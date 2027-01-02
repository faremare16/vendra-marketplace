package com.vendra.backend.repository;

import com.vendra.backend.entity.Listing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListingRepository extends JpaRepository<Listing, Long> {
    Page<Listing> findByStatus(Listing.ListingStatus status, Pageable pageable);
    Page<Listing> findByCategoryId(Long categoryId, Pageable pageable);
    Page<Listing> findByUserId(Long userId, Pageable pageable);
    Page<Listing> findByUserIdAndStatus(Long userId, Listing.ListingStatus status, Pageable pageable);
    Page<Listing> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<Listing> findByCategoryIdAndStatus(Long categoryId, Listing.ListingStatus status, Pageable pageable);
    Page<Listing> findByTitleContainingIgnoreCaseAndStatus(String title, Listing.ListingStatus status, Pageable pageable);
    Page<Listing> findByTitleContainingIgnoreCaseAndCategoryIdAndStatus(String title, Long categoryId, Listing.ListingStatus status, Pageable pageable);
    boolean existsByCategoryId(Long categoryId);
}
