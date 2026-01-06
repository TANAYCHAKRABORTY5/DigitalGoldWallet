import { Component, OnInit } from '@angular/core';
import { AuthService } from 'src/app/core/auth/login-signup/auth.service';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Component({
  selector: 'app-dashboard-debug',
  template: `
  <div class="p-4">
    <h2 class="text-sm font-semibold mb-2">Dashboard Debug</h2>
    <div class="mb-2">Token: <code>{{ tokenPreview }}</code></div>
    <button (click)="callTx()" class="px-3 py-1 rounded bg-slate-800">Call /transaction_history</button>
    <pre class="mt-3 text-xs bg-slate-900 p-3 rounded">{{ result | json }}</pre>
  </div>
  `
})
export class DashboardDebugComponent implements OnInit {
  tokenPreview = '';
  result: any = null;

  constructor(private auth: AuthService, private http: HttpClient) {}

  ngOnInit(): void {
    const t = this.auth.getToken();
    this.tokenPreview = t ? t.substring(0, 20) + '...' : 'no-token';
  }

  callTx() {
    const token = this.auth.getToken();
    if (!token) { this.result = { error: 'no token in storage' }; return; }
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    // Use absolute backend URL to avoid relying on dev-server proxy
    this.http.get('http://localhost:8080/api/v1/transaction_history', { headers }).subscribe({
      next: (r) => this.result = r,
      error: (e) => this.result = { error: e.status, message: e.error }
    });
  }
}
