import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { Task as TaskResponse } from '../../../../generated/api';
import { TaskGateway } from '../application/task-gateway';
import { Task } from '../domain/task';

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
}

function toTask(response: TaskResponse): Task {
  return {
    id: response.id,
    title: response.title,
    description: response.description ?? null,
    createdAt: new Date(response.createdAt),
    completedAt: response.completedAt === null ? null : new Date(response.completedAt),
  };
}
