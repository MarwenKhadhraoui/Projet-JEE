import { inject, provideAppInitializer } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter, Router, Routes, withHashLocation, withInMemoryScrolling } from '@angular/router';
import { Api } from './app/core/api';
import { Page, TITLES } from './app/core/models';
import { LoginPage } from './app/features/login';
import { Home } from './app/features/home';
import { Planning } from './app/features/planning';
import { RegistryPage } from './app/features/registry';
import { Profile } from './app/features/profile';
import { App } from './app/app';

const routes: Routes = [
  {
    path: 'connexion',
    component: LoginPage,
    title: 'Connexion · GLSI Hotel',
    canActivate: [
      () => {
        const a = inject(Api);
        return a.user() ? inject(Router).parseUrl('/' + a.pages()[0]) : true;
      },
    ],
  },
  ...(Object.keys(TITLES) as Page[]).map((key) => ({
    path: key,
    title: TITLES[key] + ' · GLSI Hotel',
    data: { key },
    component:
      key === 'accueil' ? Home : key === 'planning' ? Planning : key === 'profil' ? Profile : RegistryPage,
    canActivate: [
      () => {
        const api = inject(Api);
        return api.pages().includes(key) || inject(Router).parseUrl('/' + (api.pages()[0] || 'connexion'));
      },
    ],
  })),
  { path: '**', redirectTo: 'accueil' },
];
bootstrapApplication(App, {
  providers: [
    provideHttpClient(),
    provideRouter(routes, withHashLocation(), withInMemoryScrolling({ scrollPositionRestoration: 'top' })),
    provideAppInitializer(() => inject(Api).restore()),
  ],
}).catch((err) => console.error(err));
