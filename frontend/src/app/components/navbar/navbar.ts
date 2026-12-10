import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-navbar',
  imports: [RouterLink],
  templateUrl: './navbar.html',
  styleUrl: './navbar.scss',
})
export class Navbar implements OnInit {
  readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  readonly sessionError = signal(false);
  readonly canViewApplications = computed(
    () => this.authService.user()?.role === 'STUDENT',
  );
  readonly canCreateEvents = computed(() => {
    const user = this.authService.user();
    return (
      user?.role === 'ORGANIZER' &&
      user.organization?.approvalStatus === 'APPROVED'
    );
  });
  readonly canReviewApplications = this.canCreateEvents;
  readonly organizationApprovalPending = computed(() => {
    const user = this.authService.user();
    return (
      user?.role === 'ORGANIZER' &&
      user.organization?.approvalStatus === 'PENDING'
    );
  });

  ngOnInit(): void {
    this.authService.restoreSession().subscribe({
      error: () => this.sessionError.set(true),
    });
  }

  logout(): void {
    this.authService.logout();
    this.sessionError.set(false);
    void this.router.navigateByUrl('/');
  }
}
