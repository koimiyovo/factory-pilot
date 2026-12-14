import { render, screen } from '@testing-library/angular';
import { NEVER, of, throwError } from 'rxjs';
import { FakeTaskGateway } from '../application/fake-task-gateway';
import { TaskGateway } from '../application/task-gateway';
import { Task } from '../domain/task';
import { TaskList } from './task-list';

function aTask(overrides: Partial<Task>): Task {
  return {
    id: 'id',
    title: 'Title',
    description: null,
    createdAt: new Date('2026-01-01T00:00:00Z'),
    completedAt: null,
    ...overrides,
  };
}

async function renderWith(gateway: FakeTaskGateway): Promise<void> {
  await render(TaskList, { providers: [{ provide: TaskGateway, useValue: gateway }] });
}

describe('TaskList', () => {
  it('given existing tasks when the screen renders then they show title and description, newest first', async () => {
    // Given
    const older = aTask({
      id: '1',
      title: 'Older',
      description: 'Old text',
      createdAt: new Date('2026-01-01'),
    });
    const newer = aTask({
      id: '2',
      title: 'Newer',
      description: 'New text',
      createdAt: new Date('2026-02-01'),
    });

    // When
    await renderWith(new FakeTaskGateway([of([older, newer])]));

    // Then
    const items = screen.getAllByRole('listitem');
    expect(items[0]?.textContent).toContain('Newer');
    expect(items[0]?.textContent).toContain('New text');
    expect(items[1]?.textContent).toContain('Older');
  });

  it('given a long description when the row renders then it is truncated on one line by CSS', async () => {
    // Given
    const task = aTask({ description: 'A very long description' });

    // When
    await renderWith(new FakeTaskGateway([of([task])]));

    // Then
    expect(screen.getByText('A very long description').classList).toContain('truncate');
  });

  it('given a task without description when the row renders then only the title is shown', async () => {
    // Given
    const task = aTask({ title: 'Only title', description: null });

    // When
    await renderWith(new FakeTaskGateway([of([task])]));

    // Then
    expect(screen.getByRole('listitem').querySelectorAll('p').length).toBe(1);
  });

  it('given a completed task when the row renders then the done indicator is visible', async () => {
    // Given
    const task = aTask({ completedAt: new Date('2026-01-02') });

    // When
    await renderWith(new FakeTaskGateway([of([task])]));

    // Then
    expect(screen.getByText('terminée')).toBeTruthy();
  });

  it('given a task not completed when the row renders then no done indicator is shown', async () => {
    // Given
    const task = aTask({ completedAt: null });

    // When
    await renderWith(new FakeTaskGateway([of([task])]));

    // Then
    expect(screen.queryByText('terminée')).toBeNull();
  });

  it('given the list is being fetched when the screen renders then loading is visible', async () => {
    // Given
    const gateway = new FakeTaskGateway([NEVER]);

    // When
    await renderWith(gateway);

    // Then
    expect(screen.getByText('Chargement…')).toBeTruthy();
  });

  it('given no tasks when the screen renders then the empty message is visible', async () => {
    // Given
    const gateway = new FakeTaskGateway([of([])]);

    // When
    await renderWith(gateway);

    // Then
    expect(screen.getByText('Aucune tâche')).toBeTruthy();
  });

  it('given a failed load when the screen renders then an error and a retry button are visible, and retry reloads', async () => {
    // Given
    const gateway = new FakeTaskGateway([
      throwError(() => {
        return new Error('down');
      }),
      of([aTask({ title: 'Back' })]),
    ]);
    await renderWith(gateway);
    expect(screen.getByRole('alert')).toBeTruthy();

    // When
    screen.getByRole('button', { name: 'Réessayer' }).click();

    // Then
    expect(await screen.findByText('Back')).toBeTruthy();
  });
});
