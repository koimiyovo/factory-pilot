import { Observable, of } from 'rxjs';
import { HealthStatus } from '../domain/health-status';
import { HealthGateway } from './health-gateway';

export class FakeHealthGateway extends HealthGateway {
  constructor(private readonly status: HealthStatus) {
    super();
  }

  currentStatus(): Observable<HealthStatus> {
    return of(this.status);
  }
}
