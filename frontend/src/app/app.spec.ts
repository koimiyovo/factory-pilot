import { render, screen } from '@testing-library/angular';
import { App } from './app';
import { FakeHealthGateway } from './features/health/application/fake-health-gateway';
import { HealthGateway } from './features/health/application/health-gateway';

describe('App', () => {
  it('given a reachable service when the app renders then it shows the service status', async () => {
    // Given
    const gateway = new FakeHealthGateway('UP');

    // When
    await render(App, { providers: [{ provide: HealthGateway, useValue: gateway }] });

    // Then
    expect(screen.getByRole('status').textContent).toBe('Service up');
  });
});
