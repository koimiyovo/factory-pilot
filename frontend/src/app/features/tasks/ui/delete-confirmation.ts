import {
  afterNextRender,
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  input,
  output,
  viewChild,
} from '@angular/core';

@Component({
  selector: 'app-delete-confirmation',
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './delete-confirmation.html',
})
export class DeleteConfirmation {
  readonly taskTitle = input.required<string>();
  readonly errorMessage = input.required<string | null>();
  readonly isDeleting = input.required<boolean>();
  readonly confirmed = output();
  readonly cancelled = output();

  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  constructor() {
    afterNextRender(() => {
      this.dialog().nativeElement.showModal();
    });
  }

  protected cancel(event: Event): void {
    event.preventDefault();
    if (this.isDeleting()) {
      return;
    }
    this.cancelled.emit();
  }
}
