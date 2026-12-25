export interface UserResponse{
    id: number;
    username: string;
    email: string;
    firstName: string | null;
    lastName: string | null;
    phoneNumber: string | null;
    city: string | null;
    country: string | null;
    avatarUrl: string | null;
    enabled: boolean;
    roles: string[];
    createdAt: string;
    token?: string;
}

export interface UserRequest{
    username?: string;
    email: string;
    firstName?: string | null;
    lastName?: string | null;
    phoneNumber?: string | null;
    city?: string | null;
    country?: string | null;
    avatarUrl?: string | null;
}