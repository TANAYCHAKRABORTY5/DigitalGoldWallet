import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AuthService } from 'src/app/core/auth/login-signup/auth.service';

interface EndpointConfig {
  title: string;
  description: string;
  method: 'GET' | 'POST' | 'PUT' | 'DELETE';
}

@Component({
  selector: 'app-dashboard-api',
  templateUrl: './dashboard-api.component.html',
  styleUrls: ['./dashboard-api.component.css']
})
export class DashboardApiComponent {
  output: any = null;
  error: any = null;
  loading: boolean = false;
  selectedEndpoint: string | null = null;
  isAdmin: boolean = false;

  // input fields
  userId: number | null = null;
  vendorId: number | null = null;
  holdingId: number | null = null;
  branchId: number | null = null;
  name: string = '';
  email: string = '';
  quantity: number | null = null;
  newPrice: number | null = null;
  transactionType: string = '';

  // UI state for response presentation
  showRaw: boolean = false;
  expandedItems: Set<any> = new Set();

  private endpointConfigs: { [key: string]: EndpointConfig } = {
    createUser: { title: 'Create User', description: 'Add a new user profile', method: 'POST' },
    getUserById: { title: 'Get User By ID', description: 'Retrieve user details by ID', method: 'GET' },
    getUserByName: { title: 'Get User By Name', description: 'Search user by name', method: 'GET' },
    getBalance: { title: 'Check Balance', description: 'Get user balance', method: 'GET' },
    getTransactionHistory: { title: 'User Transactions', description: 'Get user transaction history', method: 'GET' },
    getAllTransactions: { title: 'All Transactions', description: 'Get all transactions in system', method: 'GET' },
    getPaymentsByUser: { title: 'Payments By User', description: 'Get user payments', method: 'GET' },
    getPhysicalByUser: { title: 'Physical Transactions', description: 'Get physical gold transactions', method: 'GET' },
    getVendorList: { title: 'All Vendors', description: 'Get list of all vendors', method: 'GET' },
    getVendorById: { title: 'Vendor By ID', description: 'Get vendor details', method: 'GET' },
    getVendorByName: { title: 'Vendor By Name', description: 'Search vendor by name', method: 'GET' },
    updateVendorPrice: { title: 'Update Vendor Price', description: 'Update current gold price', method: 'PUT' },
    getVendorBranchesByVendor: { title: 'Branches By Vendor', description: 'Get vendor branches', method: 'GET' },
    getBranchesByCity: { title: 'Branches By City', description: 'Get branches by city', method: 'GET' },
    getHoldingsByUser: { title: 'Virtual Holdings', description: 'Get user virtual gold holdings', method: 'GET' },
    convertToPhysical: { title: 'Convert to Physical', description: 'Convert virtual gold to physical', method: 'POST' }
  };

  constructor(private http: HttpClient, private auth: AuthService) {
    this.isAdmin = this.auth.isAdmin();
  }

  private headers() {
    const t = this.auth.getToken();
    let headers = {};
    if (t) headers = { Authorization: `Bearer ${t}` };
    return { headers };
  }

  openEndpoint(endpoint: string): void {
    this.selectedEndpoint = endpoint;
    this.output = null;
    this.error = null;
    this.showRaw = false;
    this.expandedItems.clear();
  }

  closeEndpoint(): void {
    this.selectedEndpoint = null;
  }

  getEndpointTitle(): string {
    return this.selectedEndpoint ? this.endpointConfigs[this.selectedEndpoint]?.title || '' : '';
  }

  getEndpointDescription(): string {
    return this.selectedEndpoint ? this.endpointConfigs[this.selectedEndpoint]?.description || '' : '';
  }

  formatOutput(data: any): string {
    if (!data) return '';
    if (typeof data === 'string') return data;
    return JSON.stringify(data, null, 2);
  }

  // Presentation helpers
  isObject(v: any): boolean {
    return v !== null && typeof v === 'object' && !Array.isArray(v);
  }

  isArray(v: any): boolean {
    return Array.isArray(v);
  }

  getKeys(obj: any): string[] {
    return obj && typeof obj === 'object' ? Object.keys(obj) : [];
  }

  prettyValue(v: any): string {
    if (v === null || v === undefined) return '—';
    if (this.isArray(v)) return `Array (${v.length})`;
    if (this.isObject(v)) return 'Object';
    // format boolean/number/string/date
    if (typeof v === 'boolean') return v ? 'Yes' : 'No';
    if (typeof v === 'number') return v.toString();
    if (typeof v === 'string') {
      // try ISO date detection
      const iso = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}/;
      if (iso.test(v)) {
        try { return new Date(v).toLocaleString(); } catch { return v; }
      }
      return v;
    }
    return String(v);
  }

  // Return a compact, human-friendly title for an item (object or primitive).
  getItemTitle(item: any): string {
    if (item === null || item === undefined) return '—';
    if (!this.isObject(item)) return this.prettyValue(item);

    // Common fields to use as a title (in order of preference)
    const candidates = [
      'name', 'fullName', 'title', 'vendorName', 'username',
      'transactionType', 'transaction_type', 'type',
      'id', 'userId', 'vendorId', 'branchId', 'paymentMethod', 'payment_method', 'amount'
    ];

    for (const key of candidates) {
      if (item[key] !== undefined && item[key] !== null && item[key] !== '') {
        // Special handling for transaction type or amounts
        if (key === 'transactionType' || key === 'transaction_type' || key === 'type') {
          return this.mapTransactionType(String(item[key]));
        }
        if (key === 'amount') {
          return `₹ ${item[key]}`;
        }
        return String(item[key]);
      }
    }

    // If no known fields found, try to fall back to a few other heuristics
    if (item?.user && (item.user.name || item.user.userId)) {
      return item.user.name || `User ${item.user.userId}`;
    }

    // finally, return a short JSON excerpt
    try {
      const json = JSON.stringify(item);
      return json.length > 40 ? json.slice(0, 40) + '…' : json;
    } catch {
      return 'Object';
    }
  }

  private mapTransactionType(raw: string): string {
    if (!raw) return 'Txn';
    const s = String(raw).trim().toUpperCase();
    switch (s) {
      case 'GOLD_PURCHASE':
      case 'BUY_GOLD':
        return 'Buy Gold';
      case 'PAYMENT':
        return 'Payment';
      case 'CONVERT_TO_PHYSICAL':
      case 'CONVERT_TO_PHYSICAL_HOLDING':
        return 'Convert to Physical';
      case 'TOP_UP':
      case 'WALLET_TOPUP':
        return 'Wallet Top-up';
      case 'WITHDRAW':
      case 'REFUND':
        return 'Refund/Withdraw';
      default:
        return s.replace(/[_-]+/g, ' ').toLowerCase().replace(/\b\w/g, ch => ch.toUpperCase());
    }
  }

  isString(v: any): boolean {
    return typeof v === 'string';
  }

  stringify(v: any): string {
    try { return JSON.stringify(v, null, 2); } catch { return String(v); }
  }

  toggleRaw(): void {
    this.showRaw = !this.showRaw;
  }

  toggleItem(idx: any): void {
    if (this.expandedItems.has(idx)) this.expandedItems.delete(idx);
    else this.expandedItems.add(idx);
  }

  isExpanded(idx: any): boolean {
    return this.expandedItems.has(idx);
  }

  executeEndpoint(): void {
    if (!this.selectedEndpoint) return;
    this.loading = true;
    this.output = null;
    this.error = null;

    try {
      const method = this.endpointConfigs[this.selectedEndpoint].method;

      switch (this.selectedEndpoint) {
        case 'createUser':
          this.callCreateUser();
          break;
        case 'getUserById':
          this.callGetUserById();
          break;
        case 'getUserByName':
          this.callGetUserByName();
          break;
        case 'getBalance':
          this.callGetBalance();
          break;
        case 'getTransactionHistory':
          this.callGetTransactionHistory();
          break;
        case 'getAllTransactions':
          this.callGetAllTransactions();
          break;
        case 'getPaymentsByUser':
          this.callGetPaymentsByUser();
          break;
        case 'getPhysicalByUser':
          this.callGetPhysicalByUser();
          break;
        case 'getVendorList':
          this.callGetVendorList();
          break;
        case 'getVendorById':
          this.callGetVendorById();
          break;
        case 'getVendorByName':
          this.callGetVendorByName();
          break;
        case 'updateVendorPrice':
          this.callUpdateVendorPrice();
          break;
        case 'getVendorBranchesByVendor':
          this.callGetVendorBranchesByVendor();
          break;
        case 'getBranchesByCity':
          this.callGetBranchesByCity();
          break;
        case 'getHoldingsByUser':
          this.callGetHoldingsByUser();
          break;
        case 'convertToPhysical':
          this.callConvertToPhysical();
          break;
      }
    } catch (err: any) {
      this.error = err.message || 'An error occurred';
      this.loading = false;
    }
  }

  private call(path: string, method: string = 'GET', body?: any) {
    const opts: any = this.headers();
    if (method === 'GET') {
      this.http.get(path, opts).subscribe({
        next: (r) => { this.output = r; this.loading = false; },
        error: (e) => { this.error = e.error || e.message; this.loading = false; }
      });
    } else if (method === 'POST') {
      this.http.post(path, body, opts).subscribe({
        next: (r) => { this.output = r; this.loading = false; },
        error: (e) => { this.error = e.error || e.message; this.loading = false; }
      });
    } else if (method === 'PUT') {
      this.http.put(path, body, opts).subscribe({
        next: (r) => { this.output = r; this.loading = false; },
        error: (e) => { this.error = e.error || e.message; this.loading = false; }
      });
    }
  }

  private callCreateUser(): void {
    if (!this.name) { this.error = 'Name is required'; this.loading = false; return; }
    const payload = { name: this.name, email: this.email || null };
    this.call('http://localhost:8080/api/v1/users/add', 'POST', payload);
  }

  private callGetUserById(): void {
    if (!this.userId) { this.error = 'User ID is required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/users/${this.userId}`);
  }

  private callGetUserByName(): void {
    if (!this.name) { this.error = 'Name is required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/users/name/${encodeURIComponent(this.name)}`);
  }

  private callGetBalance(): void {
    if (!this.userId) { this.error = 'User ID is required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/users/check_balance/${this.userId}`);
  }

  private callGetTransactionHistory(): void {
    if (!this.userId) { this.error = 'User ID is required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/users/${this.userId}/transaction_history`);
  }

  private callGetAllTransactions(): void {
    this.call('http://localhost:8080/api/v1/transaction_history');
  }

  private callGetPaymentsByUser(): void {
    if (!this.userId) { this.error = 'User ID is required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/payments/by_user/${this.userId}`);
  }

  private callGetPhysicalByUser(): void {
    if (!this.userId) { this.error = 'User ID is required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/physical_gold_transactions/byUser/${this.userId}`);
  }

  private callGetVendorList(): void {
    this.call('http://localhost:8080/api/v1/vendor');
  }

  private callGetVendorById(): void {
    if (!this.vendorId) { this.error = 'Vendor ID is required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/vendor/${this.vendorId}`);
  }

  private callGetVendorByName(): void {
    if (!this.name) { this.error = 'Vendor name is required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/vendor/name/${encodeURIComponent(this.name)}`);
  }

  private callUpdateVendorPrice(): void {
    if (this.newPrice == null) { this.error = 'New price is required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/vendor/new_current_gold_price/${this.newPrice}`, 'PUT');
  }

  private callGetVendorBranchesByVendor(): void {
    if (!this.vendorId) { this.error = 'Vendor ID is required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/vendor_branches/by_vendor/${this.vendorId}`);
  }

  private callGetBranchesByCity(): void {
    if (!this.name) { this.error = 'City name is required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/vendor_branches/by_city/${encodeURIComponent(this.name)}`);
  }

  private callGetHoldingsByUser(): void {
    if (!this.userId) { this.error = 'User ID is required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/virtual_gold_holding/users/${this.userId}`);
  }

  private callConvertToPhysical(): void {
    if (!this.holdingId || !this.branchId) { this.error = 'Both Holding ID and Branch ID are required'; this.loading = false; return; }
    this.call(`http://localhost:8080/api/v1/virtual_gold_holding/convertToPhysical/${this.holdingId}/${this.branchId}`, 'POST');
  }
}
