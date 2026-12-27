import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { Register } from './pages/register/register';
import { Login } from './pages/login/login';
import { ListingDetails } from './pages/listing-details/listing-details';
import { Profile } from './pages/profile/profile';
import { CreateListing } from './pages/create-listing/create-listing';
import { authGuard } from './guards/auth-guard';
import { EditListing } from './pages/edit-listing/edit-listing';

export const routes: Routes = [
    { path: '', component: Home },
    { path: 'login', component: Login },
    { path: 'register', component: Register },
    { path: 'listings/new', component: CreateListing, canActivate: [authGuard] },
    { path: 'listings/:id', component: ListingDetails },
    { path: 'listings/:id/edit', component: EditListing, canActivate: [authGuard] },
    { path: 'profile', component: Profile, canActivate: [authGuard] }

];
