import { CommonModule } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CategoryService } from '../../services/category';
import { ListingService } from '../../services/listing';
import { CategoryResponse } from '../../models/category.model';
import { LocationService, Country, City } from '../../services/location';
import { UploadService } from '../../services/upload';
import { finalize } from 'rxjs';

@Component({
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  selector: 'app-create-listing',
  styleUrl: './create-listing.css',
  templateUrl: './create-listing.html',
})
export class CreateListing implements OnInit {
  private fb = inject(FormBuilder);
  private categoryService = inject(CategoryService);
  private listingService = inject(ListingService);
  private locationService=inject(LocationService);
  private uploadService = inject(UploadService);
  private router = inject(Router);

  categories = signal<CategoryResponse[]>([]);
  loadingCategories = signal(true);
  submitting = signal(false);
  error = signal<string | null>(null);

  countries=signal<Country[]>([]);
  availableCities = signal<City[]>([]);
  countrySearch = signal('');
  citySearch = signal('');
  showCountryDropdown = signal(false);
  showCityDropdown = signal(false);

  uploadingImage = signal(false);
  pendingUploads=signal(0);
  uploadingImageUrls=signal<string[]>([]);
  uploadError = signal('');

  selectedParentCategoryId=signal<number | null>(null);
  selectedSubcategoryId=signal<number | null>(null);

  selectedParentCategory=computed(()=>{
    const parentId=this.selectedParentCategoryId();
    return this.categories().find(c=>c.id===parentId) || null;
  })

  selectedSubCategory=computed(()=>{
    const subId=this.selectedSubcategoryId();
    return this.selectedParentCategory()?.subcategories.find(sc=>sc.id===subId) || null;
  })

  availableSubcategories=computed(()=>{
    const parent=this.selectedParentCategory();
    return parent ? parent.subcategories : [];
  })

  form = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.minLength(3)]],
    description: [''],
    price: [0, [Validators.required, Validators.max(99999999.99), Validators.min(1)]],
    condition: ['USED' as 'NEW' | 'USED' | 'REFURBISHED', Validators.required],
    city: ['', Validators.required],
    country: ['Bosnia and Herzegovina', Validators.required],
    categoryId: [0, [Validators.required, Validators.min(1)]]
  })

  ngOnInit(): void {
    this.categoryService.getAll().subscribe({
      next: (data) => {
        this.categories.set(data);
        if (data.length > 0) {
          this.selectParentCategory(data[0]);
        }
        this.loadingCategories.set(false);
        this.countrySearch.set(this.form.controls.country.value);
      },
      error: (err) => {
        this.error.set(err.error?.message || 'Failed to load categories');
        this.loadingCategories.set(false);
      }
    });

    this.locationService.getCountries().subscribe({
      next: (data)=>{
        this.countries.set(data);
        this.updateCities(this.form.controls.country.value);
      },
      error:(err) => console.error('Failed to load countries', err),
    });

    this.form.controls.country.valueChanges.subscribe((selectedCountry) => {
      this.updateCities(selectedCountry);
    });
  }

  onListingImageSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const files = input.files;
    if (!files || files.length === 0) return;

    this.uploadError.set('');
    const fileList=Array.from(files);
    this.pendingUploads.set(fileList.length);
    this.uploadingImage.set(true);

    for(const file of fileList) {
      this.uploadService.uploadImage(file, 'listing').pipe(
        finalize(() => {
          const remaining = Math.max(0, this.pendingUploads() - 1);
          this.pendingUploads.set(remaining);
          if (remaining === 0) {
            this.uploadingImage.set(false);
          }
        })
      ).subscribe({
        next: (res) => {
          this.uploadingImageUrls.update((urls) => [...urls, res.url]);
        },
        error: (err) => {
          this.uploadError.set('Failed to upload image.');
          console.error(err);
        }
      });
    }
    input.value='';
  }

  removeImage(index: number){
    this.uploadingImageUrls.update((urls) => urls.filter((_, imageIndex) => imageIndex !== index));
  }

  private updateCities(countryName: string): void {
    const match = this.countries().find((c) => c.name === countryName);
    if(!match){
      this.availableCities.set([]);
      this.form.patchValue({ city: ''});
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

  onParentCategoryChange(event: Event): void {
    const id=Number((event.target as HTMLSelectElement).value);
    const parent=this.categories().find((c) => c.id === id);
    if(parent){
      this.selectedParentCategoryId.set(parent.id);
    }
  }

  selectParentCategory(category: CategoryResponse): void {
    this.selectedParentCategoryId.set(category.id);
    this.selectedSubcategoryId.set(null);
    this.form.patchValue({ categoryId: category.id });
  }

  selectSubcategory(subcategory: CategoryResponse): void {
    this.selectedSubcategoryId.set(subcategory.id);
    this.form.patchValue({ categoryId: subcategory.id });
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.error.set(null);

    const payload = this.form.getRawValue();

    this.listingService.create({
      ...payload,
      categoryId: Number(payload.categoryId),
      price: Number(payload.price),
      imageUrls: this.uploadingImageUrls(),
    }).subscribe({
      next: (created) => {
        this.router.navigate(['/listings', created.id]);
      },
      error: (err) => {
        this.error.set(err.error?.message || 'Failed to create listing');
        this.submitting.set(false);
      }
    })
  }
}
