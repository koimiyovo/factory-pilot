import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { TaskNotFoundError } from '../domain/task-not-found-error';
import { HttpTaskGateway } from './http-task-gateway';

describe('HttpTaskGateway', () => {
  let gateway: HttpTaskGateway;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), HttpTaskGateway],
    });
    gateway = TestBed.inject(HttpTaskGateway);
    http = TestBed.inject(HttpTestingController);
  });

  it('given tasks on the API when listing tasks then they are read from GET /api/v1/tasks with their dates converted', async () => {
    // When
    const tasks = firstValueFrom(gateway.listTasks());
    const request = http.expectOne('/api/v1/tasks');
    request.flush([
      {
        id: 'a',
        title: 'Write',
        description: 'Draft',
        createdAt: '2026-01-02T03:04:05Z',
        updatedAt: '2026-01-02T03:04:05Z',
        completedAt: '2026-01-03T00:00:00Z',
      },
      {
        id: 'b',
        title: 'Read',
        createdAt: '2026-01-04T00:00:00Z',
        updatedAt: '2026-01-04T00:00:00Z',
        completedAt: null,
      },
    ]);

    // Then
    expect(request.request.method).toBe('GET');
    expect(await tasks).toEqual([
      {
        id: 'a',
        title: 'Write',
        description: 'Draft',
        createdAt: new Date('2026-01-02T03:04:05Z'),
        updatedAt: new Date('2026-01-02T03:04:05Z'),
        completedAt: new Date('2026-01-03T00:00:00Z'),
      },
      {
        id: 'b',
        title: 'Read',
        description: null,
        createdAt: new Date('2026-01-04T00:00:00Z'),
        updatedAt: new Date('2026-01-04T00:00:00Z'),
        completedAt: null,
      },
    ]);
  });

  it('given a draft when creating a task then it is posted to /api/v1/tasks and the created task returned', async () => {
    // When
    const created = firstValueFrom(gateway.createTask({ title: 'Write', description: null }));
    const request = http.expectOne('/api/v1/tasks');
    request.flush({
      id: 'a',
      title: 'Write',
      createdAt: '2026-01-02T03:04:05Z',
      updatedAt: '2026-01-02T03:04:05Z',
      completedAt: null,
    });

    // Then
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ title: 'Write', description: null });
    expect(await created).toEqual({
      id: 'a',
      title: 'Write',
      description: null,
      createdAt: new Date('2026-01-02T03:04:05Z'),
      updatedAt: new Date('2026-01-02T03:04:05Z'),
      completedAt: null,
    });
  });

  it('given a 400 problem when creating a task then the error carries its detail', async () => {
    // When
    const created = firstValueFrom(gateway.createTask({ title: ' ', description: null }));
    http
      .expectOne('/api/v1/tasks')
      .flush({ detail: 'Title must not be blank' }, { status: 400, statusText: 'Bad Request' });

    // Then
    await expect(created).rejects.toThrow('Title must not be blank');
  });

  it('given a network failure when creating a task then the error says the server is unreachable', async () => {
    // When
    const created = firstValueFrom(gateway.createTask({ title: 'Write', description: null }));
    http.expectOne('/api/v1/tasks').error(new ProgressEvent('error'));

    // Then
    await expect(created).rejects.toThrow('Le serveur est injoignable.');
  });

  it('given a draft when updating a task then it is put to /api/v1/tasks/{id} and the updated task returned', async () => {
    // When
    const updated = firstValueFrom(
      gateway.updateTask('a', { title: 'Write', description: 'More' }),
    );
    const request = http.expectOne('/api/v1/tasks/a');
    request.flush({
      id: 'a',
      title: 'Write',
      description: 'More',
      createdAt: '2026-01-02T03:04:05Z',
      updatedAt: '2026-01-05T00:00:00Z',
      completedAt: null,
    });

    // Then
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual({ title: 'Write', description: 'More' });
    expect(await updated).toEqual({
      id: 'a',
      title: 'Write',
      description: 'More',
      createdAt: new Date('2026-01-02T03:04:05Z'),
      updatedAt: new Date('2026-01-05T00:00:00Z'),
      completedAt: null,
    });
  });

  it('given a 400 problem when updating a task then the error carries its detail', async () => {
    // When
    const updated = firstValueFrom(gateway.updateTask('a', { title: ' ', description: null }));
    http
      .expectOne('/api/v1/tasks/a')
      .flush({ detail: 'Title must not be blank' }, { status: 400, statusText: 'Bad Request' });

    // Then
    await expect(updated).rejects.toThrow('Title must not be blank');
  });

  it('given a 404 problem when updating a task then a task not found error carries its detail', async () => {
    // When
    const updated = firstValueFrom(gateway.updateTask('a', { title: 'Write', description: null }));
    http
      .expectOne('/api/v1/tasks/a')
      .flush({ detail: 'Task a not found' }, { status: 404, statusText: 'Not Found' });

    // Then
    await expect(updated).rejects.toBeInstanceOf(TaskNotFoundError);
    await expect(updated).rejects.toThrow('Task a not found');
  });

  it('given a network failure when updating a task then the error says the server is unreachable', async () => {
    // When
    const updated = firstValueFrom(gateway.updateTask('a', { title: 'Write', description: null }));
    http.expectOne('/api/v1/tasks/a').error(new ProgressEvent('error'));

    // Then
    await expect(updated).rejects.toThrow('Le serveur est injoignable.');
  });

  it('given an id when deleting a task then it is deleted at /api/v1/tasks/{id}', async () => {
    // When
    const deleted = firstValueFrom(gateway.deleteTask('a'), { defaultValue: undefined });
    const request = http.expectOne('/api/v1/tasks/a');
    request.flush(null, { status: 204, statusText: 'No Content' });

    // Then
    await deleted;
    expect(request.request.method).toBe('DELETE');
  });

  it('given a 404 problem when deleting a task then a task not found error carries its detail', async () => {
    // When
    const deleted = firstValueFrom(gateway.deleteTask('a'));
    http
      .expectOne('/api/v1/tasks/a')
      .flush({ detail: 'Task a not found' }, { status: 404, statusText: 'Not Found' });

    // Then
    await expect(deleted).rejects.toBeInstanceOf(TaskNotFoundError);
    await expect(deleted).rejects.toThrow('Task a not found');
  });

  it('given a network failure when deleting a task then the error says the server is unreachable', async () => {
    // When
    const deleted = firstValueFrom(gateway.deleteTask('a'));
    http.expectOne('/api/v1/tasks/a').error(new ProgressEvent('error'));

    // Then
    await expect(deleted).rejects.toThrow('Le serveur est injoignable.');
  });
});
