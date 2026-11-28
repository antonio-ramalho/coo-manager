import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  ExpiredBatch,
  ExpiringBatch,
  InventoryDashboard,
} from '../models/inventory-dashboard.model';
import { StockBiDashboardDto } from '../models/stock-bi-dashboard.model';

@Injectable({ providedIn: 'root' })
export class InventoryApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/input-batches/dashboard`;

  getDashboardSummary(): Observable<InventoryDashboard> {
    return this.http.get<InventoryDashboard>(this.baseUrl);
  }

  getStockBiDashboard(month?: number, year?: number): Observable<StockBiDashboardDto> {
    let params = new HttpParams();
    if (month !== undefined && month !== null && month > 0) {
      params = params.set('month', month);
    }
    if (year !== undefined && year !== null) {
      params = params.set('year', year);
    }
    return this.http.get<StockBiDashboardDto>(`${this.baseUrl}/bi`, { params });
  }

  getExpiringBatches(days: number): Observable<ExpiringBatch[]> {
    const params = new HttpParams().set('days', days);
    return this.http.get<ExpiringBatch[]>(`${this.baseUrl}/expiring`, { params });
  }

    getExpiredBatches(days: number): Observable < ExpiredBatch[] > {
      const params = new HttpParams().set('days', days);
      return this.http.get<ExpiredBatch[]>(`${this.baseUrl}/expired`, { params });
    }
  }
