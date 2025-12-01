import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Clients } from '../common/clients';
import { Observable } from 'rxjs';
import { PageResponse } from '../common/page-response';
import { Expenses } from '../common/expenses';

@Injectable({
  providedIn: 'root'
})
export class ClientService {

  private readonly baseUrl = '/api/fakturownia/clients';

  constructor(private http: HttpClient) {}

  search(name: string, page = 0, size = 10): Observable<PageResponse<Clients>> {
    const params = new HttpParams()
      .set('name', name ?? '')
      .set('page', page)
      .set('size', size);

    return this.http.get<PageResponse<Clients>>(`${this.baseUrl}/searchByName`, { params });
  }

  getExpensesByClient(extId: number, page = 0, size = 10, sort = 'issueDate,desc'):
    Observable<PageResponse<Expenses>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', sort);

    return this.http.get<PageResponse<Expenses>>(`${this.baseUrl}/${extId}/expenses`, { params });
  }
}
