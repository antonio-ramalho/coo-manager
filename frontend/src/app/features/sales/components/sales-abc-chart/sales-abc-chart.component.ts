import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslocoPipe } from '@jsverse/transloco';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartData } from 'chart.js';
import { TopSellingProductDto, TopClientDto } from '../../models/sales-dashboard.model';
import { MeasureUnitPipe } from '../../../../shared/pipes/products/measure-unit.pipe';
import { LoadingSpinnerComponent } from '../../../../shared/components/ui/loading-spinner/loading-spinner.component';

/**
 * Dumb Component que renderiza a análise da Curva ABC tanto para Insumos quanto para Clientes,
 * com gráfico de Rosca (Doughnut) e ranking de representatividade.
 */
@Component({
  selector: 'app-sales-abc-chart',
  standalone: true,
  imports: [
    CommonModule,
    TranslocoPipe,
    BaseChartDirective,
    LoadingSpinnerComponent,
  ],
  templateUrl: './sales-abc-chart.component.html',
  styleUrls: ['./sales-abc-chart.component.scss'],
})
export class SalesAbcChartComponent implements OnChanges {
  private readonly measureUnitPipe = new MeasureUnitPipe();

  @Input() products: TopSellingProductDto[] = [];
  @Input() clients: TopClientDto[] = [];
  @Input() loading = false;

  activeTab: 'products' | 'clients' = 'products';

  readonly chartType: 'doughnut' = 'doughnut';

  readonly chartOptions: ChartConfiguration<'doughnut'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: 'bottom',
        labels: {
          boxWidth: 12,
          padding: 12,
          font: { family: "'Roboto', sans-serif", size: 11 },
          color: '#374151',
        },
      },
      tooltip: {
        titleFont: { family: "'Roboto', sans-serif" },
        bodyFont: { family: "'Roboto', sans-serif" },
        callbacks: {
          label: (context) => {
            const index = context.dataIndex;
            const item = this.products[index];
            const translatedUnit = item?.measureUnit
              ? this.measureUnitPipe.transform(item.measureUnit)
              : '';
            const unitSuffix = translatedUnit ? ` ${translatedUnit}` : '';
            const abcTag = item?.abcClass ? ` [Classe ${item.abcClass}]` : '';
            return ` ${context.label}: ${context.raw}${unitSuffix}${abcTag}`;
          },
        },
      },
    },
    cutout: '65%',
  };

  chartData: ChartData<'doughnut'> = {
    labels: [],
    datasets: [
      {
        data: [],
        backgroundColor: ['#16a34a', '#0891b2', '#f59e0b', '#8b5cf6', '#ec4899', '#64748b'],
        borderWidth: 2,
        borderColor: '#ffffff',
        hoverOffset: 4,
      },
    ],
  };

  readonly clientsChartOptions: ChartConfiguration<'doughnut'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: 'bottom',
        labels: {
          boxWidth: 12,
          padding: 12,
          font: { family: "'Roboto', sans-serif", size: 11 },
          color: '#374151',
        },
      },
      tooltip: {
        titleFont: { family: "'Roboto', sans-serif" },
        bodyFont: { family: "'Roboto', sans-serif" },
        callbacks: {
          label: (context) => {
            const index = context.dataIndex;
            const item = this.clients[index];
            const rawVal = Number(context.raw ?? 0);
            const formattedVal = new Intl.NumberFormat('pt-BR', {
              style: 'currency',
              currency: 'BRL',
            }).format(rawVal);
            const abcTag = item?.abcClass ? ` [Classe ${item.abcClass}]` : '';
            return ` ${context.label}: ${formattedVal}${abcTag}`;
          },
        },
      },
    },
    cutout: '65%',
  };

  clientsChartData: ChartData<'doughnut'> = {
    labels: [],
    datasets: [
      {
        data: [],
        backgroundColor: ['#16a34a', '#0891b2', '#f59e0b', '#8b5cf6', '#ec4899', '#64748b'],
        borderWidth: 2,
        borderColor: '#ffffff',
        hoverOffset: 4,
      },
    ],
  };

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['products']) {
      this.updateProductsChartData();
    }
    if (changes['clients']) {
      this.updateClientsChartData();
    }
  }

  setTab(tab: 'products' | 'clients'): void {
    this.activeTab = tab;
  }

  private updateProductsChartData(): void {
    const labels = this.products.map((p) => p.productName);
    const data = this.products.map((p) => p.totalQuantitySold);

    this.chartData = {
      labels,
      datasets: [
        {
          data,
          backgroundColor: ['#16a34a', '#0891b2', '#f59e0b', '#8b5cf6', '#ec4899', '#64748b'],
          borderWidth: 2,
          borderColor: '#ffffff',
          hoverOffset: 4,
        },
      ],
    };
  }

  private updateClientsChartData(): void {
    const labels = this.clients.map((c) => c.clientName);
    const data = this.clients.map((c) => c.totalPurchased);

    this.clientsChartData = {
      labels,
      datasets: [
        {
          data,
          backgroundColor: ['#16a34a', '#0891b2', '#f59e0b', '#8b5cf6', '#ec4899', '#64748b'],
          borderWidth: 2,
          borderColor: '#ffffff',
          hoverOffset: 4,
        },
      ],
    };
  }
}
