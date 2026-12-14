import { DatePipe } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  effect,
  ElementRef,
  input,
  output,
  signal,
  viewChild,
} from '@angular/core';
import { Task } from '../domain/task';
import { TaskDraft } from '../domain/task-draft';

@Component({
  selector: 'app-task-dialog',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [DatePipe],
  templateUrl: './task-dialog.html',
})
export class TaskDialog {
  readonly heading = input.required<string>();
  readonly submitLabel = input.required<string>();
  readonly errorMessage = input.required<string | null>();
  readonly task = input.required<Task | null>();
  readonly isOpen = input.required<boolean>();
  readonly isSubmitting = input.required<boolean>();
  readonly submitted = output<TaskDraft>();
  readonly cancelled = output();
  readonly deletionRequested = output();

  protected readonly title = signal('');
  protected readonly description = signal('');

  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  constructor() {
    effect(() => {
      this.synchronizeDialog(this.isOpen());
    });
  }

  protected submit(): void {
    const description = this.description().trim();
    this.submitted.emit({
      title: this.title().trim(),
      description: description === '' ? null : description,
    });
  }

  protected cancel(event: Event): void {
    event.preventDefault();
    this.cancelled.emit();
  }

  protected hasNoTitle(): boolean {
    return this.title().trim() === '';
  }

  private synchronizeDialog(shouldBeOpen: boolean): void {
    const dialog = this.dialog().nativeElement;
    if (shouldBeOpen && !dialog.open) {
      this.title.set(this.task()?.title ?? '');
      this.description.set(this.task()?.description ?? '');
      dialog.showModal();
    } else if (!shouldBeOpen && dialog.open) {
      dialog.close();
    }
  }
}
