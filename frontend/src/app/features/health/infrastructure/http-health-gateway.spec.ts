import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { HttpHealthGateway } from './http-health-gateway';

describe('HttpHealthGateway', () => {
  it('given the API reports up when reading the current status then it is up', async () => {
    // Given
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), HttpHealthGateway],
    });
    const gateway = TestBed.inject(HttpHealthGateway);
    const http = TestBed.inject(HttpTestingController);

    // When
    const status = firstValueFrom(gateway.currentStatus());
    http.expectOne('/api/v1/status').flush({ status: 'UP' });

    // Then
    expect(await status).toBe('UP');
  });
});
