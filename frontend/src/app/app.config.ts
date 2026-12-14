import { provideHttpClient } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { HealthGateway } from './features/health/application/health-gateway';
import { HttpHealthGateway } from './features/health/infrastructure/http-health-gateway';
import { TaskGateway } from './features/tasks/application/task-gateway';
import { HttpTaskGateway } from './features/tasks/infrastructure/http-task-gateway';
import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(),
    { provide: HealthGateway, useClass: HttpHealthGateway },
    { provide: TaskGateway, useClass: HttpTaskGateway },
  ],
};
