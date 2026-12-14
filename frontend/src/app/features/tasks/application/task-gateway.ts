import { Observable } from 'rxjs';
import { Task } from '../domain/task';
import { TaskDraft } from '../domain/task-draft';

export abstract class TaskGateway {
  abstract listTasks(): Observable<readonly Task[]>;
  abstract createTask(draft: TaskDraft): Observable<Task>;
  abstract updateTask(id: string, draft: TaskDraft): Observable<Task>;
  abstract deleteTask(id: string): Observable<void>;
}
