import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { TranslocoPipe } from '@jsverse/transloco';
import { LucideArrowLeft, LucideCheck } from '@lucide/angular';
import { AuthService } from '../../../../../core/services/auth.service';
import { ButtonComponent } from '../../../ui/button/button-component';

@Component({
  selector: 'app-immersive-form-layout',
  standalone: true,
  imports: [
    CommonModule,
    TranslocoPipe,
    ButtonComponent,
    LucideArrowLeft,
    LucideCheck,
  ],
  templateUrl: './immersive-form-layout.component.html',
  styleUrls: ['./immersive-form-layout.component.scss'],
})
export class ImmersiveFormLayoutComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly currentUser = this.authService.currentUser;

  @Input({ required: true }) title!: string;
  @Input() subtitle?: string;
  @Input() steps: string[] = [];
  @Input() currentStep: number = 1;
  @Input() isSubmitting: boolean = false;
  @Input() nextDisabled: boolean = false;
  @Input() submitDisabled: boolean = false;
  @Input() showActions: boolean = true;
  @Input() backRoute?: string;

  @Output() next = new EventEmitter<void>();
  @Output() back = new EventEmitter<void>();
  @Output() finish = new EventEmitter<void>();
  @Output() cancel = new EventEmitter<void>();

  onNext(): void {
    if (this.steps.length > 0 && this.currentStep < this.steps.length) {
      this.next.emit();
    } else if (this.finish.observed) {
      this.finish.emit();
    } else {
      this.next.emit();
    }
  }

  onCancel(): void {
    if (this.cancel.observed) {
      this.cancel.emit();
    } else if (this.backRoute) {
      void this.router.navigateByUrl(this.backRoute);
    } else {
      window.history.back();
    }
  }
}
