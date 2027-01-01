import { ChangeDetectorRef, Component, inject, OnInit, signal } from '@angular/core';
import { ListingCard } from '../../components/listing-card/listing-card';
import { CommonModule } from '@angular/common';
import { ListingService } from '../../services/listing';
import { ListingSummaryResponse } from '../../models/listing.model';
import { CategoryService } from '../../services/category';
import { CategoryResponse } from '../../models/category.model';
import { ActivatedRoute } from '@angular/router';

@Component({
  imports: [ListingCard, CommonModule],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home implements OnInit{
  private listingService=inject(ListingService);
  private categoryService=inject(CategoryService);
  private route=inject(ActivatedRoute);
  private cdr=inject(ChangeDetectorRef);

  listings=signal<ListingSummaryResponse[]>([]);
  categories=signal<CategoryResponse[]>([]);
  searchQuery=signal('');
  selectedCategoryId=signal<number | null>(null);
  loading=signal<boolean>(true);
  error=signal<string | null>(null);
  showFilters=signal<boolean>(false);
  expandedCategoryId=signal<number | null>(null);
  subcategoriesMap=signal<Record<number, CategoryResponse[]>>({});

  ngOnInit(): void{
    this.loadCategories();

    this.route.queryParamMap.subscribe((params) =>{
      const q=params.get('q') ?? '';
      this.searchQuery.set(q);
      this.loadListings(this.selectedCategoryId(), q);
    });
  }

  selectCategory(categoryId: number | null): void{
    this.selectedCategoryId.set(categoryId);
    this.loadListings(categoryId,  this.searchQuery());
  }

  toggleFilters(): void{
    this.showFilters.update(v=>!v);
  }

  toggleCategory(category: CategoryResponse): void{
    const isExpanding=this.expandedCategoryId() !== category.id;

    // if u click already expanded category, collapse it
    this.expandedCategoryId.set(isExpanding ? category.id : null);

    this.selectCategory(category.id);

    if (isExpanding && !this.subcategoriesMap()[category.id]) {
      this.categoryService.getByParentId(category.id).subscribe({
        next: (subcategories) => {
          this.subcategoriesMap.update(map => ({...map, [category.id]: subcategories}));
          this.cdr.detectChanges();
        },
        error: () => {
          this.error.set('Error while loading subcategories');
          this.cdr.detectChanges();
        }
      });
    }
  }

  selectSubcategory(subId: number, event: Event): void{
    event.stopPropagation();
    this.selectCategory(subId);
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

  private loadListings(categoryId: number | null=null, query=''): void{
    this.loading.set(true);
    this.error.set(null);

    this.listingService.searchListings(query, categoryId, 0, 20).subscribe({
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
