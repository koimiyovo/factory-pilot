import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { Subject, takeUntil } from 'rxjs';
import { TaskGateway } from '../application/task-gateway';
import { newestFirst } from '../domain/newest-first';
import { Task } from '../domain/task';
import { TaskDraft } from '../domain/task-draft';
import { TaskDialog } from './task-dialog';

@Component({
  selector: 'app-task-list',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [TaskDialog],
  templateUrl: './task-list.html',
})
export class TaskList {
  private readonly gateway = inject(TaskGateway);
  private readonly loadedTasks = rxResource<readonly Task[], undefined>({
    stream: () => {
      return this.gateway.listTasks();
    },
  });

  protected readonly isLoading = this.loadedTasks.isLoading;
  protected readonly hasFailed = computed(() => {
    return this.loadedTasks.status() === 'error';
  });
  protected readonly tasks = computed(() => {
    return newestFirst(this.loadedTasks.hasValue() ? this.loadedTasks.value() : []);
  });

  protected readonly isCreating = signal(false);
  protected readonly isSubmitting = signal(false);
  protected readonly creationError = signal<string | null>(null);
  private readonly creationAbandoned = new Subject<void>();

  protected openCreation(): void {
    this.creationError.set(null);
    this.isCreating.set(true);
  }

  protected closeCreation(): void {
    this.creationAbandoned.next();
    this.isSubmitting.set(false);
    this.isCreating.set(false);
  }

  protected create(draft: TaskDraft): void {
    if (this.isSubmitting()) {
      return;
    }
    this.creationError.set(null);
    this.isSubmitting.set(true);
    this.gateway
      .createTask(draft)
      .pipe(takeUntil(this.creationAbandoned))
      .subscribe({
        next: () => {
          this.isSubmitting.set(false);
          this.isCreating.set(false);
          this.loadedTasks.reload();
        },
        error: (error: Error) => {
          this.isSubmitting.set(false);
          this.creationError.set(error.message);
        },
      });
  }

  protected retry(): void {
    this.loadedTasks.reload();
  }
}
