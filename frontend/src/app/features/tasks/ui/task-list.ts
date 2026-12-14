import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { finalize, Observable, Subject, takeUntil } from 'rxjs';
import { TaskGateway } from '../application/task-gateway';
import { newestFirst } from '../domain/newest-first';
import { Task } from '../domain/task';
import { TaskNotFoundError } from '../domain/task-not-found-error';
import { TaskDraft } from '../domain/task-draft';
import { DeleteConfirmation } from './delete-confirmation';
import { TaskDialog } from './task-dialog';

@Component({
  selector: 'app-task-list',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [TaskDialog, DeleteConfirmation],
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
  protected readonly editedTask = signal<Task | null>(null);
  protected readonly isDialogOpen = computed(() => {
    return this.isCreating() || this.editedTask() !== null;
  });
  protected readonly isSubmitting = signal(false);
  protected readonly submissionError = signal<string | null>(null);
  private readonly submissionAbandoned = new Subject<void>();

  protected readonly taskToDelete = signal<Task | null>(null);
  protected readonly isDeleting = signal(false);
  protected readonly deletionError = signal<string | null>(null);
  private readonly deletionAbandoned = new Subject<void>();

  protected openCreation(): void {
    this.submissionError.set(null);
    this.isCreating.set(true);
  }

  protected openEdition(task: Task): void {
    this.submissionError.set(null);
    this.editedTask.set(task);
  }

  protected submit(draft: TaskDraft): void {
    if (this.isSubmitting()) {
      return;
    }
    const saving = this.savingFor(draft);
    this.submissionError.set(null);
    this.isSubmitting.set(true);
    saving
      .pipe(
        takeUntil(this.submissionAbandoned),
        finalize(() => {
          this.isSubmitting.set(false);
        }),
      )
      .subscribe({
        next: () => {
          this.isCreating.set(false);
          this.editedTask.set(null);
          this.loadedTasks.reload();
        },
        error: (error: Error) => {
          this.onSubmissionFailed(error);
        },
      });
  }

  private savingFor(draft: TaskDraft): Observable<Task> {
    const edited = this.editedTask();
    return edited === null
      ? this.gateway.createTask(draft)
      : this.gateway.updateTask(edited.id, draft);
  }

  private onSubmissionFailed(error: Error): void {
    this.submissionError.set(error.message);
    if (error instanceof TaskNotFoundError) {
      this.loadedTasks.reload();
    }
  }

  protected requestDeletion(task: Task | null): void {
    if (task === null) {
      return;
    }
    this.deletionError.set(null);
    this.taskToDelete.set(task);
  }

  protected cancelDeletion(): void {
    this.deletionAbandoned.next();
    this.taskToDelete.set(null);
  }

  protected confirmDeletion(task: Task): void {
    if (this.isDeleting()) {
      return;
    }
    this.deletionError.set(null);
    this.isDeleting.set(true);
    this.gateway
      .deleteTask(task.id)
      .pipe(
        takeUntil(this.deletionAbandoned),
        finalize(() => {
          this.isDeleting.set(false);
        }),
      )
      .subscribe({
        next: () => {
          this.taskToDelete.set(null);
          this.closeDialog();
          this.loadedTasks.reload();
        },
        error: (error: Error) => {
          this.onDeletionFailed(error);
        },
      });
  }

  protected closeDialog(): void {
    this.submissionAbandoned.next();
    this.isCreating.set(false);
    this.editedTask.set(null);
  }

  private onDeletionFailed(error: Error): void {
    this.deletionError.set(error.message);
    if (error instanceof TaskNotFoundError) {
      this.loadedTasks.reload();
    }
  }

  protected retry(): void {
    this.loadedTasks.reload();
  }
}
