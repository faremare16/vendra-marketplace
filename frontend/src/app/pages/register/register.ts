import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';
import { LocationService, Country, City } from '../../services/location';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-register',
  styleUrl: './register.css',
  templateUrl: './register.html',
})
export class Register implements OnInit {
  private fb=inject(FormBuilder);
  private authService=inject(AuthService);
  private locationService=inject(LocationService);
  private router=inject(Router);

  loading=signal(false);
  error=signal<string | null>(null);

  countries = signal<Country[]>([]);
  availableCities = signal<City[]>([]);
  countrySearch = signal('');
  citySearch = signal('');
  showCountryDropdown = signal(false);
  showCityDropdown = signal(false);

  form=this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    phoneNumber: [''],
    firstName: [''],
    lastName: [''],
    city: [''],
    country: ['Bosnia and Herzegovina']
  })

  ngOnInit(): void {
    this.locationService.getCountries().subscribe({
      next: (data)=>{
        this.countries.set(data);
        this.updateCities(this.form.controls.country.value);
        this.countrySearch.set(this.form.controls.country.value);
      },
      error:(err) => console.error('Failed to load countries', err),
    });
    this.form.controls.country.valueChanges.subscribe((selectedCountry) => {
      this.updateCities(selectedCountry);
    });
  }

  private updateCities(countryName: string): void {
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

  filteredCountries=computed(()=>{
    const q=this.countrySearch().trim().toLowerCase();
    return q
      ? this.countries().filter(c=>c.name.toLowerCase().includes(q))
      : this.countries();
  })

  filteredCities=computed(()=>{
    const q=this.citySearch().trim().toLowerCase();
    return q
      ? this.availableCities().filter(c=>c.name.toLowerCase().includes(q))
      : this.availableCities();
  })

  selectCountry(country: Country): void{
    this.form.patchValue({ country: country.name, city: '' });
    this.countrySearch.set(country.name);
    this.citySearch.set('');
    this.showCountryDropdown.set(false);
    this.updateCities(country.name);
  }

  selectCity(city: City): void{
    this.form.patchValue({ city: city.name });
    this.citySearch.set(city.name);
    this.showCityDropdown.set(false);
  }

  onSubmit(): void{
    if(this.form.invalid){
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.error.set(null);

    this.authService.register(this.form.getRawValue()).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/']);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        this.error.set(err.error?.message ?? 'An error occurred while registering.');
      }
    });
  }
}
