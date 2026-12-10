import { Routes } from '@angular/router';
import { approvedOrganizerGuard, studentGuard } from './guards/auth.guards';
import { EventList } from './pages/event-list/event-list';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () =>
      import('./pages/login/login').then((module) => module.Login),
  },
  {
    path: 'register/student',
    loadComponent: () =>
      import('./pages/register-student/register-student').then(
        (module) => module.RegisterStudent,
      ),
  },
  {
    path: 'register/organization',
    loadComponent: () =>
      import('./pages/register-organization/register-organization').then(
        (module) => module.RegisterOrganization,
      ),
  },
  {
    path: 'organizations',
    loadComponent: () =>
      import('./pages/organizations/organizations').then(
        (module) => module.Organizations,
      ),
  },
  {
    path: 'student/applications',
    canActivate: [studentGuard],
    loadComponent: () =>
      import('./pages/my-applications/my-applications').then(
        (module) => module.MyApplications,
      ),
  },
  {
    path: 'organizer/events/new',
    canActivate: [approvedOrganizerGuard],
    loadComponent: () =>
      import('./pages/event-editor/event-editor').then(
        (module) => module.EventEditor,
      ),
  },
  {
    path: 'organizer/applications',
    canActivate: [approvedOrganizerGuard],
    loadComponent: () =>
      import('./pages/organizer-applications/organizer-applications').then(
        (module) => module.OrganizerApplications,
      ),
  },
  {
    path: 'organizer/events/:id/edit',
    canActivate: [approvedOrganizerGuard],
    loadComponent: () =>
      import('./pages/event-editor/event-editor').then(
        (module) => module.EventEditor,
      ),
  },
  {
    path: 'events/:id',
    loadComponent: () =>
      import('./pages/event-detail/event-detail').then((module) => module.EventDetail),
  },
  { path: '', component: EventList },
];
