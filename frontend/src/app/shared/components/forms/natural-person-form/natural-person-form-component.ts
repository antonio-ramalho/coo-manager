import { Component, Input } from '@angular/core';
import { FormGroup, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { TranslocoPipe } from '@jsverse/transloco';
import { NgxMaskDirective } from 'ngx-mask';
import { Gender } from '../../../enums/gender';
import { GenderPipe } from '../../../pipes/text/gender.pipe';
import { DateInputComponent } from '../date-input/date-input.component';
import { InputErrorComponent } from '../input-error/input-error-component';

@Component({
  selector: 'app-natural-person-form-component',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    TranslocoPipe,
    NgxMaskDirective,
    DateInputComponent,
    GenderPipe,
    InputErrorComponent,
  ],
  templateUrl: './natural-person-form-component.html',
})
export class NaturalPersonFormComponent {
  @Input({ required: true }) group!: FormGroup;

  genderOptions = Object.values(Gender);
}
