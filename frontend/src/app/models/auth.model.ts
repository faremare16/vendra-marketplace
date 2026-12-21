import { UserResponse } from "./user.model";

export interface LoginRequest{
    identifier: string;
    password: string;
}

export interface RegisterRequest{
    username: string;
    email: string;
    password: string;
    firstName?: string;
    lastName?: string;
    phoneNumber?: string;
    city?: string;
    country?: string;
    imageUrl?: string;
}

export interface AuthResponse{
    token: string;
    tokenType: string;
    user: UserResponse;
}