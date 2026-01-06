import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class VendorService {
  private base = 'http://localhost:8080/api/v1/vendor';

  constructor(private http: HttpClient) {}

  getAll(): Observable<any> {
    return this.http.get<any>(`${this.base}`);
  }

  getById(id: number): Observable<any> {
    return this.http.get<any>(`${this.base}/${id}`);
  }

  getBranchesByVendor(vendorId: number): Observable<any> {
    return this.http.get<any>(`http://localhost:8080/api/v1/vendor_branches/by_vendor/${vendorId}`);
  }
}

