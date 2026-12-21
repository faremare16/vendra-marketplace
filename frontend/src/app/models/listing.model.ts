export type ListingCondition='NEW' | 'USED' | 'REFURBISHED';
export type ListingStatus='ACTIVE' | 'INACTIVE' | 'SOLD';

export interface ListingImageResponse{
    id: number;
    imageUrl: string;
    isPrimary: boolean;
    sortOrder: number;
}

export interface ListingSummaryResponse{
    id: number;
    title: string;
    description: string | null;
    price: number;
    city: string;
    country: string;
    condition: ListingCondition;
    status: ListingStatus;
    categoryName: string;
    primaryImageUrl: string | null;
    createdAt: string;
}

export interface ListingDetailResponse{
    id: number;
    title: string;
    description: string | null;
    price: number;
    city: string;
    country: string;
    condition: ListingCondition;
    status: ListingStatus;
    categoryId: number;
    categoryName: string;
    categorySlug: string;
    sellerId: number;
    sellerUsername: string;
    primaryImageUrl: string | null;
    images: ListingImageResponse[];
    createdAt: string;
    updatedAt: string;
}

export interface CreateListingRequest{
    title: string;
    description?: string;
    price: number;
    condition: ListingCondition;
    city: string;
    country: string;
    categoryId: number;
    imageUrls?: string[];
}

export interface UpdateListingRequest extends CreateListingRequest {
    status: ListingStatus;
}

export interface PageResponse<T> {
    content: T[];
    totalElements: number;
    totalPages: number;
    size: number;
    number: number;
}