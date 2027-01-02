package com.vendra.backend.service;

import com.vendra.backend.dto.listing.UpdateListingRequest;
import com.vendra.backend.entity.Listing;
import com.vendra.backend.entity.ListingImage;
import com.vendra.backend.entity.User;
import com.vendra.backend.exception.ResourceNotFoundException;
import com.vendra.backend.repository.CategoryRepository;
import com.vendra.backend.repository.ListingImageRepository;
import com.vendra.backend.repository.ListingRepository;
import com.vendra.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ListingServiceTest {

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private ListingImageRepository listingImageRespository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ImageUploadService imageUploadService;

    @InjectMocks
    private ListingService listingService;

    @Test
    void getListingsById_shouldThrowNotFoundException_whenListingDoesNotExist() {
        when(listingRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class, () -> listingService.getListingById(999L, null)
        );
        assertEquals("Listing not found with id: 999", ex.getMessage());
    }

    @Test
    void deleteListing_shouldThrowAccessDeniedException_whenUserIsNotOwner() {
        User owner=User.builder().id(1L).username("faruk").build();
        Listing listing=Listing.builder().id(10L).user(owner).build();

        when(listingRepository.findById(10L)).thenReturn(Optional.of(listing));


        AccessDeniedException ex = assertThrows(
                AccessDeniedException.class, () -> listingService.deleteListing(10L, "john")
        );
        assertEquals("You are not authorized to delete this listing.", ex.getMessage());

        verify(listingRepository, never()).delete(any());
        verify(imageUploadService, never()).deleteImage(anyString(), anyLong(), anyBoolean());
    }

    @Test
    void updateListing_shouldThrowAccessDeniedException_whenUserIsNotOwner() {
        User owner=User.builder().id(1L).username("faruk").build();
        Listing listing=Listing.builder().id(10L).user(owner).build();

        UpdateListingRequest request=new UpdateListingRequest(
                "Updated Title",
                "Updated Description",
                new BigDecimal("150.00"),
                Listing.ListingCondition.USED,
                Listing.ListingStatus.ACTIVE,
                "Sarajevo",
                "Bosnia and Herzegovina",
                1L,
                List.of()
        );

        when(listingRepository.findById(10L)).thenReturn(Optional.of(listing));


        AccessDeniedException ex= assertThrows(
                AccessDeniedException.class, () -> listingService.updateListing(10L, request, "john")
        );
        assertEquals("You are not authorized to update this listing.", ex.getMessage());

        verify(listingRepository, never()).save(any());
        verify(imageUploadService, never()).deleteImage(anyString(), anyLong(), anyBoolean());
    }

    @Test
    void deleteListing_shouldDeleteListingAndImages_whenUserIsOwner() {
        User owner=User.builder().id(1L).username("faruk").build();
        Listing listing=Listing.builder().id(10L).user(owner).build();

        when(listingRepository.findById(10L)).thenReturn(Optional.of(listing));
        when(listingImageRespository.findByListing_IdOrderBySortOrderAsc(10L)).thenReturn(List.of());

        listingService.deleteListing(10L, "faruk");

        ListingImage image = new ListingImage();
        image.setImageUrl("https://example.com/listings/1/test.jpg");
        verify(listingRepository, times(1)).delete(listing);
    }

}
