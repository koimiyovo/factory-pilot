import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { HealthGateway } from '../application/health-gateway';

@Component({
  selector: 'app-health-badge',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<p role="status" class="mb-6 text-right text-xs text-slate-500">{{ label() }}</p>`,
})
export class HealthBadge {
  private readonly status = toSignal(inject(HealthGateway).currentStatus());

  protected readonly label = computed(() => {
    const status = this.status();
    if (status === undefined) {
      return 'Checking the service…';
    }
    return status === 'UP' ? 'Service up' : 'Service down';
  });
}
