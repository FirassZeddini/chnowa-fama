export type ApplicationStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED' | 'WITHDRAWN';

export interface EventApplication {
  id: number;
  studentId: number;
  eventId: number;
  status: ApplicationStatus;
  submittedAt: string;
}

export type ApplicationDecision = 'ACCEPTED' | 'REJECTED';

export interface OrganizerApplication extends EventApplication {
  studentName: string;
  studentEmail: string;
  eventTitle: string;
}
