import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { BreakpointObserver } from '@angular/cdk/layout';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { map, Observable } from 'rxjs';
import { ClientApiService } from '../../../clients/data/client-api.service';
import { InputBatchApiService } from '../../../inputs/data/input-batch-api.service';
import { ClientSummary } from '../../../clients/models/client.model';
import { InputBatchTableItem } from '../../../inputs/models/input-batch.model';
import { Status } from '../../../../shared/enums/status';
import { MeasureUnit } from '../../../../shared/enums/measure-unit';
import { PaymentCondition, PAYMENT_CONDITION_LABELS } from '../../../../shared/enums/payment-condition.enum';
import { PaymentMethod, PAYMENT_METHOD_LABELS } from '../../../../shared/enums/payment-method.enum';
import { ToastService } from '../../../../core/services/toast.service';
import { ImmersiveFormLayoutComponent } from '../../../../shared/components/layout/form-layouts/immersive-form-layout/immersive-form-layout.component';
import { ConfirmationDialogComponent } from '../../../../shared/components/feedback/confirmation-dialog/confirmation-dialog.component';
import { SearchableSelectComponent } from '../../../../shared/components/forms/searchable-select/searchable-select.component';
import { InputErrorComponent } from '../../../../shared/components/forms/input-error/input-error-component';
import { formatDocument } from '../../../../shared/utils/document-format';
import { buildSalesForm, buildSalesItemForm, SalesForm } from '../../forms/sales-form.builder';
import { SaleClientStepComponent } from '../../components/sale-client-step/sale-client-step.component';
import { SaleCartStepComponent } from '../../components/sale-cart-step/sale-cart-step.component';
import { SalePaymentStepComponent } from '../../components/sale-payment-step/sale-payment-step.component';
import {
  SaleConfirmationDialogComponent,
  SaleConfirmationItem,
} from '../../components/sale-confirmation-dialog/sale-confirmation-dialog.component';
import { SalesApiService } from '../../data/sales-api.service';
import { SaleClientPreview, SalesInsertDto } from '../../models/sales-transaction.model';

@Component({
  selector: 'app-new-sale',
  standalone: true,
  imports: [
    CommonModule,
    CurrencyPipe,
    ReactiveFormsModule,
    TranslocoPipe,
    ImmersiveFormLayoutComponent,
    ConfirmationDialogComponent,
    SearchableSelectComponent,
    InputErrorComponent,
    SaleClientStepComponent,
    SaleCartStepComponent,
    SalePaymentStepComponent,
    SaleConfirmationDialogComponent,
  ],
  templateUrl: './new-sale.component.html',
  styleUrl: './new-sale.component.scss',
})
export class NewSaleComponent implements OnInit {
  private readonly transloco = inject(TranslocoService);
  private readonly fb = inject(FormBuilder);
  private readonly clientApiService = inject(ClientApiService);
  private readonly batchApiService = inject(InputBatchApiService);
  private readonly salesApiService = inject(SalesApiService);
  private readonly toastService = inject(ToastService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly breakpointObserver = inject(BreakpointObserver);

  readonly isDesktop = toSignal(
    this.breakpointObserver.observe('(min-width: 768px)').pipe(map((result) => result.matches)),
    { initialValue: true },
  );

  readonly salesForm: FormGroup<SalesForm> = buildSalesForm(this.fb);
  readonly currentStep = signal<'client' | 'cart' | 'payment'>('client');
  readonly selectedClientPreview = signal<SaleClientPreview | null>(null);
  readonly isLoadingClientDetails = signal<boolean>(false);
  readonly totalSaleValue = signal<number>(0);

  stepLabels: string[] = [];
  currentPage = 1;

  readonly isSubmitting = signal<boolean>(false);
  readonly isDialogOpen = signal<boolean>(false);
  readonly isExitConfirmOpen = signal<boolean>(false);

  confirmationClientName = '';
  confirmationClientDoc = '';
  confirmationPaymentCondition = '';
  confirmationPaymentMethod = '';
  confirmationItems: SaleConfirmationItem[] = [];

  get isCurrentStepInvalid(): boolean {
    if (this.currentPage === 1) {
      return !this.salesForm.controls.personId.valid;
    }
    if (this.currentPage === 2) {
      return this.salesForm.controls.items.length === 0 || this.salesForm.controls.items.invalid;
    }
    return this.salesForm.invalid;
  }

  get isSubmitDisabled(): boolean {
    return this.salesForm.invalid || this.salesForm.controls.items.length === 0;
  }

  ngOnInit(): void {
    this.stepLabels = [
      this.transloco.translate('sales.wizard.stepClient'),
      this.transloco.translate('sales.wizard.stepCart'),
      this.transloco.translate('sales.wizard.stepPayment'),
    ];
    this.setupRealTimeCalculations();
  }

  private setupRealTimeCalculations(): void {
    this.salesForm.controls.items.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        let grandTotal = 0;

        for (const itemGroup of this.salesForm.controls.items.controls) {
          const qty = itemGroup.get('quantity')?.value ?? 0;
          const unitPrice = itemGroup.get('unitPrice')?.value ?? 0;
          const itemTotal = Number((qty * unitPrice).toFixed(2));

          if (itemGroup.get('totalPrice')?.value !== itemTotal) {
            itemGroup.get('totalPrice')?.setValue(itemTotal, { emitEvent: false });
          }

          grandTotal += itemTotal;
        }

        this.totalSaleValue.set(Number(grandTotal.toFixed(2)));
      });
  }

  searchClientsFn = (term: string): Observable<ClientSummary[]> => {
    return this.clientApiService.findAllPaged(0, 20, term).pipe(
      map((page) => page.content.filter((c) => c.status === Status.ACTIVE)),
    );
  };

  searchBatchesFn = (term: string): Observable<InputBatchTableItem[]> => {
    return this.batchApiService.findPaged(0, 20, term, true).pipe(
      map((page) => page.content),
    );
  };

  clientLabelFormatter = (client: ClientSummary): string => {
    return `${client.legalName} (${formatDocument(client.documentNumber)})`;
  };

  onClientSelected(clientSummary: ClientSummary | null): void {
    if (!clientSummary) {
      this.selectedClientPreview.set(null);
      this.salesForm.controls.personId.setValue(null);
      return;
    }

    this.salesForm.controls.personId.setValue(clientSummary.id);
    this.isLoadingClientDetails.set(true);

    this.clientApiService
      .findById(clientSummary.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (fullClient) => {
          const birthDate =
            'birthDate' in fullClient
              ? fullClient.birthDate
              : 'foundationDate' in fullClient
                ? fullClient.foundationDate
                : undefined;

          this.selectedClientPreview.set({
            id: fullClient.id,
            legalName: fullClient.legalName,
            documentNumber: clientSummary.documentNumber,
            birthDate: birthDate,
            status: fullClient.status,
          });
          this.isLoadingClientDetails.set(false);
        },
        error: () => {
          this.isLoadingClientDetails.set(false);
        },
      });
  }

  onBatchSelected(batch: InputBatchTableItem | null): void {
    if (!batch) {
      return;
    }
    const existingIndex = this.salesForm.controls.items.controls.findIndex(
      (ctrl) => ctrl.get('batchId')?.value === batch.id,
    );

    if (existingIndex >= 0) {
      const existingCtrl = this.salesForm.controls.items.at(existingIndex);
      const currentQty = existingCtrl.get('quantity')?.value ?? 0;
      const availableStock = existingCtrl.get('availableStock')?.value ?? 0;
      const nextQty = Math.min(currentQty + 1, availableStock);
      existingCtrl.get('quantity')?.setValue(nextQty);
      return;
    }

    const itemForm = buildSalesItemForm(this.fb, {
      batchId: batch.id,
      productName: batch.productName,
      batchCode: batch.batchCode,
      availableStock: batch.currentQuantity,
      unitPrice: batch.unitPrice ?? 0,
      measureUnit: batch.measureUnit ?? MeasureUnit.UNIT,
      quantity: 1,
      totalPrice: batch.unitPrice ?? 0,
    });

    this.salesForm.controls.items.push(itemForm);
  }

  onRemoveItem(index: number): void {
    this.salesForm.controls.items.removeAt(index);
  }

  nextPage(): void {
    if (this.currentPage === 1) {
      if (!this.salesForm.controls.personId.valid) {
        this.salesForm.controls.personId.markAsTouched();
        return;
      }
      this.currentPage = 2;
      this.currentStep.set('cart');
      return;
    }

    if (this.currentPage === 2) {
      if (this.salesForm.controls.items.length === 0 || this.salesForm.controls.items.invalid) {
        this.salesForm.controls.items.markAllAsTouched();
        return;
      }
      this.currentPage = 3;
      this.currentStep.set('payment');
      return;
    }

    if (this.currentPage === 3) {
      this.openConfirmationDialog();
    }
  }

  backPage(): void {
    if (this.currentPage === 3) {
      this.currentPage = 2;
      this.currentStep.set('cart');
      return;
    }
    if (this.currentPage === 2) {
      this.currentPage = 1;
      this.currentStep.set('client');
    }
  }

  cancel(): void {
    if (this.salesForm.dirty || this.salesForm.controls.items.length > 0) {
      this.isExitConfirmOpen.set(true);
    } else {
      void this.router.navigate(['/home/vendas']);
    }
  }

  confirmExit(): void {
    this.isExitConfirmOpen.set(false);
    void this.router.navigate(['/home/vendas']);
  }

  openConfirmationDialog(): void {
    if (this.salesForm.invalid || this.salesForm.controls.items.length === 0) {
      this.salesForm.markAllAsTouched();
      return;
    }

    const raw = this.salesForm.getRawValue();
    this.confirmationClientName = this.selectedClientPreview()?.legalName ?? 'Cliente selecionado';
    this.confirmationClientDoc = this.selectedClientPreview()?.documentNumber ?? '';

    const isInst = raw.paymentCondition === PaymentCondition.INSTALLMENT;
    this.confirmationPaymentCondition = isInst
      ? `Parcelado (${raw.installmentCount || 1}x)`
      : PAYMENT_CONDITION_LABELS[raw.paymentCondition];
    this.confirmationPaymentMethod = PAYMENT_METHOD_LABELS[raw.paymentMethod];

    this.confirmationItems = raw.items.map((item) => ({
      productName: item.productName ?? '',
      batchCode: item.batchCode ?? '',
      quantity: item.quantity ?? 0,
      measureUnit: item.measureUnit ?? MeasureUnit.UNIT,
      unitPrice: item.unitPrice ?? 0,
      totalPrice: item.totalPrice ?? 0,
    }));
    this.isDialogOpen.set(true);
  }

  closeConfirmationDialog(): void {
    this.isDialogOpen.set(false);
  }

  executeSaleSubmission(): void {
    if (this.salesForm.invalid || this.salesForm.controls.items.length === 0) {
      return;
    }

    this.isSubmitting.set(true);
    const rawValue = this.salesForm.getRawValue();
    const payload: SalesInsertDto = {
      farmerId: rawValue.personId!,
      items: rawValue.items.map((it) => ({
        batchId: it.batchId!,
        quantity: it.quantity!,
      })),
      paymentCondition: rawValue.paymentCondition,
      paymentMethod: rawValue.paymentMethod,
      installmentCount: rawValue.installmentCount,
      firstDueDate: rawValue.firstDueDate || undefined,
      intervalDays: rawValue.intervalDays,
      immediatePayment: rawValue.immediatePayment,
    };

    this.salesApiService
      .processSale(payload)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.isSubmitting.set(false);
          this.isDialogOpen.set(false);
          this.toastService.showSuccess('Venda realizada com sucesso!');
          void this.router.navigate(['/home/vendas']);
        },
        error: (err: unknown) => {
          this.isSubmitting.set(false);
          this.isDialogOpen.set(false);
          const httpStatus = (err as { status?: number })?.status;
          if (httpStatus === undefined) {
            const errorMsg =
              (err as { error?: { message?: string; error?: string } })?.error?.message ||
              (err as { error?: { message?: string; error?: string } })?.error?.error ||
              'Não foi possível concluir a venda. Verifique os dados informados.';
            this.toastService.showError(errorMsg);
          }
          console.error('Erro na submissão da venda:', err);
        },
      });
  }
}
