export interface LoginCredentials {
  email: string;
  password: string;
}

export interface StudentRegistrationRequest {
  fullName: string;
  email: string;
  password: string;
}

export interface OrganizationRegistrationRequest {
  fullName: string;
  email: string;
  password: string;
  organizationName: string;
  organizationDescription: string;
}

export type UserRole = 'STUDENT' | 'ORGANIZER' | 'ADMIN';
export type OrganizationApprovalStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

export interface OrganizationSummary {
  id: number;
  name: string;
  description: string;
  approvalStatus: OrganizationApprovalStatus;
}

export interface SignedInUser {
  id: number;
  fullName: string;
  email: string;
  role: UserRole;
  createdAt: string;
  organization: OrganizationSummary | null;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresInMs: number;
  user: SignedInUser;
}
