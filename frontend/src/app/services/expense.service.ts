import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Expenses } from '../common/expenses';
import { PageResponse } from '../common/page-response';

@Injectable({
  providedIn: 'root'
})
export class ExpenseService {
  private readonly baseUrl = '/api/fakturownia/expenses';

  constructor(private http: HttpClient) {}

  searchLocal(
    query: string,
    page = 0,
    size = 10,
    onlyUnassigned = false,
    sort = 'issueDate,desc'
  ): Observable<PageResponse<Expenses>> {
    const params = new HttpParams()
      .set('query', query ?? '')
      .set('page', page.toString())
      .set('size', size.toString())
      .set('sort', sort)
      .set('onlyUnassigned', String(onlyUnassigned));

    return this.http.get<PageResponse<Expenses>>(`${this.baseUrl}/local`, { params });
  }

  attachClient(
    expenseExtId: number,
    payload: { clientExtId: number; collectionAmount?: number | null; collectionCurrency?: string | null; collectionNote?: string | null; }
  ): Observable<Expenses> {
    return this.http.post<Expenses>(`${this.baseUrl}/${expenseExtId}/client`, payload);
  }
}
