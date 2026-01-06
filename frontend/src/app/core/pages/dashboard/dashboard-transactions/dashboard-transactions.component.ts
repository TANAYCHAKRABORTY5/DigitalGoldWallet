import { Component, OnInit, OnDestroy } from '@angular/core';
import { AuthService } from 'src/app/core/auth/login-signup/auth.service';
import { UserService } from 'src/app/core/services/user.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-dashboard-transactions',
  templateUrl: './dashboard-transactions.component.html'
})
export class DashboardTransactionsComponent implements OnInit, OnDestroy {
  transactions: any[] = [];
  loading = false;
  error = '';
  private userId: number | null = null;
  private subs: Subscription = new Subscription();

  today = new Date();

  lastUpdated?: Date;

  constructor(private auth: AuthService, private userService: UserService) {}

  ngOnInit(): void {
    const id = this.auth.getUserId();
    if (id) {
      this.userId = id;
      this.loadTransactions(id);
      return;
    }

    const username = this.auth.getUsername() || this.auth.getUsernameFromToken();
    if (!username) { this.error = 'User not identified'; return; }

    this.loading = true;
    this.subs.add(this.userService.getUsersByName(username).subscribe({
      next: (users) => {
        this.loading = false;
        if (Array.isArray(users) && users.length > 0) {
          const uid = Number(users[0].userId || users[0].id);
          this.auth.saveUserId(uid);
          this.userId = uid;
          this.loadTransactions(uid);
        } else {
          this.error = 'User not found';
        }
      },
      error: () => { this.loading = false; this.error = 'Failed to lookup user'; }
    }));
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  private loadTransactions(id: number) {
    this.loading = true;
    this.subs.add(this.userService.getTransactionHistory(id).subscribe({
      next: (txs) => {
        this.transactions = Array.isArray(txs) ? txs : [];
        this.lastUpdated = new Date();
        this.loading = false;
      },
      error: () => { this.error = 'Failed to load transactions'; this.loading = false; }
    }));
  }

  // Helper to normalize transaction type coming from backend.
  // Backend may send `transactionType` (camelCase) or `transaction_type` (snake_case).
  // Map known enum values to friendly labels, fallback to a humanized form.
  getTransactionType(tx: any): string {
    if (!tx) return '—';
    const raw = tx.transactionType ?? tx.transaction_type ?? tx.type ?? '';
    if (!raw) return '—';
    const s = String(raw).trim();
    if (!s) return '—';

    const upper = s.toUpperCase();
    switch (upper) {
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
        // Humanize: replace underscores/dashes with spaces and Title Case
        return upper.replace(/[_-]+/g, ' ').toLowerCase().replace(/\b\w/g, ch => ch.toUpperCase());
    }
  }
}
