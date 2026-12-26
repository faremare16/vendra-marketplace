import { CommonModule } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { UserResponse } from '../../models/user.model';
import { ListingSummaryResponse } from '../../models/listing.model';
import { AuthService } from '../../services/auth';
import { UserService } from '../../services/user';
import { ListingService } from '../../services/listing';

@Component({
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  selector: 'app-profile',
  styleUrl: './profile.css',
  templateUrl: './profile.html',
})
export class Profile implements OnInit {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private userService = inject(UserService);
  private listingService = inject(ListingService);
  private router = inject(Router);

  user = signal<UserResponse | null>(null);
  loading = signal(true);
  saving = signal(false);
  success = signal<string | null>(null);
  error = signal<string | null>(null);
  listings = signal<ListingSummaryResponse[]>([]);
  loadingListings = signal(true);

  form = this.fb.nonNullable.group({
    username: [''],
    email: [''],
    firstName: [''],
    lastName: [''],
    city: [''],
    country: [''],
    avatarUrl: [''],
  });

  ngOnInit(): void {
    this.loadProfile();
  }

  private loadProfile(): void {
    this.loading.set(true);
    this.error.set(null);

    this.userService.getMe().subscribe({
      next: (data) => {
        this.user.set(data);
        this.form.patchValue({
          username: data.username ?? '',
          email: data.email ?? '',
          firstName: data.firstName ?? '',
          lastName: data.lastName ?? '',
          city: data.city ?? '',
          country: data.country ?? '',
          avatarUrl: data.avatarUrl ?? ''
        });
        this.loading.set(false);
        this.loadMyListings(data.id);
      },
      error: (err) => {
        this.error.set(err.error?.message ?? 'An error occurred while loading the profile.');
        this.loading.set(false);
      },
    });
  }

  private loadMyListings(userId: number): void {
    this.loadingListings.set(true);
    this.listingService.getByUser(userId).subscribe({
      next: (page) => {
        this.listings.set(page.content);
        this.loadingListings.set(false);
      },
      error: (err) => {
        this.error.set(err.error?.message ?? 'An error occurred while loading your listings.');
        this.loadingListings.set(false);
      },
    });
  }

  onSave(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const current = this.user();
    if (!current) {
      this.error.set('User data is not loaded yet.');
      return;
    }

    this.saving.set(true);
    this.error.set(null);
    this.success.set(null);

    this.userService.update(current.id, this.form.getRawValue()).subscribe({
      next: (data) => {
        this.user.set(data);
        localStorage.setItem('vendra_user', JSON.stringify(data));
        if(data.token){
          localStorage.setItem('vendra_token', data.token);
        }
        this.authService.currentUser.set(data);
        this.success.set('Profile updated successfully.');
        this.saving.set(false);
      },
      error: (err) => {
        this.error.set(err.error?.message ?? 'An error occurred while updating the profile.');
        this.saving.set(false);
      },
    });
  }


  logout(): void {
    this.authService.logout();
    this.router.navigate(['/']);
  }
}
