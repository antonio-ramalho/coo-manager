import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { ButtonComponent } from '../../ui/button/button-component';
import { LucideArrowRight } from '@lucide/angular';
import { ActionMenuComponent } from '../../ui/action-menu/action-menu.component';
import { ActionMenuItem } from '../../ui/action-menu/action-menu-item.model';

@Component({
  selector: 'app-generic-card-list-component',
  imports: [ButtonComponent, LucideArrowRight, ActionMenuComponent, TranslocoPipe],
  standalone: true,
  templateUrl: './generic-card-list-component.html',
})
export class GenericCardListComponent {
  private readonly translocoService = inject(TranslocoService);

  @Input() id!: number;
  @Input() title!: string;
  @Input() subtitle!: string;
  @Input() status!: boolean;

  @Output() edit = new EventEmitter<number>();
  @Output() deactivate = new EventEmitter<number>();
  @Output() showDetails = new EventEmitter<number>();
  @Output() activate = new EventEmitter<number>();

  getMenuItems(): ActionMenuItem[] {
    const items: ActionMenuItem[] = [
      {
        label: this.translocoService.translate('common.actions.edit'),
        action: () => this.edit.emit(this.id),
      },
    ];

    if (this.status) {
      items.push({
        label: this.translocoService.translate('common.actions.deactivate'),
        danger: true,
        dividerAbove: true,
        action: () => this.deactivate.emit(this.id),
      });
    } else {
      items.push({
        label: this.translocoService.translate('common.actions.activate'),
        success: true,
        dividerAbove: true,
        action: () => this.activate.emit(this.id),
      });
    }

    return items;
  }

  onShowDetails(event: Event) {
    event.stopPropagation();
    this.showDetails.emit(this.id);
  }
}
