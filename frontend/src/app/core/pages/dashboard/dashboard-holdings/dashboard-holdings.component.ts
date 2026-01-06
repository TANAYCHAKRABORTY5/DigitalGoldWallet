import { Component, OnInit, OnDestroy } from '@angular/core';
import { AuthService } from 'src/app/core/auth/login-signup/auth.service';
import { UserService } from 'src/app/core/services/user.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-dashboard-holdings',
  templateUrl: './dashboard-holdings.component.html'
})
export class DashboardHoldingsComponent implements OnInit, OnDestroy {
  virtual: any = null;
  physical: any = null;
  loading = false;
  error = '';

  private subs: Subscription = new Subscription();

  constructor(private auth: AuthService, private userService: UserService) {}

  ngOnInit(): void {
    const id = this.auth.getUserId();
    if (id) {
      this.loadHoldings(id);
      // subscribe for updates
      this.subs.add(this.userService.holdingsRefresh$.subscribe((p:any) => {
        console.log('[DashboardHoldings] holdingsRefresh$ received - payload:', p);
        // If payload contains a userId, ignore if it doesn't match this user
        if (p && typeof p.userId !== 'undefined' && Number(p.userId) !== Number(id)) {
          console.log('[DashboardHoldings] payload userId mismatch, ignoring');
          return;
        }
        if (p && typeof p.virtualDelta === 'number') {
          this.virtual = (Number(this.virtual) || 0) + Number(p.virtualDelta);
        }
        if (p && typeof p.physicalDelta === 'number') {
          this.physical = (Number(this.physical) || 0) + Number(p.physicalDelta);
        }
        // reconcile with server state
        this.loadHoldings(id);
      }));
      return;
    }

    // try to resolve username from storage or token
    const username = this.auth.getUsername() || this.auth.getUsernameFromToken();
    if (!username) {
      this.error = 'User not identified.';
      return;
    }

    this.loading = true;
    this.userService.getUsersByName(username).subscribe({
      next: (users) => {
        this.loading = false;
        if (Array.isArray(users) && users.length > 0) {
          const user = users[0];
          const uid = Number(user.userId || user.id || user.userID || user.id);
          this.auth.saveUserId(uid);
          this.loadHoldings(uid);
          this.subs.add(this.userService.holdingsRefresh$.subscribe(() => this.loadHoldings(uid)));
        } else {
          // create minimal profile
          const payload = { name: username, email: null };
          this.userService.addUser(payload).subscribe({
            next: (created) => {
              const newId = Number(created.userId || created.id);
              this.auth.saveUserId(newId);
              this.loadHoldings(newId);
              this.subs.add(this.userService.holdingsRefresh$.subscribe(() => this.loadHoldings(newId)));
            },
            error: () => { this.error = 'User not found and failed to create profile'; }
          });
        }
      },
      error: () => {
        this.loading = false;
        this.error = 'Failed to lookup user.';
      }
    });
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  private loadHoldings(id: number) {
    this.loading = true;
    this.userService.getVirtualGoldHolding(id).subscribe({
      next: (r) => {
        this.virtual = r?.totalVirtualGold ?? r;
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load virtual holdings';
        this.loading = false;
      }
    });

    this.userService.getPhysicalGoldHolding(id).subscribe({
      next: (r) => {
        this.physical = r?.totalPhysicalGold ?? r;
      },
      error: () => {
        this.error = this.error ? this.error + '; physical fetch failed' : 'Failed to load physical holdings';
      }
    });
  }
}
