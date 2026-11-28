import { NavSection } from '../models/nav-item.model';
import { Permission } from '../../shared/enums/permission.enum';

export const NAVIGATION_SECTIONS: NavSection[] = [
  {
    title: 'Menu Principal',
    titleKey: 'nav.mainMenu',
    items: [
      { label: 'Dashboard', labelKey: 'nav.dashboard', route: '/home/dashboard', iconName: 'dashboard' },
      { label: 'Logística', labelKey: 'nav.logistics', route: '/home/logistica', iconName: 'logistics', permission: Permission.LOGISTICS_READ },
      { label: 'Financeiro', labelKey: 'nav.financial', route: '/home/financeiro', iconName: 'financial', permission: Permission.FINANCIAL_READ },
    ],
  },
  {
    title: 'Vendas & Gestão',
    titleKey: 'nav.salesAndManagement',
    items: [
      { label: 'Clientes', labelKey: 'nav.clients', route: '/home/clientes', iconName: 'clients', permission: Permission.CLIENT_READ },
      { label: 'Vendas', labelKey: 'nav.sales', route: '/home/vendas', iconName: 'sales', permission: Permission.SALES_READ },
      { label: 'Insumos', labelKey: 'nav.inputs', route: '/home/insumos', iconName: 'inputs', permission: Permission.INPUT_READ },
    ],
  },
  {
    title: 'Administração',
    titleKey: 'nav.administration',
    items: [
      { label: 'Cooperativa', labelKey: 'nav.cooperative', route: '/home/cooperativa', iconName: 'cooperative', permission: Permission.COOPERATIVE_READ },
      { label: 'Funcionários', labelKey: 'nav.employees', route: '/home/funcionarios', iconName: 'employees', permission: Permission.USER_MANAGE },
    ],
  },
];
