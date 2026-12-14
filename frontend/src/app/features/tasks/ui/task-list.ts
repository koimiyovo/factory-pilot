import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { TaskGateway } from '../application/task-gateway';
import { Task } from '../domain/task';

@Component({
  selector: 'app-task-list',
  changeDetection: ChangeDetectionStrategy.OnPush,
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
    return [...(this.loadedTasks.hasValue() ? this.loadedTasks.value() : [])].sort(
      (first, second) => {
        return second.createdAt.getTime() - first.createdAt.getTime();
      },
    );
  });

  protected retry(): void {
    this.loadedTasks.reload();
  }
}
