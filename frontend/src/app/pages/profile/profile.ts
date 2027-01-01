import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { UserResponse } from '../../models/user.model';
import { ListingSummaryResponse } from '../../models/listing.model';
import { AuthService } from '../../services/auth';
import { UserService } from '../../services/user';
import { ListingService } from '../../services/listing';
import { LocationService, City, Country } from '../../services/location';
import { UploadService } from '../../services/upload';
import { firstValueFrom } from 'rxjs';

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
  private uploadService = inject(UploadService);
  private locationService = inject(LocationService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  user = signal<UserResponse | null>(null);
  loading = signal(true);
  saving = signal(false);
  success = signal<string | null>(null);
  error = signal<string | null>(null);
  listings = signal<ListingSummaryResponse[]>([]);
  loadingListings = signal(true);

  countries = signal<Country[]>([]);
  availableCities = signal<City[]>([]);
  countrySearch = signal('');
  citySearch = signal('');
  showCountryDropdown = signal(false);
  showCityDropdown = signal(false);

  uploadingAvatar = false;
  avatarPreview: string | null = null;
  uploadError = '';
  selectedAvatarFile: File | null = null;
  avatarPreviewUrl: string | null = null;

  form = this.fb.nonNullable.group({
    username: [''],
    email: [''],
    firstName: [''],
    lastName: [''],
    phoneNumber: [''],
    city: [''],
    country: ['Bosnia and Herzegovina'],
    avatarUrl: [''],
  });

  ngOnInit(): void {

    this.form.controls.country.valueChanges.subscribe((selectedCountry) => {
      this.updateCities(selectedCountry);
    });

    this.locationService.getCountries().subscribe({
      next: (data) => {
        this.countries.set(data);
        this.loadProfile();
        this.countrySearch.set(this.form.controls.country.value);
      },
      error: (err) => {
        console.error('Failed to load countries', err);
        this.loadProfile();
      }
    });
  }

  filteredCountries = computed(() => {
    const q = this.countrySearch().trim().toLowerCase();
    return q
      ? this.countries().filter(c => c.name.toLowerCase().includes(q))
      : this.countries();
  })

  filteredCities = computed(() => {
    const q = this.citySearch().trim().toLowerCase();
    return q
      ? this.availableCities().filter(c => c.name.toLowerCase().includes(q))
      : this.availableCities();
  })

  selectCountry(country: Country): void {
    this.form.patchValue({ country: country.name, city: '' });
    this.countrySearch.set(country.name);
    this.citySearch.set('');
    this.showCountryDropdown.set(false);
    this.updateCities(country.name);
  }

  selectCity(city: City): void {
    this.form.patchValue({ city: city.name });
    this.citySearch.set(city.name);
    this.showCityDropdown.set(false);
  }

  private updateCities(countryName: string, keepCity?: string | null): void {
    const match = this.countries().find((c) => c.name === countryName);
    if (!match) {
      this.availableCities.set([]);
      this.form.patchValue({ city: '' });
      return;
    }

    this.locationService.getCitiesByCountry(match.id).subscribe({
      next: (cities) => {
        this.availableCities.set(cities);
        const currentCity = this.form.controls.city.value;
        if (cities.length > 0 && !cities.some((city) => city.name === currentCity)) {
          this.form.patchValue({ city: cities[0].name });
        } else if (cities.length === 0) {
          this.form.patchValue({ city: '' });
        }
      },
      error: (err) => console.error('Failed to load cities', err)
    });
  }

  private loadProfile(): void {
    this.loading.set(true);
    this.error.set(null);

    this.userService.getMe().subscribe({
      next: (data) => {
        this.user.set(data);
        const userCountry = data.country || 'Bosnia and Herzegovina';
        this.updateCities(userCountry, data.city);

        this.form.patchValue(
          {
            username: data.username ?? '',
            email: data.email ?? '',
            firstName: data.firstName ?? '',
            lastName: data.lastName ?? '',
            phoneNumber: data.phoneNumber ?? '',
            country: userCountry,
            city: data.city ?? '',
            avatarUrl: data.avatarUrl ?? '',
          },
          { emitEvent: false }
        );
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

  onAvatarSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;
    this.uploadError = '';

    // fast local preview before upload finishess
    const reader = new FileReader();
    reader.onload = () => {
      this.avatarPreview = reader.result as string;
    };
    reader.readAsDataURL(file);

    this.uploadError = '';
    this.selectedAvatarFile = file;
    this.avatarPreviewUrl = URL.createObjectURL(file);
    this.form.markAsDirty();
    this.cdr.detectChanges();
  }

  async onSave(): Promise<void> {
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
    this.uploadError = '';

    try{
      if(this.selectedAvatarFile){
        this.uploadingAvatar = true;
        const uploadRes=await firstValueFrom(
          this.uploadService.uploadImage(this.selectedAvatarFile, 'avatar')
        );
        this.form.patchValue({ avatarUrl: uploadRes.url });
        this.selectedAvatarFile = null;
        this.uploadingAvatar = false;
      }
    

    const data=await firstValueFrom(
      this.userService.update(current.id, this.form.getRawValue())
    );

    this.user.set(data);
    localStorage.setItem('vendraUser', JSON.stringify(data));
    if(data.token){
      localStorage.setItem('vendraToken', data.token);
    }
    this.authService.currentUser.set(data);

    // clean local preview and reset form state
    this.avatarPreview=null;
    this.avatarPreviewUrl=null;
    this.form.markAsPristine();

    this.success.set('Profile updated successfully.');
  }catch(err: any){
    this.uploadingAvatar=false;
    this.error.set(err.error?.message ?? 'An error occurred while saving the profile.');
  }finally{
    this.saving.set(false);
    this.cdr.detectChanges();
  }
  }


  logout(): void {
    this.authService.logout();
    this.router.navigate(['/']);
  }
}
