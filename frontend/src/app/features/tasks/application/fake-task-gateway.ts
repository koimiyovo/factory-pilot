import { Observable } from 'rxjs';
import { Task } from '../domain/task';
import { TaskDraft } from '../domain/task-draft';
import { TaskGateway } from './task-gateway';

export class FakeTaskGateway extends TaskGateway {
  readonly createdDrafts: TaskDraft[] = [];
  readonly updates: { readonly id: string; readonly draft: TaskDraft }[] = [];
  readonly deletedIds: string[] = [];
  private readonly remainingResponses: Observable<readonly Task[]>[];

  constructor(
    responses: readonly Observable<readonly Task[]>[],
    private readonly creation: Observable<Task>,
    private readonly update: Observable<Task>,
    private readonly deletion: Observable<void>,
  ) {
    super();
    this.remainingResponses = [...responses];
  }

  listTasks(): Observable<readonly Task[]> {
    const next =
      this.remainingResponses.length > 1
        ? this.remainingResponses.shift()
        : this.remainingResponses[0];
    if (next === undefined) {
      throw new Error('FakeTaskGateway has no response');
    }
    return next;
  }

  createTask(draft: TaskDraft): Observable<Task> {
    this.createdDrafts.push(draft);
    return this.creation;
  }

  updateTask(id: string, draft: TaskDraft): Observable<Task> {
    this.updates.push({ id, draft });
    return this.update;
  }

  deleteTask(id: string): Observable<void> {
    this.deletedIds.push(id);
    return this.deletion;
  }
}
