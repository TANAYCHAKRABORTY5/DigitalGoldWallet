import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class PaymentService {
  private base = 'http://localhost:8080/api/v1/payments';

  constructor(private http: HttpClient) {}

  addPayment(payload: any): Observable<any> {
    return this.http.post<any>(`${this.base}/add`, payload);
  }

  getUserPayments(userId: number): Observable<any> {
    return this.http.get<any>(`${this.base}/by_user/${userId}`);
  }
}

