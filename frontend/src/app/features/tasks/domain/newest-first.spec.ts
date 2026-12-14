import { newestFirst } from './newest-first';
import { Task } from './task';

function taskCreatedAt(id: string, createdAt: string): Task {
  return {
    id,
    title: id,
    description: null,
    createdAt: new Date(createdAt),
    updatedAt: new Date(createdAt),
    completedAt: null,
  };
}

describe('newestFirst', () => {
  it('given tasks in any order when sorting then the most recently created comes first', () => {
    // Given
    const oldest = taskCreatedAt('oldest', '2026-01-01T00:00:00Z');
    const newest = taskCreatedAt('newest', '2026-01-03T00:00:00Z');
    const middle = taskCreatedAt('middle', '2026-01-02T00:00:00Z');
    const tasks = [oldest, newest, middle];

    // When
    const sorted = newestFirst(tasks);

    // Then
    expect(sorted).toEqual([newest, middle, oldest]);
  });

  it('given tasks when sorting then the input is left untouched', () => {
    // Given
    const oldest = taskCreatedAt('oldest', '2026-01-01T00:00:00Z');
    const newest = taskCreatedAt('newest', '2026-01-03T00:00:00Z');
    const tasks = [oldest, newest];

    // When
    newestFirst(tasks);

    // Then
    expect(tasks).toEqual([oldest, newest]);
  });
});
