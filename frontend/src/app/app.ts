import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { HealthBadge } from './features/health/ui/health-badge';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, HealthBadge],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './app.html',
})
export class App {}
