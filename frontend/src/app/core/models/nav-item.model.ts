import { Permission } from '../../shared/enums/permission.enum';

export interface NavItem {
  label: string;
  labelKey?: string;
  route: string;
  iconName:
  | 'dashboard'
  | 'logistics'
  | 'financial'
  | 'clients'
  | 'sales'
  | 'inputs'
  | 'cooperative'
  | 'employees';
  permission?: Permission | string;
  permissions?: (Permission | string)[];
}

export interface NavSection {
  title: string;
  titleKey?: string;
  items: NavItem[];
}
