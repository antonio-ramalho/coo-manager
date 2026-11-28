import { Routes } from '@angular/router';
import { ClientsShellComponent } from './pages/clients-shell/clients-shell.component';
import { ClientsManagementComponent } from './pages/clients-management/clients-management.component';
import { ClientsDashboardComponent } from './pages/clients-dashboard/clients-dashboard.component';
import { permissionGuard } from '../../core/guards/permission.guard';
import { Permission } from '../../shared/enums/permission.enum';

export const CLIENTS_ROUTES: Routes = [
  {
    path: '',
    component: ClientsShellComponent,
    children: [
      { path: '', redirectTo: 'gestao', pathMatch: 'full' },
      {
        path: 'gestao',
        component: ClientsManagementComponent,
        canActivate: [permissionGuard],
        data: { permission: Permission.CLIENT_READ },
      },
      {
        path: 'cadastro',
        redirectTo: '/clientes/novo',
        pathMatch: 'full',
      },
      {
        path: 'editar/:id',
        redirectTo: '/clientes/editar/:id',
        pathMatch: 'full',
      },
      {
        path: 'estatisticas',
        component: ClientsDashboardComponent,
        canActivate: [permissionGuard],
        data: { permission: Permission.CLIENT_READ },
      },
    ],
  },
];
