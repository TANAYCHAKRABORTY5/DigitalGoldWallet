import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class AddressService {
  private base = 'http://localhost:8080/api/v1/address';

  constructor(private http: HttpClient) {}

  getAddressById(id: number): Observable<any> {
    return this.http.get<any>(`${this.base}/${id}`);
  }

  getAllAddresses(): Observable<any> {
    return this.http.get<any>(`${this.base}`);
  }
}

