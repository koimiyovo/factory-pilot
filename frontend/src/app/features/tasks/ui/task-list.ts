import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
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
  protected readonly creationError = signal<string | null>(null);

  protected openCreation(): void {
    this.creationError.set(null);
    this.isCreating.set(true);
  }

  protected closeCreation(): void {
    this.isCreating.set(false);
  }

  protected create(draft: TaskDraft): void {
    this.creationError.set(null);
    this.gateway.createTask(draft).subscribe({
      next: () => {
        this.isCreating.set(false);
        this.loadedTasks.reload();
      },
      error: (error: Error) => {
        this.creationError.set(error.message);
      },
    });
  }

  protected retry(): void {
    this.loadedTasks.reload();
  }
}
