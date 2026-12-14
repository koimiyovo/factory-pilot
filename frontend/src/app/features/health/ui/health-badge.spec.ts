import { render, screen } from '@testing-library/angular';
import { FakeHealthGateway } from '../application/fake-health-gateway';
import { HealthGateway } from '../application/health-gateway';
import { HealthBadge } from './health-badge';

describe('HealthBadge', () => {
  it('given the service is up when the badge renders then it says the service is up', async () => {
    // Given
    const gateway = new FakeHealthGateway('UP');

    // When
    await render(HealthBadge, { providers: [{ provide: HealthGateway, useValue: gateway }] });

    // Then
    expect(screen.getByRole('status').textContent).toBe('Service up');
  });

  it('given the service is down when the badge renders then it says the service is down', async () => {
    // Given
    const gateway = new FakeHealthGateway('DOWN');

    // When
    await render(HealthBadge, { providers: [{ provide: HealthGateway, useValue: gateway }] });

    // Then
    expect(screen.getByRole('status').textContent).toBe('Service down');
  });
});
