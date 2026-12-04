import type { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: 'home',
    loadComponent: () => import('./home/home.page').then((m) => m.HomePage),
  },
  {
    path: '',
    redirectTo: 'home',
    pathMatch: 'full',
  },
  {
    path: 'autor',
    loadComponent: () => import('./autor/autor.page').then((m) => m.AutorPage),
  },
  {
    path: 'portfolio',
    loadComponent: () => import('./portfolio/portfolio.page').then((m) => m.PortfolioPage),
  },
  {
    path: 'videoclub',
    loadComponent: () => import('./videoclub/videoclub.page').then((m) => m.VideoclubPage),
  },
  {
    path: 'detalle/:id',
    loadComponent: () => import('./detalle/detalle.page').then((m) => m.DetallePage),
  },
];
