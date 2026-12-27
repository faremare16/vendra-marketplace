import { ChangeDetectorRef, Component, inject, OnInit, signal } from '@angular/core';
import { ListingCard } from '../../components/listing-card/listing-card';
import { CommonModule } from '@angular/common';
import { ListingService } from '../../services/listing';
import { ListingSummaryResponse } from '../../models/listing.model';
import { CategoryService } from '../../services/category';
import { CategoryResponse } from '../../models/category.model';

@Component({
  imports: [ListingCard, CommonModule],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home implements OnInit{
  private listingService=inject(ListingService);
  private categoryService=inject(CategoryService);
  private cdr=inject(ChangeDetectorRef);

  listings=signal<ListingSummaryResponse[]>([]);
  categories=signal<CategoryResponse[]>([]);
  selectedCategoryId=signal<number | null>(null);
  loading=signal<boolean>(true);
  error=signal<string | null>(null);

  ngOnInit(): void{
    this.loadCategories();
    this.loadListings();
  }

  selectCategory(categoryId: number | null): void{
    this.selectedCategoryId.set(categoryId);
    this.loadListings(categoryId);
  }

  private loadCategories(categoryId: number | null=null): void{

    this.loading.set(true);
    this.error.set(null);
    
    const request$=categoryId===null ? this.categoryService.getAll() : this.categoryService.getByParentId(categoryId);

    request$.subscribe({
      next: (categories) => {
        this.categories.set(categories);
        this.loading.set(false);
        this.cdr.detectChanges();
      },
      error: (err) => {
        err?.error?.message || 'Error while loading categories';
        this.error.set(err?.error?.message || 'Error while loading categories');
        this.loading.set(false);
        this.cdr.detectChanges();
      }
    });
  }

  private loadListings(categoryId: number | null=null): void{
    this.loading.set(true);
    this.listingService.getActiveListing(0, 20).subscribe({
      next: (page) => {
        this.listings.set(page.content);
        this.loading.set(false);
        this.cdr.detectChanges();
      },
      error: () => {
        this.error.set('Not possible to load listings');
        this.loading.set(false);
        this.cdr.detectChanges();
      }
    });
  }


}
