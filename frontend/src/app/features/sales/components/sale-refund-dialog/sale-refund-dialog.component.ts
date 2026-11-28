import { Component, EventEmitter, Input, Output, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { TranslocoPipe } from '@jsverse/transloco';
import { LucideAlertTriangle } from '@lucide/angular';
import { BaseModalComponent } from '../../../../shared/components/feedback/base-modal/base-modal.component';
import { ButtonComponent } from '../../../../shared/components/ui/button/button-component';

@Component({
  selector: 'app-sale-refund-dialog',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    TranslocoPipe,
    BaseModalComponent,
    ButtonComponent,
    LucideAlertTriangle,
  ],
  templateUrl: './sale-refund-dialog.component.html',
  styleUrls: ['./sale-refund-dialog.component.scss'],
})
export class SaleRefundDialogComponent {
  @Input() isOpen = false;
  @Input() saleId: number | null = null;
  @Input() set loading(value: boolean) {
    this._loading = value;
    if (value) {
      this.form.controls.reason.disable({ emitEvent: false });
    } else {
      this.form.controls.reason.enable({ emitEvent: false });
    }
  }
  get loading(): boolean {
    return this._loading;
  }
  private _loading = false;

  @Output() confirm = new EventEmitter<{ id: number; reason: string }>();
  @Output() close = new EventEmitter<void>();

  readonly form = new FormGroup({
    reason: new FormControl<string>('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(10)],
    }),
  });

  get reasonControl(): FormControl<string> {
    return this.form.controls.reason;
  }

  get charCount(): number {
    return this.reasonControl.value ? this.reasonControl.value.trim().length : 0;
  }

  get isValid(): boolean {
    return this.form.valid && this.charCount >= 10;
  }

  onClose(): void {
    if (!this.loading) {
      this.form.reset();
      this.close.emit();
    }
  }

  onSubmit(): void {
    if (this.isValid && this.saleId && !this.loading) {
      this.confirm.emit({
        id: this.saleId,
        reason: this.reasonControl.value.trim(),
      });
      this.form.reset();
    }
  }
}
