package com.vendra.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "listing_images")
public class ListingImage {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Column(name="id", nullable = false)
    private Long id;

    @Column(name="image_url", nullable = false)
    private String imageUrl;

    @Builder.Default
    @Column(name="is_primary", nullable = false)
    private boolean isPrimary=true;

    @Builder.Default
    @Column(name="sort_order", nullable = false)
    private int sortOrder=0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;
}
