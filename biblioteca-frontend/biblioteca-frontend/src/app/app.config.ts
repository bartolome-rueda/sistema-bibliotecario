import { ApplicationConfig, inject, provideAppInitializer } from '@angular/core';
import { provideRouter } from '@angular/router';
import {
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';

import { routes } from './app.routes';
import { authInterceptor } from './core/interceptors/auth.interceptor';
import { AuthService } from './features/services/auth.service';
import { RolesService } from './features/services/roles.service';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideAppInitializer(() => {
      inject(AuthService);
      return inject(RolesService).restaurarSesion();
    }),

    provideHttpClient(
      withInterceptors([
        authInterceptor
      ])
    )
  ]
};