import { ChangeDetectorRef, Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { BreakpointObserver } from '@angular/cdk/layout';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { map } from 'rxjs';

import { ImmersiveFormLayoutComponent } from '../../../../shared/components/layout/form-layouts/immersive-form-layout/immersive-form-layout.component';
import { ConfirmationDialogComponent } from '../../../../shared/components/feedback/confirmation-dialog/confirmation-dialog.component';
import { PersonForm } from '../../../../shared/components/forms/person-form/person-form-component';
import { NaturalPersonFormComponent } from '../../../../shared/components/forms/natural-person-form/natural-person-form-component';
import { JuridicPersonFormComponent } from '../../../../shared/components/forms/juridic-person-form/juridic-person-form-component';
import { AddressFormComponent } from '../../../../shared/components/forms/address-form/address-form-component';

import { PersonType } from '../../../../shared/enums/person-type';
import { ClientApiService } from '../../data/client-api.service';
import { ToastService } from '../../../../core/services/toast.service';
import { buildClientForm } from '../../forms/client-form.builder';
import { applyPersonTypeValidators } from '../../forms/person-type-rules';
import { Client, ClientPayload } from '../../models/client.model';

/**
 * Smart Component para cadastro e edição de clientes (Pessoa Física e Pessoa Jurídica).
 * Centraliza o fluxo de stepper e validações dinâmicas por estratégia.
 */
@Component({
  selector: 'app-client-form',
  imports: [
    ReactiveFormsModule,
    TranslocoPipe,
    ImmersiveFormLayoutComponent,
    ConfirmationDialogComponent,
    PersonForm,
    NaturalPersonFormComponent,
    JuridicPersonFormComponent,
    AddressFormComponent,
  ],
  templateUrl: './client-form.component.html',
  styleUrl: './client-form.component.scss',
})
export class ClientFormComponent implements OnInit {
  private readonly transloco = inject(TranslocoService);
  private readonly fb = inject(FormBuilder);
  private readonly clientService = inject(ClientApiService);
  private readonly toastService = inject(ToastService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly breakpointObserver = inject(BreakpointObserver);
  private readonly cdr = inject(ChangeDetectorRef);

  readonly isExitConfirmOpen = signal(false);

  readonly isDesktop = toSignal(
    this.breakpointObserver.observe('(min-width: 768px)').pipe(map((result) => result.matches)),
    { initialValue: true },
  );

  readonly PersonType = PersonType;
  readonly masterForm: FormGroup = buildClientForm(this.fb);

  currentPage = 1;
  readonly totalSteps = 3;
  stepLabels: string[] = [];

  readonly isSubmitting = signal(false);
  isEditing = false;
  clientId: number | null = null;

  get basicInfoGroup(): FormGroup {
    return this.masterForm.get('basicInfo') as FormGroup;
  }

  get addressGroup(): FormGroup {
    return this.masterForm.get('address') as FormGroup;
  }

  get specificDataGroup(): FormGroup {
    return this.masterForm.get('specificData') as FormGroup;
  }

  get personType(): PersonType {
    return this.basicInfoGroup.get('personType')?.value;
  }

  get isCurrentStepInvalid(): boolean {
    if (this.currentPage === 1) return this.basicInfoGroup.invalid;
    if (this.currentPage === 2) return this.specificDataGroup.invalid;
    return this.addressGroup.invalid;
  }

  ngOnInit(): void {
    this.stepLabels = [
      this.transloco.translate('clients.form.stepBasic'),
      this.transloco.translate('clients.form.stepSpecific'),
      this.transloco.translate('clients.form.stepAddress'),
    ];
    this.setupDynamicValidations();
    this.checkIfIsEditing();
  }

  private setupDynamicValidations(): void {
    applyPersonTypeValidators(this.specificDataGroup, PersonType.NATURAL);

    this.basicInfoGroup
      .get('personType')
      ?.valueChanges.pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((type: PersonType) => {
        this.specificDataGroup.reset();
        applyPersonTypeValidators(this.specificDataGroup, type);
      });
  }

  onNext(): void {
    if (this.currentPage < this.totalSteps) {
      this.currentPage++;
    } else {
      this.save();
    }
  }

  nextPage(): void {
    this.onNext();
  }

  backPage(): void {
    if (this.currentPage > 1) {
      this.currentPage--;
    }
  }

  cancel(): void {
    if (this.masterForm.dirty) {
      this.isExitConfirmOpen.set(true);
    } else {
      void this.router.navigate(['/home/clientes/gestao']);
    }
  }

  confirmExit(): void {
    this.isExitConfirmOpen.set(false);
    void this.router.navigate(['/home/clientes/gestao']);
  }

  save(): void {
    if (this.masterForm.invalid) {
      this.masterForm.markAllAsTouched();
      this.toastService.showError('Preencha todos os campos obrigatórios corretamente.');
      return;
    }

    this.isSubmitting.set(true);
    const rawValues = this.masterForm.getRawValue();

    const isNatural = rawValues.basicInfo.personType === PersonType.NATURAL;
    const payload: ClientPayload = isNatural
      ? {
          ...rawValues.basicInfo,
          address: rawValues.address,
          cpf: rawValues.specificData.cpf,
          birthDate: rawValues.specificData.birthDate,
          gender: rawValues.specificData.gender,
        }
      : {
          ...rawValues.basicInfo,
          address: rawValues.address,
          cnpj: rawValues.specificData.cnpj,
          tradeName: rawValues.specificData.tradeName,
          foundationDate: rawValues.specificData.foundationDate,
        };

    const request$ = this.isEditing && this.clientId
      ? this.clientService.update(this.clientId, payload)
      : this.clientService.insert(payload);

    const successMessage = this.isEditing
      ? 'Cliente atualizado com sucesso!'
      : 'Cliente cadastrado com sucesso!';

    request$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.isSubmitting.set(false);
        this.toastService.showSuccess(successMessage);
        void this.router.navigate(['/home/clientes/gestao']);
      },
      error: () => {
        this.isSubmitting.set(false);
        this.cdr.markForCheck();
      },
    });
  }

  private checkIfIsEditing(): void {
    const idParam = this.route.snapshot.paramMap.get('id');

    if (idParam) {
      this.isEditing = true;
      this.clientId = Number(idParam);

      this.clientService.findById(this.clientId).subscribe({
        next: (client: Client) => {
          this.populateForm(client);
        },
        error: () => {
          this.toastService.showError('Erro ao carregar dados do cliente.');
        },
      });
    }
  }

  private populateForm(client: Client): void {
    const isNatural = client.personType === PersonType.NATURAL;

    this.masterForm.patchValue({
      basicInfo: {
        legalName: client.legalName,
        email: client.email,
        phone: client.phone,
        personType: client.personType,
      },
      address: client.address,
      specificData: {
        cpf: isNatural ? client.cpf : null,
        cnpj: isNatural ? null : client.cnpj,
        birthDate: isNatural ? client.birthDate : null,
        foundationDate: isNatural ? null : client.foundationDate,
        gender: isNatural ? client.gender : null,
        tradeName: isNatural ? null : client.tradeName,
      },
    });

    this.masterForm.get('basicInfo.personType')?.disable();
    this.masterForm.get('specificData.cpf')?.disable();
    this.masterForm.get('specificData.cnpj')?.disable();
  }
}
