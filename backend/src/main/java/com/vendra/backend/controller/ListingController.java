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

    @GetMapping("/{id}")
    public ResponseEntity<ListingDetailResponse> getListingById(@PathVariable Long id){
        return ResponseEntity.ok(listingService.getListingById(id));
    }

    @PostMapping
    public ResponseEntity<ListingDetailResponse> createListing(
            @Valid @RequestBody CreateListingRequest createListingRequest,
            @RequestParam Long userId){
        ListingDetailResponse created=listingService.createListing(createListingRequest,userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ListingDetailResponse> updateListing(
            @PathVariable Long id,
            @Valid @RequestBody UpdateListingRequest userRequest,
            @RequestParam Long userId){
        return ResponseEntity.ok(listingService.updateListing(id,userRequest,userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteListing(
            @PathVariable Long id,
            @RequestParam Long userId){
        listingService.deleteListing(id,userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{listingId}/images")
    public ResponseEntity<ListingImageResponse> addListingImage(
            @PathVariable Long listingId,
            @RequestParam String imageUrl,
            @RequestParam(defaultValue = "false") Boolean isPrimary,
            @RequestParam Long userId){
        ListingImageResponse savedImage=listingService.addImageToListing(listingId,imageUrl,isPrimary,userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedImage);
    }

    @DeleteMapping("/{listingId}/images/{imageId}")
    public ResponseEntity<Void> deleteImageFromListing(
            @PathVariable Long listingId,
            @PathVariable Long imageId,
            @RequestParam Long userId){
        listingService.deleteImageFromListing(listingId,imageId,userId);
        return ResponseEntity.noContent().build();
    }
}
