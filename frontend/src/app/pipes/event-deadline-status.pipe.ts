import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'eventDeadlineStatus',
  pure: false,
  standalone: true,
})
export class EventDeadlineStatusPipe implements PipeTransform {
  transform(deadline: string | Date | null | undefined, now: Date = new Date()): string {
    if (deadline == null || deadline === '') {
      return 'Deadline unavailable';
    }

    const deadlineDate = deadline instanceof Date ? deadline : new Date(deadline);
    if (Number.isNaN(deadlineDate.getTime())) {
      return 'Deadline unavailable';
    }

    if (deadlineDate.getTime() <= now.getTime()) {
      return 'Deadline passed';
    }

    const deadlineDay = Date.UTC(
      deadlineDate.getFullYear(),
      deadlineDate.getMonth(),
      deadlineDate.getDate(),
    );
    const today = Date.UTC(now.getFullYear(), now.getMonth(), now.getDate());
    const daysLeft = Math.round((deadlineDay - today) / 86_400_000);

    if (daysLeft === 0) {
      return 'Deadline today';
    }

    return daysLeft === 1 ? '1 day left' : `${daysLeft} days left`;
  }
}
