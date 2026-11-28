import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { Page } from '../../../core/models/page.model';
import { Client, ClientPayload, ClientSummary } from '../models/client.model';
import { CustomerDashboardDto } from '../models/customer-dashboard.model';

@Injectable({ providedIn: 'root' })
export class ClientApiService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${environment.apiUrl}/clients`;

  getCustomerDashboard(month?: number, year?: number): Observable<CustomerDashboardDto> {
    let params = new HttpParams();
    if (month !== undefined && month !== null && month > 0) {
      params = params.set('month', month);
    }
    if (year !== undefined && year !== null) {
      params = params.set('year', year);
    }
    return this.http.get<CustomerDashboardDto>(`${this.apiUrl}/dashboard`, { params });
  }

  findAllPaged(page: number, size: number, searchTerm = ''): Observable<Page<ClientSummary>> {
    const params = new HttpParams({ fromObject: { page, size, ...(searchTerm ? { searchTerm } : {}) } });
    return this.http.get<Page<ClientSummary>>(this.apiUrl, { params });
  }

  findById(id: number): Observable<Client> {
    return this.http.get<Client>(`${this.apiUrl}/${id}`);
  }

  insert(client: ClientPayload): Observable<Client> {
    return this.http.post<Client>(this.apiUrl, client);
  }

  update(id: number, client: ClientPayload): Observable<Client> {
    return this.http.put<Client>(`${this.apiUrl}/${id}`, client);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  activate(id: number): Observable<void> {
    return this.http.patch<void>(`${this.apiUrl}/${id}`, {});
  }
}
