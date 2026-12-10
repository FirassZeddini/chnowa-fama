import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';
import { OrganizationDirectoryItem } from '../../models/organization';
import { OrganizationService } from '../../services/organization';
import { getApiErrorMessage } from '../../services/api-error-message';

@Component({
  selector: 'app-organizations',
  templateUrl: './organizations.html',
  styleUrl: './organizations.scss',
})
export class Organizations implements OnInit {
  private readonly organizationService = inject(OrganizationService);
  private readonly destroyRef = inject(DestroyRef);

  readonly organizations = signal<OrganizationDirectoryItem[]>([]);
  readonly searchQuery = signal('');
  readonly isLoading = signal(true);
  readonly loadError = signal<string | null>(null);
  readonly filteredOrganizations = computed(() => {
    const query = this.searchQuery().trim().toLowerCase();
    return this.organizations().filter((organization) =>
      `${organization.name} ${organization.description}`
        .toLowerCase()
        .includes(query),
    );
  });

  ngOnInit(): void {
    this.loadOrganizations();
  }

  loadOrganizations(): void {
    this.isLoading.set(true);
    this.loadError.set(null);
    this.organizationService
      .getApprovedOrganizations()
      .pipe(
        finalize(() => this.isLoading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (organizations) => this.organizations.set(organizations),
        error: (error: unknown) =>
          this.loadError.set(
            getApiErrorMessage(
              error,
              'Could not load organizations. Please try again.',
            ),
          ),
      });
  }

  onSearch(event: Event): void {
    const target = event.target;
    if (target instanceof HTMLInputElement) {
      this.searchQuery.set(target.value);
    }
  }
}
