export interface EventItem {
  id: number;
  title: string;
  description: string;
  category: string;
  imageUrl?: string | null;
  price: number;
  location: string;
  applicationDeadline: string;
  startDate: string;
  endDate?: string | null;
  createdAt: string;
  organization: Organization
}

export interface Organization {
    id: number;
    name: string;
}
export interface EventRequest {
  title: string;
  description: string;
  category: string;
  imageUrl: string | null;
  price: number;
  location: string;
  applicationDeadline: string;
  startDate: string;
  endDate: string | null;
}

export interface EventResponse {
  id: number;
  title: string;
  description: string;
  category: string;
  imageUrl: string | null;
  price: number;
  location: string;
  applicationDeadline: string;
  startDate: string;
  endDate: string | null;
  createdAt: string;
  organizationId: number;
}
