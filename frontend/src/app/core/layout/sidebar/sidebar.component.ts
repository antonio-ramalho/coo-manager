import { Component, EventEmitter, Input, Output } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { TranslocoPipe } from '@jsverse/transloco';
import {
  LucideBarcode,
  LucideBuilding,
  LucideChevronLeft,
  LucideChevronRight,
  LucideDollarSign,
  LucideLayoutDashboard,
  LucideShoppingCart,
  LucideTruck,
  LucideUserCheck,
  LucideUsers,
  LucideX,
} from '@lucide/angular';
import { NavSection } from '../../models/nav-item.model';
import { APP_CONFIG } from '../../constants/app.constants';

/**
 * Dumb Component responsável pela renderização da barra lateral de navegação.
 * Controlado inteiramente pelo AdminLayout via Inputs e Outputs.
 */
@Component({
  selector: 'app-sidebar',
  imports: [
    RouterLink,
    RouterLinkActive,
    TranslocoPipe,
    LucideChevronLeft,
    LucideChevronRight,
    LucideLayoutDashboard,
    LucideTruck,
    LucideDollarSign,
    LucideUsers,
    LucideShoppingCart,
    LucideBarcode,
    LucideBuilding,
    LucideUserCheck,
    LucideX,
  ],
  templateUrl: './sidebar.component.html',
  styleUrls: ['./sidebar.component.scss'],
})
export class SidebarComponent {
  @Input({ required: true }) sections: NavSection[] = [];
  @Input() collapsed = false;
  @Input() isMobile = false;

  @Output() toggleCollapse = new EventEmitter<void>();
  @Output() closeMobile = new EventEmitter<void>();

  readonly appConfig = APP_CONFIG;
  @Output() navigate = new EventEmitter<void>();

  onNavigate(): void {
    this.navigate.emit();
  }
}
