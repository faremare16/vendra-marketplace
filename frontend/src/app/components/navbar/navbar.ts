import { CommonModule } from '@angular/common';
import { Component, ElementRef, HostListener, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  imports: [RouterLink, CommonModule],
  selector: 'app-navbar',
  styleUrl: './navbar.css',
  templateUrl: './navbar.html',
})
export class Navbar {
  authService=inject(AuthService);
  private router=inject(Router);
  private el=inject(ElementRef);

  searchQuery=signal('');
  menuOpen=signal(false);
  searching=signal(false);

  onSearch(value?: string): void{
    const q=(value ?? this.searchQuery()).trim();
    this.searchQuery.set(q);

    this.searching.set(true);
    this.router.
      navigate(['/'], {
        queryParams: {q: q || null},
        queryParamsHandling: 'merge'
    })
    .finally(()=>{
      setTimeout(()=>{
        this.searching.set(false);
      }, 500);
    });
  }

  toggleMenu(event?: MouseEvent): void{
    event?.preventDefault();
    event?.stopPropagation();
    this.menuOpen.update(v=>!v);
  }

  onAvatarRightClick(event: MouseEvent): void{
    event.preventDefault();
    event.stopPropagation();
    this.menuOpen.update(v=>!v);
  }

  closeMenu(): void{
    this.menuOpen.set(false);
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent): void{
    if (!this.el.nativeElement.contains(event.target)) {
      this.menuOpen.set(false);
    }
  }

  logout(): void{
    this.menuOpen.set(false);
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
