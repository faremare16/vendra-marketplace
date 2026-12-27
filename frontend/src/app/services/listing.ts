import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { CreateListingRequest, ListingDetailResponse, ListingImageResponse, ListingSummaryResponse, PageResponse, UpdateListingRequest } from '../models/listing.model';
import { Observable } from 'rxjs';

@Injectable({
    providedIn:'root'
})
export class ListingService {
    private http=inject(HttpClient);
    private apiUrl = `${environment.apiUrl}/listings`;

    getActiveListing(page=0, size=20): Observable<PageResponse<ListingSummaryResponse>> {
        const params=new HttpParams().set('page', page).set('size', size);
        return this.http.get<PageResponse<ListingSummaryResponse>>(this.apiUrl, { params });
    }

    getByCategory(categoryId: number, page=0, size=20): Observable<PageResponse<ListingSummaryResponse>> {
        const params=new HttpParams().set('page', page).set('size', size);
        return this.http.get<PageResponse<ListingSummaryResponse>>(`${this.apiUrl}/category/${categoryId}`, { params });
    }

    getByUser(userId: number, page=0, size=20): Observable<PageResponse<ListingSummaryResponse>> {
        const params=new HttpParams().set('page', page).set('size', size);
        return this.http.get<PageResponse<ListingSummaryResponse>>(`${this.apiUrl}/user/${userId}`, { params });
    }

    getById(id: number): Observable<ListingDetailResponse> {
        return this.http.get<ListingDetailResponse>(`${this.apiUrl}/${id}`);
    }

    searchListings(query: string, categoryId: number | null=null, page=0, size=20): Observable<PageResponse<ListingSummaryResponse>> {
        let params=new HttpParams().set('page', page).set('size', size);

        const trimmed=query.trim();
        if(trimmed){
            params=params.set('query', trimmed);
        }
        if(categoryId!==null){
            params=params.set('categoryId', categoryId);
        }

        return this.http.get<PageResponse<ListingSummaryResponse>>(
            `${this.apiUrl}/search`,
            { params }
        )
    }

    create(request: CreateListingRequest): Observable<ListingDetailResponse> {
        return this.http.post<ListingDetailResponse>(this.apiUrl, request);
    }

    update(id: number, request: UpdateListingRequest): Observable<ListingDetailResponse> {
        return this.http.put<ListingDetailResponse>(`${this.apiUrl}/${id}`, request);
    }

    delete(id: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${id}`);
    }

    addImage(listingId: number, imageUrl: string, isPrimary: boolean): Observable<ListingImageResponse>{
        const params=new HttpParams().set('imageUrl', imageUrl).set('isPrimary', isPrimary.toString());
        return this.http.post<ListingImageResponse>(`${this.apiUrl}/${listingId}/images`, null, { params });
    }

    deleteImage(listingId: number, imageId: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${listingId}/images/${imageId}`);
    }
}
