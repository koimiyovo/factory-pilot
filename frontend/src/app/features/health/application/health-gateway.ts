import { Observable } from 'rxjs';
import { HealthStatus } from '../domain/health-status';

export abstract class HealthGateway {
  abstract currentStatus(): Observable<HealthStatus>;
}
