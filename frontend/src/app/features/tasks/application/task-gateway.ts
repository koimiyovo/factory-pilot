import { Observable } from 'rxjs';
import { Task } from '../domain/task';

export abstract class TaskGateway {
  abstract listTasks(): Observable<readonly Task[]>;
}
