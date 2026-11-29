import { Component, Input } from '@angular/core';
import { TranslocoPipe } from '@jsverse/transloco';
import { LucideCake, LucideMail, LucidePhone, LucideVenus } from '@lucide/angular';
import { DatePipe } from '@angular/common';
import { PhonePipe } from '../../../pipes/location/phone.pipe';
import { CpfCnpjPipe } from '../../../pipes/documents/cpf-cnpj.pipe';
import { GenderPipe } from '../../../pipes/text/gender.pipe';

@Component({
  selector: 'app-person-basic-info-card',
  imports: [
    TranslocoPipe,
    LucideCake,
    LucideMail,
    LucidePhone,
    LucideVenus,
    DatePipe,
    PhonePipe,
    CpfCnpjPipe,
    GenderPipe,
  ],
  templateUrl: './person-info.html',
  styleUrl: './person-info.scss',
})
export class PersonBasicInfoCardComponent {
  @Input() gender?: string | null;
  @Input() phone!: string;
  @Input() email!: string;
  @Input() dataLabel: string = 'Data de nascimento';
  @Input() dataValue!: string;
  @Input() documentLabel!: string;
  @Input() documentNumber!: string;
  @Input() personType!: string;
}
