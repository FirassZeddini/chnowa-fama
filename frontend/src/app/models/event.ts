export interface EventItem {
  id: number;
  title: string;
  description: string;
  category: string;
  imageUrl?: string;
  price: number;
  location: string;
  applicationDeadline: string;
  startDate: string;
  endDate?: string;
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
  imageUrl?: string;
  price: number;
  location: string;
  applicationDeadline: string;
  startDate: string;
  endDate?: string;
}
