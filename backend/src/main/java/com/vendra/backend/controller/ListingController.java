package com.vendra.backend.controller;

import com.vendra.backend.dto.listing.*;
import com.vendra.backend.service.ListingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listings")
@RequiredArgsConstructor
public class ListingController {

    private final ListingService listingService;

    @GetMapping
    public ResponseEntity<Page<ListingSummaryResponse>> getActiveListings(
            @PageableDefault(size=20) Pageable pageable){
        return ResponseEntity.ok(listingService.getActiveListings(pageable));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<ListingSummaryResponse>> getActiveListingsByCategory(
            @PathVariable Long categoryId,
            @PageableDefault(size=20) Pageable pageable){
        return ResponseEntity.ok(listingService.getActiveListingsByCategory(categoryId, pageable));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<ListingSummaryResponse>> getListingsByUser(
            @PathVariable Long userId,
            @PageableDefault(size=20) Pageable pageable,
            @AuthenticationPrincipal UserDetails userDetails) {
        String viewerUsername = userDetails != null ? userDetails.getUsername() : null;
        return ResponseEntity.ok(listingService.getListingsByUser(userId, pageable, viewerUsername));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ListingDetailResponse> getListingById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        String viewerUsername = userDetails != null ? userDetails.getUsername() : null;
        return ResponseEntity.ok(listingService.getListingById(id, viewerUsername));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ListingSummaryResponse>> searchActiveListings(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @PageableDefault(size=20) Pageable pageable){
        return ResponseEntity.ok(listingService.searchActiveListings(query, categoryId, pageable));
    }

    @PostMapping
    public ResponseEntity<ListingDetailResponse> createListing(
            @Valid @RequestBody CreateListingRequest createListingRequest,
            @AuthenticationPrincipal UserDetails userDetails){
        ListingDetailResponse created=listingService.createListing(createListingRequest,userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ListingDetailResponse> updateListing(
            @PathVariable Long id,
            @Valid @RequestBody UpdateListingRequest userRequest,
            @AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.ok(listingService.updateListing(id,userRequest,userDetails.getUsername()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteListing(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        listingService.deleteListing(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{listingId}/images")
    public ResponseEntity<ListingImageResponse> addListingImage(
            @PathVariable Long listingId,
            @RequestParam String imageUrl,
            @RequestParam(defaultValue = "false") Boolean isPrimary,
            @AuthenticationPrincipal UserDetails userDetails){
        ListingImageResponse savedImage=listingService.addImageToListing(listingId,imageUrl,isPrimary,userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(savedImage);
    }

    @DeleteMapping("/{listingId}/images/{imageId}")
    public ResponseEntity<Void> deleteImageFromListing(
            @PathVariable Long listingId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal UserDetails userDetails){
        listingService.deleteImageFromListing(listingId,imageId,userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
