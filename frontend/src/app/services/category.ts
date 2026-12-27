import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';
import { CategoryResponse } from '../models/category.model';

@Injectable({
    providedIn: 'root'
})
export class CategoryService {
    private http=inject(HttpClient);
    private apiUrl=`${environment.apiUrl}/categories`;

    getAll(): Observable<CategoryResponse[]>{
        return this.http.get<CategoryResponse[]>(this.apiUrl);
    }

    getById(id: number): Observable<CategoryResponse>{
        return this.http.get<CategoryResponse>(`${this.apiUrl}/${id}`);
    }

    getByParentId(parentId: number): Observable<CategoryResponse[]>{
        return this.http.get<CategoryResponse[]>(`${this.apiUrl}/parent/${parentId}`);
    }

    getBySlug(slug: string): Observable<CategoryResponse>{
        return this.http.get<CategoryResponse>(`${this.apiUrl}/slug/${slug}`);
    }

}