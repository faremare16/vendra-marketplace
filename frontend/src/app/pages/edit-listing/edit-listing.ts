import { CommonModule } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { UploadService } from '../../services/upload';
import { ListingService } from '../../services/listing';
import { CategoryService } from '../../services/category';
import { LocationService, Country, City } from '../../services/location';
import { CategoryResponse } from '../../models/category.model';
import { ListingCondition, ListingStatus } from '../../models/listing.model';
import { finalize } from 'rxjs';

@Component({
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  selector: 'app-edit-listing',
  styleUrl: './edit-listing.css',
  templateUrl: './edit-listing.html',
})
export class EditListing implements OnInit {
  private fb=inject(FormBuilder);
  private router=inject(Router);
  private route=inject(ActivatedRoute);
  private listingService=inject(ListingService);
  private categoryService=inject(CategoryService);
  private locationService=inject(LocationService);
  private uploadService=inject(UploadService);

  listingId = 0;
  categories = signal<CategoryResponse[]>([]);
  loading = signal(true);
  submitting = signal(false);
  error = signal<string | null>(null);

  countries = signal<Country[]>([]);
  availableCities = signal<City[]>([]);
  countrySearch = signal('');
  citySearch = signal('');
  showCountryDropdown = signal(false);
  showCityDropdown = signal(false);

  uploadingImage = signal(false);
  pendingUploads = signal(0);
  imageUrls=signal<string[]>([]);
  uploadError = signal<string | null>(null);

  selectedParentCategoryId = signal<number | null>(null);
  selectedSubcategoryId = signal<number | null>(null);

  selectedParentCategory = computed(() =>
    this.categories().find((c) => c.id === this.selectedParentCategoryId()) ?? null
  );

  availableSubcategories = computed(() =>
    this.selectedParentCategory()?.subcategories ?? []
  );

  form=this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.minLength(3)]],
    description: [''],
    price: [0, [Validators.required, Validators.max(99999999.99), Validators.min(1)]],
    condition: ['USED' as ListingCondition, Validators.required],
    status: ['ACTIVE' as ListingStatus, Validators.required],
    city: ['', Validators.required],
    country: ['Bosnia and Herzegovina', Validators.required],
    categoryId: [0, [Validators.required, Validators.min(1)]],
  });

  ngOnInit(): void {
    const idParam=this.route.snapshot.paramMap.get('id');
    const id=Number(idParam);

    if(!idParam || Number.isNaN(id)){
      this.error.set('Invalid listing ID.');
      this.loading.set(false);
      return;
    }

    this.listingId=id;

    this.form.controls.country.valueChanges.subscribe((selectedCountry) => {
      this.updateCities(selectedCountry);
    });

    this.loadCategories();
    
    this.locationService.getCountries().subscribe({
      next: (data)=>{
        this.countries.set(data);
        this.loadListing(id);
        this.countrySearch.set(this.form.controls.country.value);
      },
      error:(err) =>{
        console.error('Failed to load countries', err);
        this.loadListing(id);
      }
    });
  }

  onParentCategoryChange(event: Event): void {
    const id = Number((event.target as HTMLSelectElement).value);
    const parent = this.categories().find((c) => c.id === id);
    if (parent) {
      this.selectParentCategory(parent);
    }
  }

  selectParentCategory(category: CategoryResponse): void {
    this.selectedParentCategoryId.set(category.id);
    this.selectedSubcategoryId.set(null);
    this.form.patchValue({ categoryId: category.id });
  }

  selectSubcategory(sub: CategoryResponse): void {
    this.selectedSubcategoryId.set(sub.id);
    this.form.patchValue({ categoryId: sub.id });
  }

  private syncSelectedCategoryFromForm(): void{
    const cats=this.categories();
    if(cats.length===0) return;

    const currentId=Number(this.form.controls.categoryId.value);
    if(currentId){
      const directParent=cats.find(c=>c.id===currentId);
      if(directParent){
        this.selectedParentCategoryId.set(directParent.id);
        this.selectedSubcategoryId.set(null);
        return;
      }

      for(const parent of cats){
        const subMatch = parent.subcategories?.find((s) => s.id === currentId);
        if(subMatch){
          this.selectedParentCategoryId.set(parent.id);
          this.selectedSubcategoryId.set(subMatch.id);
          return;
        }
      }

      if(this.selectedParentCategoryId()===null && this.selectedSubcategoryId()===null){
        this.selectedParentCategoryId.set(cats[0].id);
        this.selectedSubcategoryId.set(null);
      }
    }

    const directParent=cats.find(c=>c.id===currentId);
    if(directParent){
      this.selectedParentCategoryId.set(directParent.id);
      this.selectedSubcategoryId.set(null);
      return;
    }

    for(const parent of cats){
      const subMatch = parent.subcategories?.find((s) => s.id === currentId);
      if(subMatch){
        this.selectedParentCategoryId.set(parent.id);
        this.selectedSubcategoryId.set(subMatch.id);
        return;
      }
    }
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

  private loadCategories(): void{
    this.categoryService.getAll().subscribe({
      next: (categories) => {
        this.categories.set(categories);
      },
      error: (error) => {
        console.error('Error loading categories:', error);
        this.error.set('Error loading categories.');
      }
    });
  }

  private loadListing(id: number): void {
    this.loading.set(true);
    this.listingService.getById(id).subscribe({
      next: (data) => {
        const country=data.country || 'Bosnia and Herzegovina';
        this.updateCities(country, data.city);

        this.form.patchValue(
          {
            title: data.title,
            description: data.description ?? '',
            price: data.price,
            condition: data.condition,
            status: data.status,
            country,
            city: data.city,
            categoryId: data.categoryId,
          },
          { emitEvent: false }
        );

        this.imageUrls.set(data.images?.map((img) => img.imageUrl) ?? []);
        this.loading.set(false);
      },
      error: (error) => {
        console.error('Error loading listing:', error);
        this.error.set('Error loading listing.');
        this.loading.set(false);
      }
    });
  }

  onListingImageSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const files = input.files;
    if (!files || files.length === 0) return;

    this.uploadError.set(null);
    const fileList=Array.from(files);
    this.pendingUploads.update((count) => count + fileList.length);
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
          this.imageUrls.update((urls) => [...urls, res.url]);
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
    this.imageUrls.update((urls) => urls.filter((_, imageIndex) => imageIndex !== index));
  }

  private updateCities(countryName: string, keepCity?: string | null): void {
    const match = this.countries().find((c) => c.name === countryName);
    if (!match) {
      this.availableCities.set([]);
      this.form.patchValue({ city: '' }, { emitEvent: false });
      return;
    }

    this.locationService.getCitiesByCountry(match.id).subscribe({
      next: (cities) => {
        this.availableCities.set(cities);
        const targetCity = keepCity ?? this.form.controls.city.value;
        if (cities.length > 0 && !cities.some((city) => city.name === targetCity)) {
          this.form.patchValue({ city: cities[0].name }, { emitEvent: false });
        } else if (cities.length === 0) {
          this.form.patchValue({ city: '' }, { emitEvent: false });
        }
      },
      error: (err) => console.error('Failed to load cities', err)
    });
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.error.set(null);

    const payload = this.form.getRawValue();

    this.listingService.update(this.listingId, {
      ...payload,
      categoryId: Number(payload.categoryId),
      price: Number(payload.price),
      imageUrls: this.imageUrls(),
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
