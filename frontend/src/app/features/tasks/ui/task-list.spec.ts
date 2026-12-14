import { fireEvent, render, screen, waitFor, within } from '@testing-library/angular';
import { NEVER, of, Subject, throwError } from 'rxjs';
import { FakeTaskGateway } from '../application/fake-task-gateway';
import { TaskGateway } from '../application/task-gateway';
import { Task } from '../domain/task';
import { TaskNotFoundError } from '../domain/task-not-found-error';
import { TaskList } from './task-list';

function aTask(overrides: Partial<Task>): Task {
  return {
    id: 'id',
    title: 'Title',
    description: null,
    createdAt: new Date('2026-01-01T00:00:00Z'),
    updatedAt: new Date('2026-01-01T00:00:00Z'),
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

async function openEditionDialog(title: string): Promise<void> {
  screen.getByRole('button', { name: new RegExp(`^${title}`) }).click();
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
    await renderWith(new FakeTaskGateway([of([older, newer])], NEVER, NEVER, NEVER));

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
    await renderWith(new FakeTaskGateway([of([task])], NEVER, NEVER, NEVER));

    // Then
    expect(screen.getByText('A very long description').classList).toContain('truncate');
  });

  it('given a task without description when the row renders then only the title is shown', async () => {
    // Given
    const task = aTask({ title: 'Only title', description: null });

    // When
    await renderWith(new FakeTaskGateway([of([task])], NEVER, NEVER, NEVER));

    // Then
    expect(screen.getByRole('button', { name: 'Only title' }).textContent.trim()).toBe(
      'Only title',
    );
  });

  it('given a completed task when the row renders then the done indicator is visible', async () => {
    // Given
    const task = aTask({ completedAt: new Date('2026-01-02') });

    // When
    await renderWith(new FakeTaskGateway([of([task])], NEVER, NEVER, NEVER));

    // Then
    expect(screen.getByText('terminée')).toBeTruthy();
  });

  it('given a task not completed when the row renders then no done indicator is shown', async () => {
    // Given
    const task = aTask({ completedAt: null });

    // When
    await renderWith(new FakeTaskGateway([of([task])], NEVER, NEVER, NEVER));

    // Then
    expect(screen.queryByText('terminée')).toBeNull();
  });

  it('given the list is being fetched when the screen renders then loading is visible', async () => {
    // Given
    const gateway = new FakeTaskGateway([NEVER], NEVER, NEVER, NEVER);

    // When
    await renderWith(gateway);

    // Then
    expect(screen.getByText('Chargement…')).toBeTruthy();
  });

  it('given no tasks when the screen renders then the empty message is visible', async () => {
    // Given
    const gateway = new FakeTaskGateway([of([])], NEVER, NEVER, NEVER);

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
      NEVER,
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
    await renderWith(new FakeTaskGateway([of([aTask({})])], NEVER, NEVER, NEVER));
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
    const gateway = new FakeTaskGateway([of([])], NEVER, NEVER, NEVER);

    // When
    await renderWith(gateway);

    // Then
    expect(screen.getByText('Aucune tâche')).toBeTruthy();
    expect(screen.getByRole('button', { name: 'Nouvelle tâche' })).toBeTruthy();
  });

  it('given an empty title when the dialog is open then create is disabled', async () => {
    // Given
    await renderWith(new FakeTaskGateway([of([])], NEVER, NEVER, NEVER));

    // When
    await openCreationDialog();

    // Then
    const create = screen.getByRole('button', { name: 'Créer', hidden: true });
    expect((create as HTMLButtonElement).disabled).toBe(true);
  });

  it('given a title when I click create then the task is sent, the dialog closes and the list refreshes', async () => {
    // Given
    const created = aTask({ id: 'new', title: 'Fresh' });
    const gateway = new FakeTaskGateway([of([]), of([created])], of(created), NEVER, NEVER);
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
      NEVER,
      NEVER,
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
    const gateway = new FakeTaskGateway([of([])], NEVER, NEVER, NEVER);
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
    const gateway = new FakeTaskGateway([of([])], NEVER, NEVER, NEVER);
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
    const gateway = new FakeTaskGateway([of([])], NEVER, NEVER, NEVER);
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
    const gateway = new FakeTaskGateway([of([]), of([created])], response, NEVER, NEVER);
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

  it('given a task in the list when I click its row then the dialog opens with its title, description and dates', async () => {
    // Given
    const task = aTask({
      title: 'Write',
      description: 'Draft',
      createdAt: new Date(2026, 0, 2, 3, 4),
      updatedAt: new Date(2026, 0, 3, 4, 5),
      completedAt: new Date(2026, 0, 4, 5, 6),
    });
    await renderWith(new FakeTaskGateway([of([task])], NEVER, NEVER, NEVER));

    // When
    await openEditionDialog('Write');

    // Then
    expect(screen.getByLabelText<HTMLInputElement>('Titre').value).toBe('Write');
    expect(screen.getByLabelText<HTMLTextAreaElement>('Description').value).toBe('Draft');
    const dialogText = document.querySelector('dialog')?.textContent;
    expect(dialogText).toContain('02/01/2026 03:04');
    expect(dialogText).toContain('03/01/2026 04:05');
    expect(dialogText).toContain('04/01/2026 05:06');
    expect(screen.getByRole('button', { name: 'Enregistrer', hidden: true })).toBeTruthy();
  });

  it('given the edition dialog when I change the title and save then the update is sent without confirmation, the dialog closes and the list refreshes', async () => {
    // Given
    const task = aTask({ id: 'a', title: 'Old' });
    const gateway = new FakeTaskGateway(
      [of([task]), of([aTask({ id: 'a', title: 'New' })])],
      NEVER,
      of(aTask({ id: 'a', title: 'New' })),
      NEVER,
    );
    await renderWith(gateway);
    await openEditionDialog('Old');
    fireEvent.input(screen.getByLabelText('Titre'), { target: { value: 'New' } });

    // When
    screen.getByRole('button', { name: 'Enregistrer', hidden: true }).click();

    // Then
    expect(await screen.findByText('New')).toBeTruthy();
    expect(gateway.updates).toEqual([{ id: 'a', draft: { title: 'New', description: null } }]);
    expect(document.querySelector('dialog')?.open).toBe(false);
  });

  it('given the edition dialog when the title is emptied then save is disabled', async () => {
    // Given
    await renderWith(new FakeTaskGateway([of([aTask({ title: 'Old' })])], NEVER, NEVER, NEVER));
    await openEditionDialog('Old');

    // When
    fireEvent.input(screen.getByLabelText('Titre'), { target: { value: '' } });

    // Then
    await vi.waitFor(() => {
      const save = screen.getByRole<HTMLButtonElement>('button', {
        name: 'Enregistrer',
        hidden: true,
      });
      expect(save.disabled).toBe(true);
    });
  });

  it('given a server error when I save then its detail is shown and the dialog keeps my input', async () => {
    // Given
    const gateway = new FakeTaskGateway(
      [of([aTask({ title: 'Old' })])],
      NEVER,
      throwError(() => {
        return new Error('Title is too long');
      }),
      NEVER,
    );
    await renderWith(gateway);
    await openEditionDialog('Old');
    fireEvent.input(screen.getByLabelText('Titre'), { target: { value: 'Mine' } });

    // When
    screen.getByRole('button', { name: 'Enregistrer', hidden: true }).click();

    // Then
    expect((await screen.findByText('Title is too long')).getAttribute('role')).toBe('alert');
    expect(document.querySelector('dialog')?.open).toBe(true);
    expect(screen.getByLabelText<HTMLInputElement>('Titre').value).toBe('Mine');
  });

  it('given a task deleted elsewhere when I save then the error is shown and the list is refreshed', async () => {
    // Given
    const gateway = new FakeTaskGateway(
      [of([aTask({ title: 'Gone' })]), of([])],
      NEVER,
      throwError(() => {
        return new TaskNotFoundError('Task not found');
      }),
      NEVER,
    );
    await renderWith(gateway);
    await openEditionDialog('Gone');

    // When
    screen.getByRole('button', { name: 'Enregistrer', hidden: true }).click();

    // Then
    expect(await screen.findByText('Task not found')).toBeTruthy();
    expect(await screen.findByText('Aucune tâche')).toBeTruthy();
  });

  it('given the edition dialog when I click cancel then it closes without saving', async () => {
    // Given
    const gateway = new FakeTaskGateway([of([aTask({ title: 'Old' })])], NEVER, NEVER, NEVER);
    await renderWith(gateway);
    await openEditionDialog('Old');

    // When
    screen.getByRole('button', { name: 'Annuler', hidden: true }).click();

    // Then
    await vi.waitFor(() => {
      expect(document.querySelector('dialog')?.open).toBe(false);
    });
    expect(gateway.updates).toEqual([]);
  });

  it('given the edition dialog when I press escape then it closes without saving', async () => {
    // Given
    const gateway = new FakeTaskGateway([of([aTask({ title: 'Old' })])], NEVER, NEVER, NEVER);
    await renderWith(gateway);
    await openEditionDialog('Old');

    // When
    fireEvent(
      screen.getByRole('dialog', { hidden: true }),
      new Event('cancel', { cancelable: true }),
    );

    // Then
    await vi.waitFor(() => {
      expect(document.querySelector('dialog')?.open).toBe(false);
    });
    expect(gateway.updates).toEqual([]);
  });

  it('given a row when I click its delete button then the confirmation opens with the title and the edition dialog stays closed', async () => {
    // Given
    await renderWith(new FakeTaskGateway([of([aTask({ title: 'Old' })])], NEVER, NEVER, NEVER));

    // When
    screen.getByRole('button', { name: 'Supprimer la tâche Old' }).click();

    // Then
    expect(await screen.findByRole('dialog', { name: 'Supprimer la tâche "Old" ?' })).toBeTruthy();
    expect(document.querySelectorAll('dialog[open]').length).toBe(1);
  });

  it('given the edition dialog when I click delete then the confirmation opens over it', async () => {
    // Given
    await renderWith(new FakeTaskGateway([of([aTask({ title: 'Old' })])], NEVER, NEVER, NEVER));
    await openEditionDialog('Old');

    // When
    screen.getByRole('button', { name: 'Supprimer', hidden: true }).click();

    // Then
    expect(
      await screen.findByRole('dialog', { name: 'Supprimer la tâche "Old" ?', hidden: true }),
    ).toBeTruthy();
    expect(document.querySelectorAll('dialog[open]').length).toBe(2);
  });

  it('given the confirmation when I confirm then the task is deleted, the dialogs close and the list refreshes', async () => {
    // Given
    const task = aTask({ id: 'a', title: 'Old' });
    const gateway = new FakeTaskGateway([of([task]), of([])], NEVER, NEVER, of(undefined));
    await renderWith(gateway);
    await openEditionDialog('Old');
    screen.getByRole('button', { name: 'Supprimer', hidden: true }).click();
    const confirmation = await screen.findByRole('dialog', {
      name: 'Supprimer la tâche "Old" ?',
      hidden: true,
    });

    // When
    within(confirmation).getByRole('button', { name: 'Supprimer', hidden: true }).click();

    // Then
    expect(await screen.findByText('Aucune tâche')).toBeTruthy();
    expect(gateway.deletedIds).toEqual(['a']);
    expect(document.querySelectorAll('dialog[open]').length).toBe(0);
  });

  it('given the confirmation when I click cancel then nothing is deleted', async () => {
    // Given
    const gateway = new FakeTaskGateway([of([aTask({ title: 'Old' })])], NEVER, NEVER, NEVER);
    await renderWith(gateway);
    screen.getByRole('button', { name: 'Supprimer la tâche Old' }).click();
    const confirmation = await screen.findByRole('dialog', { name: /^Supprimer/, hidden: true });

    // When
    within(confirmation).getByRole('button', { name: 'Annuler', hidden: true }).click();

    // Then
    await vi.waitFor(() => {
      expect(document.querySelectorAll('dialog[open]').length).toBe(0);
    });
    expect(gateway.deletedIds).toEqual([]);
  });

  it('given the confirmation when I press escape then nothing is deleted', async () => {
    // Given
    const gateway = new FakeTaskGateway([of([aTask({ title: 'Old' })])], NEVER, NEVER, NEVER);
    await renderWith(gateway);
    screen.getByRole('button', { name: 'Supprimer la tâche Old' }).click();
    const confirmation = await screen.findByRole('dialog', { name: /^Supprimer/, hidden: true });

    // When
    fireEvent(confirmation, new Event('cancel', { cancelable: true }));

    // Then
    await vi.waitFor(() => {
      expect(document.querySelectorAll('dialog[open]').length).toBe(0);
    });
    expect(gateway.deletedIds).toEqual([]);
  });

  it('given a deletion in flight when I try to cancel then the confirmation stays open', async () => {
    // Given
    const gateway = new FakeTaskGateway([of([aTask({ title: 'Old' })])], NEVER, NEVER, NEVER);
    await renderWith(gateway);
    screen.getByRole('button', { name: 'Supprimer la tâche Old' }).click();
    const confirmation = await screen.findByRole('dialog', { name: /^Supprimer/, hidden: true });
    within(confirmation).getByRole('button', { name: 'Supprimer', hidden: true }).click();
    await waitFor(() => {
      expect(
        within(confirmation)
          .getByRole('button', { name: 'Annuler', hidden: true })
          .hasAttribute('disabled'),
      ).toBe(true);
    });

    // When
    fireEvent(confirmation, new Event('cancel', { cancelable: true }));

    // Then
    await new Promise((resolve) => {
      setTimeout(resolve, 50);
    });
    expect(document.querySelectorAll('dialog[open]').length).toBe(1);
  });

  it('given a task deleted elsewhere when I confirm then the error is shown and the list is refreshed', async () => {
    // Given
    const gateway = new FakeTaskGateway(
      [of([aTask({ title: 'Gone' })]), of([])],
      NEVER,
      NEVER,
      throwError(() => {
        return new TaskNotFoundError('Task not found');
      }),
    );
    await renderWith(gateway);
    screen.getByRole('button', { name: 'Supprimer la tâche Gone' }).click();
    const confirmation = await screen.findByRole('dialog', { name: /^Supprimer/, hidden: true });

    // When
    within(confirmation).getByRole('button', { name: 'Supprimer', hidden: true }).click();

    // Then
    expect(await screen.findByText('Task not found')).toBeTruthy();
    expect(await screen.findByText('Aucune tâche')).toBeTruthy();
  });

  it('given a server error when I confirm then its detail is shown and the task stays in the list', async () => {
    // Given
    const gateway = new FakeTaskGateway(
      [of([aTask({ title: 'Kept' })])],
      NEVER,
      NEVER,
      throwError(() => {
        return new Error('Server exploded');
      }),
    );
    await renderWith(gateway);
    screen.getByRole('button', { name: 'Supprimer la tâche Kept' }).click();
    const confirmation = await screen.findByRole('dialog', { name: /^Supprimer/, hidden: true });

    // When
    within(confirmation).getByRole('button', { name: 'Supprimer', hidden: true }).click();

    // Then
    expect((await screen.findByText('Server exploded')).getAttribute('role')).toBe('alert');
    expect(screen.getByText('Kept')).toBeTruthy();
  });
});
