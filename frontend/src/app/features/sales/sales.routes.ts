import { Routes } from '@angular/router';
import { SalesShellComponent } from './pages/sales-shell/sales-shell.component';
import { permissionGuard } from '../../core/guards/permission.guard';
import { Permission } from '../../shared/enums/permission.enum';

export const SALES_ROUTES: Routes = [
  {
    path: '',
    component: SalesShellComponent,
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./pages/sales-page/sales-page.component').then((m) => m.SalesPageComponent),
        canActivate: [permissionGuard],
        data: { permission: Permission.SALES_READ },
      },
      {
        path: 'cadastro',
        redirectTo: '/vendas/nova',
        pathMatch: 'full',
      },
      {
        path: 'estatisticas',
        loadComponent: () =>
          import('./pages/sales-dashboard/sales-dashboard.component').then(
            (m) => m.SalesDashboardComponent,
          ),
        canActivate: [permissionGuard],
        data: { permission: Permission.SALES_READ },
      },
    ],
  },
];
