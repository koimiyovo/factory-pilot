import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { HttpTaskGateway } from './http-task-gateway';

describe('HttpTaskGateway', () => {
  it('given tasks on the API when listing tasks then they are read from GET /api/v1/tasks with their dates converted', async () => {
    // Given
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), HttpTaskGateway],
    });
    const gateway = TestBed.inject(HttpTaskGateway);
    const http = TestBed.inject(HttpTestingController);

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
        completedAt: new Date('2026-01-03T00:00:00Z'),
      },
      {
        id: 'b',
        title: 'Read',
        description: null,
        createdAt: new Date('2026-01-04T00:00:00Z'),
        completedAt: null,
      },
    ]);
  });

  it('given a draft when creating a task then it is posted to /api/v1/tasks and the created task returned', async () => {
    // Given
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), HttpTaskGateway],
    });
    const gateway = TestBed.inject(HttpTaskGateway);
    const http = TestBed.inject(HttpTestingController);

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
      completedAt: null,
    });
  });

  it('given a 400 problem when creating a task then the error carries its detail', async () => {
    // Given
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), HttpTaskGateway],
    });
    const gateway = TestBed.inject(HttpTaskGateway);
    const http = TestBed.inject(HttpTestingController);

    // When
    const created = firstValueFrom(gateway.createTask({ title: ' ', description: null }));
    http
      .expectOne('/api/v1/tasks')
      .flush({ detail: 'Title must not be blank' }, { status: 400, statusText: 'Bad Request' });

    // Then
    await expect(created).rejects.toThrow('Title must not be blank');
  });

  it('given a network failure when creating a task then the error says the server is unreachable', async () => {
    // Given
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), HttpTaskGateway],
    });
    const gateway = TestBed.inject(HttpTaskGateway);
    const http = TestBed.inject(HttpTestingController);

    // When
    const created = firstValueFrom(gateway.createTask({ title: 'Write', description: null }));
    http.expectOne('/api/v1/tasks').error(new ProgressEvent('error'));

    // Then
    await expect(created).rejects.toThrow('Le serveur est injoignable.');
  });
});
