import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { map } from 'rxjs';
import { UserRole } from '../models/auth';
import { AuthService } from '../services/auth';

function createRoleGuard(
  requiredRole?: UserRole,
  requireApprovedOrganization = false,
): CanActivateFn {
  return () => {
    const authService = inject(AuthService);
    const router = inject(Router);

    return authService.restoreSession().pipe(
      map((user) => {
        if (!user) {
          return router.createUrlTree(['/login']);
        }

        if (requiredRole && user.role !== requiredRole) {
          return router.createUrlTree(['/']);
        }

        if (
          requireApprovedOrganization &&
          user.organization?.approvalStatus !== 'APPROVED'
        ) {
          return router.createUrlTree(['/']);
        }

        return true;
      }),
    );
  };
}

export const signedInGuard = createRoleGuard();
export const studentGuard = createRoleGuard('STUDENT');
export const organizerGuard = createRoleGuard('ORGANIZER');
export const adminGuard = createRoleGuard('ADMIN');
export const approvedOrganizerGuard = createRoleGuard('ORGANIZER', true);
