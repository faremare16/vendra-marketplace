import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';
import { environment } from '../../environments/environment';

@Injectable({
    providedIn: 'root'
})
export class UploadService {
    private http=inject(HttpClient);
    private apiUrl=`${environment.apiUrl}/upload/image`;

    uploadImage(file: File, folder: 'avatar' | 'listing'): Observable<{ url: string }> {
        const formData = new FormData();
        formData.append('file', file);

        return this.http.post<{ url: string }>(`${this.apiUrl}?folder=${folder}`, formData);
    }
}
