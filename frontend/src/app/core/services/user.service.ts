import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, Subject } from 'rxjs';
import { map } from 'rxjs/operators';

@Injectable({ providedIn: 'root' })
export class UserService {
  private base = 'http://localhost:8080/api/v1/users';

  // Subject to notify components when holdings (or related data) have changed
  // Emit an optional payload like { virtualDelta: number, physicalDelta: number }
  private holdingsRefreshSubject = new Subject<any>();
  // Observable that components can subscribe to in order to refresh holdings
  holdingsRefresh$ = this.holdingsRefreshSubject.asObservable();

  constructor(private http: HttpClient) {}

  // Allow callers to notify other parts of the app that holdings updated
  notifyHoldingsChanged(payload?: any): void {
    console.log('[UserService] notifyHoldingsChanged -> emitting refresh', payload);
    this.holdingsRefreshSubject.next(payload ?? null);
  }

  getUserById(id: number): Observable<any> {
    return this.http.get<any>(`${this.base}/${id}`);
  }

  getUsersByName(name: string): Observable<any> {
    return this.http.get<any>(`${this.base}/name/${encodeURIComponent(name)}`);
  }

  getTransactionHistory(userId: number): Observable<any> {
    // Backend exposes /api/v1/transaction_history which returns all transactions.
    // Filter client-side for the requested userId so the frontend shows only that user's transactions.
    return this.http.get<any>(`http://localhost:8080/api/v1/transaction_history`).pipe(
      map((arr: any[]) => Array.isArray(arr) ? arr.filter(a => Number(a.userId) === Number(userId)) : [])
    );
  }

  // Add a transaction history record in backend
  addTransaction(tx: any): Observable<any> {
    return this.http.post<any>(`http://localhost:8080/api/v1/transaction_history/add`, tx);
  }

  // New methods to support dashboard
  getVirtualGoldHolding(userId: number): Observable<any> {
    return this.http.get<any>(`${this.base}/${userId}/virtual_gold_holdings`);
  }

  getPhysicalGoldHolding(userId: number): Observable<any> {
    return this.http.get<any>(`${this.base}/${userId}/physical_gold_holding`);
  }

  getBalance(userId: number): Observable<any> {
    return this.http.get<any>(`${this.base}/check_balance/${userId}`);
  }

  getPayments(userId: number): Observable<any> {
    return this.http.get<any>(`${this.base}/${userId}/payments`);
  }

  // get all users (admin endpoint)
  getAllUsers(): Observable<any> {
    return this.http.get<any>(`${this.base}/`);
  }

  // Promote a registered domain user (by email) to ADMIN role (admin-only endpoint)
  promoteUserToAdmin(email: string): Observable<any> {
    return this.http.put<any>(`${this.base}/promote`, null, { params: { email } });
  }

  // create a new Users profile
  addUser(user: any): Observable<any> {
    return this.http.post<any>(`${this.base}/add`, user);
  }

  // Update user profile
  updateUser(id: number, user: any): Observable<any> {
    return this.http.put<any>(`${this.base}/update/${id}`, user);
  }

  // Get all vendors with current gold price
  getAllVendors(): Observable<any> {
    return this.http.get<any>('http://localhost:8080/api/v1/vendor');
  }
}
