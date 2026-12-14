import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { catchError, map, Observable, throwError } from 'rxjs';
import { ProblemDetails, Task as TaskResponse } from '../../../../generated/api';
import { TaskGateway } from '../application/task-gateway';
import { Task } from '../domain/task';
import { TaskDraft } from '../domain/task-draft';
import { TaskNotFoundError } from '../domain/task-not-found-error';

@Injectable()
export class HttpTaskGateway extends TaskGateway {
  private readonly http = inject(HttpClient);

  override listTasks(): Observable<readonly Task[]> {
    return this.http.get<TaskResponse[]>('/api/v1/tasks').pipe(
      map((responses) => {
        return responses.map(toTask);
      }),
    );
  }

  override createTask(draft: TaskDraft): Observable<Task> {
    return this.http.post<TaskResponse>('/api/v1/tasks', draft).pipe(
      map(toTask),
      catchError((error: unknown) => {
        return throwError(() => {
          return new Error(errorDetail(error, 'La création de la tâche a échoué.'));
        });
      }),
    );
  }

  override updateTask(id: string, draft: TaskDraft): Observable<Task> {
    return this.http.put<TaskResponse>(`/api/v1/tasks/${encodeURIComponent(id)}`, draft).pipe(
      map(toTask),
      catchError((error: unknown) => {
        return throwError(() => {
          return taskFailure(error, 'La modification de la tâche a échoué.');
        });
      }),
    );
  }

  override deleteTask(id: string): Observable<void> {
    return this.http.delete<null>(`/api/v1/tasks/${encodeURIComponent(id)}`).pipe(
      map(() => {
        return undefined;
      }),
      catchError((error: unknown) => {
        return throwError(() => {
          return taskFailure(error, 'La suppression de la tâche a échoué.');
        });
      }),
    );
  }
}

function taskFailure(error: unknown, fallback: string): Error {
  const detail = errorDetail(error, fallback);
  if (error instanceof HttpErrorResponse && error.status === 404) {
    return new TaskNotFoundError(detail);
  }
  return new Error(detail);
}

function errorDetail(error: unknown, fallback: string): string {
  if (error instanceof HttpErrorResponse && error.status !== 0) {
    const problem = error.error as Partial<ProblemDetails> | null;
    return problem?.detail ?? fallback;
  }
  return 'Le serveur est injoignable.';
}

function toTask(response: TaskResponse): Task {
  return {
    id: response.id,
    title: response.title,
    description: response.description ?? null,
    createdAt: new Date(response.createdAt),
    updatedAt: new Date(response.updatedAt),
    completedAt: response.completedAt === null ? null : new Date(response.completedAt),
  };
}
