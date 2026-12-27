import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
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

  searchQuery=signal('');

  onSearch(value?: string): void{
    const q=(value ?? this.searchQuery()).trim();
    this.searchQuery.set(q);

    this.router.navigate(['/'], {
      queryParams: {q: q || null},
      queryParamsHandling: 'merge'
    });
  }

  logout(): void{
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
