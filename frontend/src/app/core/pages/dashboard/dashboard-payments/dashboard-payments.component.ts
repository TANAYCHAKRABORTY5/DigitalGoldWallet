import { Component, OnInit } from '@angular/core';
import { AuthService } from 'src/app/core/auth/login-signup/auth.service';
import { UserService } from 'src/app/core/services/user.service';

@Component({
  selector: 'app-dashboard-payments',
  templateUrl: './dashboard-payments.component.html'
})
export class DashboardPaymentsComponent implements OnInit {
  payments: any[] = [];
  loading = false;
  error = '';
  today = new Date();

  lastUpdated?: Date;
  
  constructor(private auth: AuthService, private userService: UserService) {}

  ngOnInit(): void {
    const id = this.auth.getUserId();
    if (id) { this.loadPayments(id); return; }

    const username = this.auth.getUsername() || this.auth.getUsernameFromToken();
    if (!username) { this.error = 'User not identified'; return; }

    this.loading = true;
    this.userService.getUsersByName(username).subscribe({
      next: (users) => {
        this.loading = false;
        if (Array.isArray(users) && users.length > 0) {
          const uid = Number(users[0].userId || users[0].id);
          this.auth.saveUserId(uid);
          this.loadPayments(uid);
        } else {
          this.error = 'User not found';
        }
      },
      error: () => { this.loading = false; this.error = 'Failed to lookup user'; }
    });
  }

  private loadPayments(id: number) {
    this.loading = true;
    this.userService.getPayments(id).subscribe({
      next: (p) => { this.payments = Array.isArray(p) ? p : []; this.loading = false; },
      error: () => { this.error = 'Failed to load payments'; this.loading = false; }
    });
  }
}
