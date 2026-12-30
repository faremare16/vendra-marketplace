import { inject, Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Country{
    id: number;
    name: string;
    code: string;
}

export interface City{
    id: number;
    name: string;
}

@Injectable({
    providedIn:'root'
})
export class LocationService {
    private readonly apiUrl=`${environment.apiUrl}/locations`;

    private http=inject(HttpClient);

    getCountries(): Observable<Country[]>{
        return this.http.get<Country[]>(`${this.apiUrl}/countries`)
    }

    getCitiesByCountry(countryId: number): Observable<City[]>{
        return this.http.get<City[]>(`${this.apiUrl}/countries/${countryId}/cities`);
    }
}
