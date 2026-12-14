import { Observable } from 'rxjs';
import { Task } from '../domain/task';
import { TaskGateway } from './task-gateway';

export class FakeTaskGateway extends TaskGateway {
  private readonly remainingResponses: Observable<readonly Task[]>[];

  constructor(responses: readonly Observable<readonly Task[]>[]) {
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
}
