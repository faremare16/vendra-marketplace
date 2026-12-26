import { CommonModule } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CategoryService } from '../../services/category';
import { ListingService } from '../../services/listing';
import { CategoryResponse } from '../../models/category.model';

@Component({
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  selector: 'app-create-listing',
  styleUrl: './create-listing.css',
  templateUrl: './create-listing.html',
})
export class CreateListing implements OnInit {
  private fb=inject(FormBuilder);
  private categoryService=inject(CategoryService);
  private listingService=inject(ListingService);
  private router=inject(Router);

  categories=signal<CategoryResponse[]>([]);
  loadingCategories=signal(true);
  submitting=signal(false);
  error=signal<string | null>(null);

  form=this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.minLength(3)]],
    description: [''],
    price: [0, [Validators.required, Validators.min(1)]],
    condition: ['USED' as 'NEW' | 'USED' | 'REFURBISHED', Validators.required],
    city: ['', Validators.required],
    country: ['Bosnia and Herzegovina', Validators.required],
    categoryId: [0, [Validators.required, Validators.min(1)]],
    imageUrl: [''],
  })

  ngOnInit(): void{
    this.categoryService.getAll().subscribe({
      next: (data) => {
        this.categories.set(data);
        if(data.length > 0) {
          this.form.patchValue({ categoryId: data[0].id });
        }
        this.loadingCategories.set(false);
      },
      error: (err) => {
        this.error.set(err.error?.message || 'Failed to load categories');
        this.loadingCategories.set(false);
      }
    });
  }

  onSubmit(): void{
    if(this.form.invalid){
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.error.set(null);

    const { imageUrl, ...payload }=this.form.getRawValue();

    this.listingService.create({
      ...payload,
      categoryId: Number(payload.categoryId),
      price: Number(payload.price),
    }).subscribe({
      next: (created)=>{
        const trimmedImage=imageUrl.trim();
        if(trimmedImage){
          this.listingService.addImage(created.id, trimmedImage, true).subscribe({
            next: () => this.router.navigate(['/listings', created.id]),
            error: () => this.router.navigate(['/listings', created.id]),
          });
        }else{
          this.router.navigate(['/listings', created.id]);
        }
      },
      error: (err) => {
        this.error.set(err.error?.message || 'Failed to create listing');
        this.submitting.set(false);
      }
    })
  }
}
