import { fireEvent, render, screen } from '@testing-library/angular';
import { NEVER, of, Subject, throwError } from 'rxjs';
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

function fakeDialogSupport(): () => void {
  const showModalDescriptor = Object.getOwnPropertyDescriptor(
    HTMLDialogElement.prototype,
    'showModal',
  );
  const closeDescriptor = Object.getOwnPropertyDescriptor(HTMLDialogElement.prototype, 'close');
  HTMLDialogElement.prototype.showModal = function showModal(this: HTMLDialogElement): void {
    this.setAttribute('open', '');
  };
  HTMLDialogElement.prototype.close = function close(this: HTMLDialogElement): void {
    this.removeAttribute('open');
  };
  return () => {
    restoreProperty('showModal', showModalDescriptor);
    restoreProperty('close', closeDescriptor);
  };
}

function restoreProperty(
  name: 'showModal' | 'close',
  descriptor: PropertyDescriptor | undefined,
): void {
  if (descriptor === undefined) {
    Reflect.deleteProperty(HTMLDialogElement.prototype, name);
    return;
  }
  Object.defineProperty(HTMLDialogElement.prototype, name, descriptor);
}

async function openCreationDialog(): Promise<void> {
  screen.getByRole('button', { name: 'Nouvelle tâche' }).click();
  await vi.waitFor(() => {
    expect(document.querySelector('dialog')?.open).toBe(true);
  });
}

async function renderWith(gateway: FakeTaskGateway): Promise<void> {
  await render(TaskList, { providers: [{ provide: TaskGateway, useValue: gateway }] });
}

describe('TaskList', () => {
  let restoreDialogSupport: () => void;

  beforeEach(() => {
    restoreDialogSupport = fakeDialogSupport();
  });

  afterEach(() => {
    restoreDialogSupport();
  });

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
    await renderWith(new FakeTaskGateway([of([older, newer])], NEVER));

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
    await renderWith(new FakeTaskGateway([of([task])], NEVER));

    // Then
    expect(screen.getByText('A very long description').classList).toContain('truncate');
  });

  it('given a task without description when the row renders then only the title is shown', async () => {
    // Given
    const task = aTask({ title: 'Only title', description: null });

    // When
    await renderWith(new FakeTaskGateway([of([task])], NEVER));

    // Then
    expect(screen.getByRole('listitem').querySelectorAll('p').length).toBe(1);
  });

  it('given a completed task when the row renders then the done indicator is visible', async () => {
    // Given
    const task = aTask({ completedAt: new Date('2026-01-02') });

    // When
    await renderWith(new FakeTaskGateway([of([task])], NEVER));

    // Then
    expect(screen.getByText('terminée')).toBeTruthy();
  });

  it('given a task not completed when the row renders then no done indicator is shown', async () => {
    // Given
    const task = aTask({ completedAt: null });

    // When
    await renderWith(new FakeTaskGateway([of([task])], NEVER));

    // Then
    expect(screen.queryByText('terminée')).toBeNull();
  });

  it('given the list is being fetched when the screen renders then loading is visible', async () => {
    // Given
    const gateway = new FakeTaskGateway([NEVER], NEVER);

    // When
    await renderWith(gateway);

    // Then
    expect(screen.getByText('Chargement…')).toBeTruthy();
  });

  it('given no tasks when the screen renders then the empty message is visible', async () => {
    // Given
    const gateway = new FakeTaskGateway([of([])], NEVER);

    // When
    await renderWith(gateway);

    // Then
    expect(screen.getByText('Aucune tâche')).toBeTruthy();
  });

  it('given a failed load when the screen renders then an error and a retry button are visible, and retry reloads', async () => {
    // Given
    const gateway = new FakeTaskGateway(
      [
        throwError(() => {
          return new Error('down');
        }),
        of([aTask({ title: 'Back' })]),
      ],
      NEVER,
    );
    await renderWith(gateway);
    expect(screen.getByRole('alert')).toBeTruthy();

    // When
    screen.getByRole('button', { name: 'Réessayer' }).click();

    // Then
    expect(await screen.findByText('Back')).toBeTruthy();
  });

  it('given the home screen when I click new task then an empty creation dialog opens', async () => {
    // Given
    await renderWith(new FakeTaskGateway([of([aTask({})])], NEVER));
    expect(document.querySelector('dialog')?.open).toBe(false);

    // When
    await openCreationDialog();

    // Then
    expect(document.querySelector('dialog')?.open).toBe(true);
    expect(screen.getByLabelText<HTMLInputElement>('Titre').value).toBe('');
    expect(screen.getByLabelText<HTMLTextAreaElement>('Description').value).toBe('');
    expect(screen.getByRole('button', { name: 'Créer', hidden: true })).toBeTruthy();
  });

  it('given an empty list when the screen renders then the creation button is available', async () => {
    // Given
    const gateway = new FakeTaskGateway([of([])], NEVER);

    // When
    await renderWith(gateway);

    // Then
    expect(screen.getByText('Aucune tâche')).toBeTruthy();
    expect(screen.getByRole('button', { name: 'Nouvelle tâche' })).toBeTruthy();
  });

  it('given an empty title when the dialog is open then create is disabled', async () => {
    // Given
    await renderWith(new FakeTaskGateway([of([])], NEVER));

    // When
    await openCreationDialog();

    // Then
    const create = screen.getByRole('button', { name: 'Créer', hidden: true });
    expect((create as HTMLButtonElement).disabled).toBe(true);
  });

  it('given a title when I click create then the task is sent, the dialog closes and the list refreshes', async () => {
    // Given
    const created = aTask({ id: 'new', title: 'Fresh' });
    const gateway = new FakeTaskGateway([of([]), of([created])], of(created));
    await renderWith(gateway);
    await openCreationDialog();
    fireEvent.input(screen.getByLabelText('Titre'), { target: { value: 'Fresh' } });

    // When
    screen.getByRole('button', { name: 'Créer', hidden: true }).click();

    // Then
    expect(await screen.findByText('Fresh')).toBeTruthy();
    expect(gateway.createdDrafts).toEqual([{ title: 'Fresh', description: null }]);
    expect(document.querySelector('dialog')?.open).toBe(false);
  });

  it('given a server error when I create then its detail is shown and the dialog keeps my input', async () => {
    // Given
    const gateway = new FakeTaskGateway(
      [of([])],
      throwError(() => {
        return new Error('Title is too long');
      }),
    );
    await renderWith(gateway);
    await openCreationDialog();
    fireEvent.input(screen.getByLabelText('Titre'), { target: { value: 'Mine' } });

    // When
    screen.getByRole('button', { name: 'Créer', hidden: true }).click();

    // Then
    expect((await screen.findByText('Title is too long')).getAttribute('role')).toBe('alert');
    expect(document.querySelector('dialog')?.open).toBe(true);
    expect(screen.getByLabelText<HTMLInputElement>('Titre').value).toBe('Mine');
  });

  it('given the dialog is open when I click cancel then it closes without creating', async () => {
    // Given
    const gateway = new FakeTaskGateway([of([])], NEVER);
    await renderWith(gateway);
    await openCreationDialog();

    // When
    screen.getByRole('button', { name: 'Annuler', hidden: true }).click();

    // Then
    expect(await screen.findByRole('button', { name: 'Nouvelle tâche' })).toBeTruthy();
    expect(document.querySelector('dialog')?.open).toBe(false);
    expect(gateway.createdDrafts).toEqual([]);
  });

  it('given the dialog is open when I press escape then it closes without creating', async () => {
    // Given
    const gateway = new FakeTaskGateway([of([])], NEVER);
    await renderWith(gateway);
    await openCreationDialog();

    // When
    fireEvent(
      screen.getByRole('dialog', { hidden: true }),
      new Event('cancel', { cancelable: true }),
    );

    // Then
    await vi.waitFor(() => {
      expect(document.querySelector('dialog')?.open).toBe(false);
    });
    expect(gateway.createdDrafts).toEqual([]);
  });

  it('given a creation in flight when I click create again then only one task is sent and create is disabled', async () => {
    // Given
    const gateway = new FakeTaskGateway([of([])], NEVER);
    await renderWith(gateway);
    await openCreationDialog();
    fireEvent.input(screen.getByLabelText('Titre'), { target: { value: 'Once' } });
    const create = screen.getByRole<HTMLButtonElement>('button', { name: 'Créer', hidden: true });

    // When
    create.click();
    create.click();

    // Then
    expect(gateway.createdDrafts).toEqual([{ title: 'Once', description: null }]);
    await vi.waitFor(() => {
      expect(create.disabled).toBe(true);
    });
  });

  it('given a creation in flight when I cancel then its late response does not refresh the list', async () => {
    // Given
    const response = new Subject<Task>();
    const created = aTask({ id: 'late', title: 'Late' });
    const gateway = new FakeTaskGateway([of([]), of([created])], response);
    await renderWith(gateway);
    await openCreationDialog();
    fireEvent.input(screen.getByLabelText('Titre'), { target: { value: 'Late' } });
    screen.getByRole('button', { name: 'Créer', hidden: true }).click();
    screen.getByRole('button', { name: 'Annuler', hidden: true }).click();

    // When
    response.next(created);

    // Then
    expect(await screen.findByText('Aucune tâche')).toBeTruthy();
    expect(screen.queryByText('Late')).toBeNull();
  });
});
