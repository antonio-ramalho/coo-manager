import { Component, EventEmitter, Input, Output } from '@angular/core';
import { StatusPipe } from '../../../pipes/status/status.pipe';
import { CpfCnpjPipe } from '../../../pipes/documents/cpf-cnpj.pipe';
import { ButtonComponent } from '../../ui/button/button-component';
import { LucideMessageCircle, LucideSquarePen } from '@lucide/angular';

import { Status } from '../../../enums/status';

@Component({
  selector: 'app-person-details-header',
  imports: [StatusPipe, CpfCnpjPipe, ButtonComponent, LucideMessageCircle, LucideSquarePen],
  templateUrl: './person-details-header.html',
  styleUrl: './person-details-header.scss',
})
export class PersonDetailsHeaderComponent {
  readonly Status = Status;

  @Input() id!: number;
  @Input() name!: string;
  @Input() documentNumber!: string;
  @Input() status!: string;

  @Output() editClient = new EventEmitter<number>();

  onEditClient(event: Event): void {
    event.stopPropagation();
    this.editClient.emit(this.id);
  }
}
