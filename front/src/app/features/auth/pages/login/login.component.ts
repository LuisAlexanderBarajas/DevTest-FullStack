import { Component, inject, signal } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  errorMessage = signal<string>('');
  errorTraceId = signal<string>('');

  loginForm: FormGroup = this.fb.group({
    username: ['', Validators.required],
    password: ['', Validators.required]
  });

  get f() { return this.loginForm.controls; }

  onSubmit() {
    this.errorMessage.set('');
    this.errorTraceId.set('');

    if (this.loginForm.valid) {
      this.authService.login(this.loginForm.value).subscribe({
        next: (res) => {
          localStorage.setItem('token', res.token);

          if (res.role === 'ROLE_ADMIN') {
            this.router.navigate(['/dashboard']);
          } else {
            this.router.navigate(['/candidate/dashboard']);
          }
        },
        error: (err) => {
          const detail = err.error?.detail ?? err.error?.error;
          this.errorMessage.set(detail || 'Usuario o contraseña incorrectos.');
          const traceId = err.status === 500
            ? err.error?.traceId ?? err.headers?.get?.('X-Trace-Id')
            : null;
          this.errorTraceId.set(typeof traceId === 'string' ? traceId : '');
        }
      });
    } else {
      this.loginForm.markAllAsTouched();
    }
  }
}