import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  imports: [ReactiveFormsModule, RouterLink, CommonModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  loading = signal(false);
  error = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    identifier: ['', Validators.required],
    password: ['', Validators.required]
  });

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.error.set(null);

    this.authService.login(this.form.getRawValue()).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/']);
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.loading.set(false);

        if (err.status === 0) {
          this.error.set('Cannot reach the server. Please try again later.');
          return;
        }

        if (err.error?.fields) {
          const firstFieldError = Object.values(err.error.fields)[0] as string;
          this.error.set(firstFieldError || err.error.message);
          return;
        }

        this.error.set(err.error?.message || 'Something went wrong. Please try again.');
        this.cdr.detectChanges();
      }
    });
  }
}
