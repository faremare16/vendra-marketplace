package com.vendra.backend.service;

import com.vendra.backend.dto.listing.*;
import com.vendra.backend.entity.Category;
import com.vendra.backend.entity.Listing;
import com.vendra.backend.entity.ListingImage;
import com.vendra.backend.entity.User;
import com.vendra.backend.exception.BadRequestException;
import com.vendra.backend.exception.ResourceNotFoundException;
import com.vendra.backend.repository.CategoryRepository;
import com.vendra.backend.repository.ListingImageRepository;
import com.vendra.backend.repository.ListingRepository;
import com.vendra.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hibernate.internal.util.PropertiesHelper.map;

@Service
@RequiredArgsConstructor
public class ListingService {
    private final ListingRepository listingRepository;
    private final ListingImageRepository listingImageRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ImageUploadService imageUploadService;

    @Transactional(readOnly=true)
    public Page<ListingSummaryResponse> getActiveListings(Pageable pageable) {
        return listingRepository.findByStatus(Listing.ListingStatus.ACTIVE, pageable)
                .map(this::mapToListingSummaryResponse);
    }

    @Transactional
    public Page<ListingSummaryResponse> getActiveListingsByCategory(Long categoryId, Pageable pageable) {
        return listingRepository
                .findByCategoryIdAndStatus(categoryId, Listing.ListingStatus.ACTIVE, pageable)
                .map(this::mapToListingSummaryResponse);
    }

    @Transactional(readOnly=true)
    public Page<ListingSummaryResponse> getListingsByUser(Long userId, Pageable pageable, String viewerUsername) {
        boolean isOwner=viewerUsername!=null && userRepository.findByUsername(viewerUsername)
                .map(u->u.getId().equals(userId))
                .orElse(false);

        if(isOwner){
            return listingRepository.findByUserId(userId, pageable).map(this::mapToListingSummaryResponse);
        }

        return listingRepository.findByUserIdAndStatus(userId, Listing.ListingStatus.ACTIVE, pageable)
                .map(this::mapToListingSummaryResponse);
    }

    @Transactional(readOnly=true)
    public ListingDetailResponse getListingById(Long id, String viewerUsername) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));

        boolean isOwner = viewerUsername != null && listing.getUser().getUsername().equals(viewerUsername);
        if(listing.getStatus() != Listing.ListingStatus.ACTIVE && !isOwner) {
            throw new ResourceNotFoundException("Listing not found with id: " + id);
        }

        List<ListingImageResponse> images = listingImageRepository
                .findByListing_IdOrderBySortOrderAsc(listing.getId())
                .stream()
                .map(image -> new ListingImageResponse(
                        image.getId(),
                        image.getImageUrl(),
                        image.isPrimary(),
                        image.getSortOrder()
                ))
                .toList();
        String primaryImageUrl = images.stream()
                .filter(ListingImageResponse::isPrimary)
                .map(ListingImageResponse::imageUrl)
                .findFirst()
                .orElse(null);

        return new ListingDetailResponse(
                listing.getId(),
                listing.getTitle(),
                listing.getDescription(),
                listing.getPrice(),
                listing.getCity(),
                listing.getCountry(),
                listing.getCondition().name(),
                listing.getStatus().name(),
                listing.getCategory().getId(),
                listing.getCategory().getName(),
                listing.getCategory().getSlug(),
                listing.getUser().getId(),
                listing.getUser().getUsername(),
                primaryImageUrl,
                images,
                listing.getListingCreatedAt(),
                listing.getListingUpdatedAt()
        );

    }

    @Transactional
    public ListingDetailResponse createListing(CreateListingRequest request, String username) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));

        User user = getAuthenticatedUser(username);


        Listing listing = new Listing();
        listing.setTitle(request.title());
        listing.setDescription(request.description());
        listing.setPrice(request.price());
        listing.setCity(request.city());
        listing.setCountry(request.country());
        listing.setCondition(request.condition());
        listing.setStatus(Listing.ListingStatus.ACTIVE);
        listing.setCategory(category);
        listing.setUser(user);

        listing = listingRepository.save(listing);

        List<String> imageUrls=request.imageUrls()==null
                ? List.of()
                : request.imageUrls();

        for(int i=0; i<imageUrls.size(); i++){
            ListingImage image=new ListingImage();
            image.setListing(listing);
            image.setImageUrl(imageUrls.get(i));
            image.setPrimary(i==0);
            image.setSortOrder(i);

            listingImageRepository.save(image);
        }

        return getListingById(listing.getId(), username);
    }

    @Transactional
    public ListingDetailResponse updateListing(Long id, UpdateListingRequest request, String username) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));

        if(!listing.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("You are not authorized to update this listing.");
        }

        Category category=categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.categoryId()));

        listing.setTitle(request.title());
        listing.setDescription(request.description());
        listing.setPrice(request.price());
        listing.setCity(request.city());
        listing.setCountry(request.country());
        listing.setCondition(request.condition());
        listing.setStatus(request.status());
        listing.setCategory(category);

        Listing updatedListing = listingRepository.save(listing);

        List<String> newImageUrls=request.imageUrls()==null
                ? List.of()
                : request.imageUrls();

        List<ListingImage> oldImages=listingImageRepository.findByListing_IdOrderBySortOrderAsc(id);

        boolean isAdmin=listing.getUser().getRole()!=null && "ADMIN".equals(listing.getUser().getRole().getName());

        for(ListingImage oldImage:oldImages){
            if(!newImageUrls.contains(oldImage.getImageUrl())){
                imageUploadService.deleteImage(oldImage.getImageUrl(), listing.getUser().getId(), isAdmin);
            }
        }

        listingImageRepository.deleteAll(oldImages);

        for(int i=0; i<newImageUrls.size(); i++){
            ListingImage image=new ListingImage();
            image.setListing(updatedListing);
            image.setImageUrl(newImageUrls.get(i));
            image.setPrimary(i==0);
            image.setSortOrder(i);

            listingImageRepository.save(image);
        }

        return getListingById(updatedListing.getId(), username);
    }

    @Transactional
    public void deleteListing(Long id, String username) {
        Listing listing = listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + id));

        if(!listing.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("You are not authorized to delete this listing.");
        }

        List<ListingImage> images=listingImageRepository.findByListing_IdOrderBySortOrderAsc(id);

        boolean isAdmin=listing.getUser().getRole()!=null && "ADMIN".equals(listing.getUser().getRole().getName());

        for(ListingImage image:images){
            imageUploadService.deleteImage(image.getImageUrl(), listing.getUser().getId(), isAdmin);
        }

        listingImageRepository.deleteAll(images);
        listingRepository.delete(listing);
    }

    @Transactional
    public ListingImageResponse addImageToListing(Long listingId, String imageUrl, boolean isPrimary, String username) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + listingId));

        if (!listing.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("You are not authorized to add images to this listing.");
        }

        List<ListingImage> existingImages = listingImageRepository.findByListing_IdOrderBySortOrderAsc(listingId);

        if(isPrimary){
            existingImages.stream()
                    .filter(ListingImage::isPrimary)
                    .forEach(image -> image.setPrimary(false));
            listingImageRepository.saveAll(existingImages);
        }

        boolean shouldBePrimary = isPrimary || existingImages.isEmpty();

        ListingImage image=new ListingImage();
        image.setListing(listing);
        image.setImageUrl(imageUrl);
        image.setPrimary(shouldBePrimary);
        image.setSortOrder(existingImages.size());

        ListingImage savedImage= listingImageRepository.save(image);

        return new ListingImageResponse(
                savedImage.getId(),
                savedImage.getImageUrl(),
                savedImage.isPrimary(),
                savedImage.getSortOrder()
        );
    }

    @Transactional
    public void deleteImageFromListing(Long listingId, Long imageId, String username) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found with id: " + listingId));

        if (!listing.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("You are not authorized to delete images from this listing.");
        }

        ListingImage image = listingImageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found with id: " + imageId));

        if (!image.getListing().getId().equals(listingId)) {
            throw new BadRequestException("This image does not belong to the specified listing.");
        }

        boolean isPrimary=image.isPrimary();

        List<ListingImage> remainingImage=listingImageRepository
                .findByListing_IdOrderBySortOrderAsc(listingId)
                .stream()
                .filter(img -> !img.getId().equals(imageId))
                .toList();

        boolean isAdmin=listing.getUser().getRole()!=null && "ADMIN".equals(listing.getUser().getRole().getName());

        listingImageRepository.delete(image);
        imageUploadService.deleteImage(image.getImageUrl(), listing.getUser().getId(), isAdmin);

        if(isPrimary && !remainingImage.isEmpty()){
            ListingImage newPrimaryImage=remainingImage.get(0);
            newPrimaryImage.setPrimary(true);
            listingImageRepository.save(newPrimaryImage);
        }
    }

    @Transactional(readOnly = true)
    public Page<ListingSummaryResponse> searchActiveListings(
            String query,
            Long categoryId,
            Pageable pageable){
        String cleanQuery=query==null ? "" : query.trim();
        boolean hasQuery=!cleanQuery.isEmpty();
        boolean hasCategory=categoryId!=null;

        Page<Listing> page;
        if(hasQuery && hasCategory){
            page=listingRepository.findByTitleContainingIgnoreCaseAndCategoryIdAndStatus(
                    cleanQuery, categoryId, Listing.ListingStatus.ACTIVE, pageable);
        } else if(hasQuery){
            page=listingRepository.findByTitleContainingIgnoreCaseAndStatus(
                    cleanQuery, Listing.ListingStatus.ACTIVE, pageable);
        } else if(hasCategory){
            page=listingRepository.findByCategoryIdAndStatus(
                    categoryId, Listing.ListingStatus.ACTIVE, pageable);
        } else {
            page=listingRepository.findByStatus(Listing.ListingStatus.ACTIVE, pageable);
        }

        return page.map(this::mapToListingSummaryResponse);
    }

    private ListingSummaryResponse mapToListingSummaryResponse(Listing listing) {
        String primaryImageUrl = listingImageRepository
                .findByListing_IdAndIsPrimary(listing.getId(), true)
                .map(image -> image.getImageUrl())
                .orElse(null);

        return new ListingSummaryResponse(
                listing.getId(),
                listing.getTitle(),
                listing.getDescription(),
                listing.getPrice(),
                listing.getCity(),
                listing.getCountry(),
                listing.getCondition().name(),
                listing.getStatus().name(),
                listing.getCategory().getName(),
                primaryImageUrl,
                listing.getListingCreatedAt()
        );
    }

    private User getAuthenticatedUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }
}
