import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';
import { City, Country, ICity, ICountry } from 'country-state-city';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-register',
  styleUrl: './register.css',
  templateUrl: './register.html',
})
export class Register implements OnInit {
  private fb=inject(FormBuilder);
  private authService=inject(AuthService);
  private router=inject(Router);

  loading=signal(false);
  error=signal<string | null>(null);

  countries: ICountry[] = Country.getAllCountries();
  availableCities=signal<ICity[]>([]);

  form=this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    firstName: [''],
    lastName: [''],
    city: [''],
    country: ['Bosnia and Herzegovina']
  })

  ngOnInit(): void {
    this.updateCities('Bosnia and Herzegovina');

    this.form.controls.country.valueChanges.subscribe((selectedCountry) => {
      this.updateCities(selectedCountry);
    });
  }

  private updateCities(countryName: string): void {
    const match = this.countries.find((c) => c.name === countryName);
    const cities = match ? City.getCitiesOfCountry(match.isoCode) ?? [] : [];
    this.availableCities.set(cities);

    const currentCity = this.form.controls.city.value;
    if (cities.length > 0 && !cities.some((city) => city.name === currentCity)) {
      this.form.patchValue({ city: cities[0].name });
    } else if (cities.length === 0) {
      this.form.patchValue({ city: '' });
    }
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
