import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { HealthResponse } from '../../../../generated/api';
import { HealthGateway } from '../application/health-gateway';
import { HealthStatus } from '../domain/health-status';

@Injectable()
export class HttpHealthGateway extends HealthGateway {
  private readonly http = inject(HttpClient);

  override currentStatus(): Observable<HealthStatus> {
    return this.http.get<HealthResponse>('/api/v1/status').pipe(
      map((response) => {
        return response.status;
      }),
    );
  }
}
