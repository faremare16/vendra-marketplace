import { HttpClient } from "@angular/common/http";
import { inject, Injectable, signal } from "@angular/core";
import { UserResponse } from "../models/user.model";
import { AuthResponse, LoginRequest, RegisterRequest } from "../models/auth.model";
import { Observable, tap } from "rxjs";
import { environment } from "../../environments/environment";

const TOKEN_KEY='vendra_token';
const USER_KEY='vendra_user';

@Injectable({
    providedIn:'root'
})
export class AuthService {
    private http=inject(HttpClient);
    private apiUrl=`${environment.apiUrl}/auth`;

    currentUser=signal<UserResponse | null>(this.loadStoredUser());

    login(request: LoginRequest): Observable<AuthResponse> {
        return this.http.post<AuthResponse>(`${this.apiUrl}/login`, request).pipe(
            tap(res=>this.saveAuth(res))
        );
    }

    register(request: RegisterRequest): Observable<AuthResponse> {
        return this.http.post<AuthResponse>(`${this.apiUrl}/register`, request).pipe(
            tap(res=>this.saveAuth(res))
        );
    }

    logout(): void{
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
        this.currentUser.set(null);
    }

    getToken(): string | null{
        return localStorage.getItem(TOKEN_KEY);
    }

    isLoggedIn(): boolean{
        return !!this.getToken();
    }

    private saveAuth(res: AuthResponse): void {
        localStorage.setItem(TOKEN_KEY, res.token);
        localStorage.setItem(USER_KEY, JSON.stringify(res.user));
        this.currentUser.set(res.user);
    }

    private loadStoredUser(): UserResponse | null {
        const user = localStorage.getItem(USER_KEY);
        return user ? JSON.parse(user) : null;
    }
}
