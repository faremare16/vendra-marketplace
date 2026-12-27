import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { ChangeDetectorRef, Component, computed, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';
import { ListingService } from '../../services/listing';
import { ListingDetailResponse } from '../../models/listing.model';

@Component({
  imports: [RouterLink, CurrencyPipe, DatePipe, CommonModule],
  selector: 'app-listing-details',
  styleUrl: './listing-details.css',
  templateUrl: './listing-details.html',
})
export class ListingDetails implements OnInit{
  private route=inject(ActivatedRoute);
  private router=inject(Router);
  private authService=inject(AuthService);
  private listingService=inject(ListingService);
  private cdr=inject(ChangeDetectorRef);

  listing=signal<ListingDetailResponse | null>(null);
  selectedImage=signal<string | null>(null);
  loading=signal(false);
  deleting=signal(false);
  error=signal<string | null>(null);

  activeImageIndex=signal(0);

  isOwner=computed(() => {
    const currentUser=this.authService.currentUser();
    const currentListing=this.listing();
    
    if (!currentUser || !currentListing) {
      return false;
    }

    return currentUser.id === currentListing.sellerId;
  });

  ngOnInit(): void{
    const idParam=this.route.snapshot.paramMap.get('id');
    const id=Number(idParam);

    if(!idParam || Number.isNaN(id)){
      this.error.set('Invalid listing ID');
      this.loading.set(false);
      return;
    }

    this.loadListing(id);
  }

  private loadListing(id: number): void{
    this.loading.set(true);
    this.listingService.getById(id).subscribe({
      next: (data) => {
        this.listing.set(data);
        const primary=data.images?.find((img) => img.isPrimary) ?? data.images?.[0];
        this.selectedImage.set(primary?.imageUrl || null);
        this.loading.set(false);
      },
      error: (err)=>{
        this.loading.set(false);
        this.error.set(err.error?.message || 'Failed to load listing');
      }
    });
  }
  
  selectImage(url: string): void{
    this.selectedImage.set(url);
    this.activeImageIndex.set(this.listing()?.images?.findIndex((img) => img.imageUrl === url) ?? 0);
  }

  prevImage(total: number): void{
    this.activeImageIndex.update((index) => (index - 1 + total) % total);
  }

  nextImage(total: number): void{
    this.activeImageIndex.update((index) => (index + 1) % total);
  }

  deleteListing(): void{
    const current=this.listing();
    if(!current) return;

    const confirmed=confirm('Are you sure you want to delete this listing?');
    if(!confirmed) return;

    this.deleting.set(true);
    this.listingService.delete(current.id).subscribe({
      next: () => {
        this.deleting.set(false);
        this.router.navigate(['/']);
      },
      error: (err) => {
        this.deleting.set(false);
        this.error.set(err.error?.message || 'Failed to delete listing');
      }
    });
  }

}