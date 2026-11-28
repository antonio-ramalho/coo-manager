import { Component, Input } from '@angular/core';
import { AbstractControl } from '@angular/forms';
import { TranslocoPipe } from '@jsverse/transloco';

@Component({
  selector: 'app-input-error',
  standalone: true,
  imports: [TranslocoPipe],
  templateUrl: './input-error-component.html',
})
export class InputErrorComponent {
  @Input({ required: true }) control!: AbstractControl | null;
}
