import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class GoldPurchaseService {
  private base = 'http://localhost:8080/api/v1/gold_purchase';

  constructor(private http: HttpClient) {}

  purchaseGold(payload: { quantity: number | string; paymentId?: number | null }): Observable<any> {
    return this.http.post<any>(`${this.base}/add`, payload);
  }
}

