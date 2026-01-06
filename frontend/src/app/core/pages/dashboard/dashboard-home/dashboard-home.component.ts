import { Component, OnInit, OnDestroy } from '@angular/core';
import { Router } from '@angular/router';
import { UserService } from 'src/app/core/services/user.service';
import { AuthService } from 'src/app/core/auth/login-signup/auth.service';
import { Subscription } from 'rxjs';

interface StatCard {
  title: string;
  value: string;
  subtitle: string;
  badge?: string;
}

interface RecentTransaction {
  date: string;
  type: string;
  amountInr: string;
  goldGrams: string;
  status: 'Successful' | 'Failed' | 'Pending';
}

@Component({
  selector: 'app-dashboard-home',
  templateUrl: './dashboard-home.component.html'
})
export class DashboardHomeComponent implements OnInit, OnDestroy {
  statCards: StatCard[] = [
    {
      title: 'Wallet Balance',
      value: '₹ 0',
      subtitle: 'Available to buy digital gold'
    },
    {
      title: 'Virtual Gold Holdings',
      value: '0 g',
      subtitle: 'Digital gold in your wallet'
    },
    {
      title: 'Physical Gold Holdings',
      value: '0 g',
      subtitle: 'Already converted & delivered'
    },
    {
      title: 'Total Transactions',
      value: '0',
      subtitle: 'All buys, sells & conversions'
    }
  ];

  recentTransactions: RecentTransaction[] = [];
  loading = false;
  errorMessage = '';

  // Portfolio breakdown properties
  virtualGoldGrams: number = 0;
  physicalGoldGrams: number = 0;
  virtualGoldPercentage: number = 0;
  physicalGoldPercentage: number = 0;

  // Gold price properties
  currentGoldPrice: number = 0;
  goldPriceUpdatedAt: Date = new Date();
  totalGoldAvailable: number = 0;
  loadingGoldPrice: boolean = false;

  // Weight options and selection
  selectedWeight: number = 1; // Default to 1 gram
  weightOptions = [
    { label: '1 gm', value: 1 },
    { label: '10 gm', value: 10 },
    { label: '100 gm', value: 100 },
    { label: '1 kg', value: 1000 }
  ];

  private subs: Subscription = new Subscription();

  constructor(private userService: UserService, private authService: AuthService, private router: Router) {}

  ngOnInit() {
    const userId = this.authService.getUserId();
    if (!userId) {
      // No user id — keep defaults
      this.fillWithSampleData();
      this.fetchGoldPrice();
      return;
    }

    // subscribe to holdings refresh notifications so the home page stat cards update
    this.subs.add(this.userService.holdingsRefresh$.subscribe((p:any) => {
      console.log('[DashboardHome] holdingsRefresh$ received - payload:', p);
      // If payload contains optimistic deltas, apply them immediately
      if (p && typeof p.virtualDelta === 'number') {
        this.virtualGoldGrams += Number(p.virtualDelta);
        this.statCards[1].value = `${this.virtualGoldGrams} g`;
        this.calculatePortfolioPercentages();
      }
      if (p && typeof p.physicalDelta === 'number') {
        this.physicalGoldGrams += Number(p.physicalDelta);
        this.statCards[2].value = `${this.physicalGoldGrams} g`;
        this.calculatePortfolioPercentages();
      }

      // Re-run the virtual + physical fetch and balance/transactions to reconcile with server
      this.reloadHoldingsAndTx(userId);
    }));

    this.loading = true;
    this.errorMessage = '';

    let pending = 4; // balance, virtual, physical, transactions
    const done = () => {
      pending -= 1;
      if (pending <= 0) this.loading = false;
    };

    const handleError = (errMsg?: string) => {
      this.errorMessage = errMsg || 'Some data could not be loaded.';
      this.fillWithSampleData();
      done();
    };

    // Fetch balance
    this.userService.getBalance(userId).subscribe({
      next: (balance) => {
        const bal = typeof balance === 'number' || typeof balance === 'string' ? balance : balance?.amount ?? balance;
        this.statCards[0].value = `₹ ${bal}`;
        done();
      },
      error: () => handleError('Failed to load balance')
    });

    // Fetch virtual gold
    this.userService.getVirtualGoldHolding(userId).subscribe({
      next: (resp) => {
        console.log('[DashboardHome] initial getVirtualGoldHolding response:', resp);
        const total = resp?.totalVirtualGold ?? resp;
        this.virtualGoldGrams = Number(total) || 0;
        this.statCards[1].value = `${this.virtualGoldGrams} g`;
        this.calculatePortfolioPercentages();
        done();
      },
      error: () => handleError('Failed to load virtual gold')
    });

    // Fetch physical gold
    this.userService.getPhysicalGoldHolding(userId).subscribe({
      next: (resp) => {
        console.log('[DashboardHome] initial getPhysicalGoldHolding response:', resp);
        const total = resp?.totalPhysicalGold ?? resp;
        this.physicalGoldGrams = Number(total) || 0;
        this.statCards[2].value = `${this.physicalGoldGrams} g`;
        this.calculatePortfolioPercentages();
        done();
      },
      error: () => handleError('Failed to load physical gold')
    });

    // Fetch transactions
    this.userService.getTransactionHistory(userId).subscribe({
      next: (txs) => {
        console.log('[DashboardHome] initial getTransactionHistory response length:', Array.isArray(txs) ? txs.length : txs);
        if (Array.isArray(txs)) {
          this.recentTransactions = txs.slice(0, 6).map((t: any) => {
            return {
              date: t.createdAt ? new Date(t.createdAt).toLocaleString() : '',
              type: t.transactionType || t.transaction_type || 'Txn',
              amountInr: t.amount ? `₹ ${t.amount}` : '₹ 0',
              goldGrams: t.quantity ? `${t.quantity} g` : '0 g',
              status: this.mapStatus(t.transactionStatus || t.transaction_status || t.status)
            };
          });

          // update total transactions
          this.statCards[3].value = String(txs.length);
        }
        done();
      },
      error: () => handleError('Failed to load transactions')
    });

    // Fetch gold price
    this.fetchGoldPrice();
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  // New helper to reload holdings/transactions when notified
  private reloadHoldingsAndTx(userId: number) {
    // virtual
    this.userService.getVirtualGoldHolding(userId).subscribe({
      next: (resp) => {
        console.log('[DashboardHome] reload getVirtualGoldHolding response:', resp);
        const total = resp?.totalVirtualGold ?? resp;
        this.virtualGoldGrams = Number(total) || 0;
        this.statCards[1].value = `${this.virtualGoldGrams} g`;
        this.calculatePortfolioPercentages();
      },
      error: () => { console.warn('[DashboardHome] reload virtual fetch failed'); }
    });

    // physical
    this.userService.getPhysicalGoldHolding(userId).subscribe({
      next: (resp) => {
        console.log('[DashboardHome] reload getPhysicalGoldHolding response:', resp);
        const total = resp?.totalPhysicalGold ?? resp;
        this.physicalGoldGrams = Number(total) || 0;
        this.statCards[2].value = `${this.physicalGoldGrams} g`;
        this.calculatePortfolioPercentages();
      },
      error: () => { console.warn('[DashboardHome] reload physical fetch failed'); }
    });

    // transactions
    this.userService.getTransactionHistory(userId).subscribe({
      next: (txs) => {
        console.log('[DashboardHome] reload getTransactionHistory response length:', Array.isArray(txs) ? txs.length : txs);
        if (Array.isArray(txs)) {
          this.recentTransactions = txs.slice(0, 6).map((t: any) => {
            return {
              date: t.createdAt ? new Date(t.createdAt).toLocaleString() : '',
              type: t.transactionType || t.transaction_type || 'Txn',
              amountInr: t.amount ? `₹ ${t.amount}` : '₹ 0',
              goldGrams: t.quantity ? `${t.quantity} g` : '0 g',
              status: this.mapStatus(t.transactionStatus || t.transaction_status || t.status)
            };
          });

          // update total transactions
          this.statCards[3].value = String(txs.length);
        }
      },
      error: () => { /* ignore */ }
    });
  }

  private mapStatus(s: any): 'Successful' | 'Failed' | 'Pending' {
    const status = (s || '').toString().toLowerCase();
    if (status.includes('success') || status.includes('successful')) return 'Successful';
    if (status.includes('fail') || status.includes('failed') || status.includes('rejected')) return 'Failed';
    return 'Pending';
  }

  private fillWithSampleData() {
    this.statCards = [
      { title: 'Wallet Balance', value: '₹ 50,000', subtitle: 'Available to buy digital gold', badge: '+₹ 2,000 today' },
      { title: 'Virtual Gold Holdings', value: '120 g', subtitle: 'Digital gold in your wallet', badge: '+4.5 g this week' },
      { title: 'Physical Gold Holdings', value: '35 g', subtitle: 'Already converted & delivered', badge: 'Last delivery 3 days ago' },
      { title: 'Total Transactions', value: '89', subtitle: 'All buys, sells & conversions', badge: '2 new today' }
    ];

    // Set sample portfolio data
    this.virtualGoldGrams = 120;
    this.physicalGoldGrams = 35;
    this.calculatePortfolioPercentages();

    this.recentTransactions = [
      { date: '2025-02-20 10:32', type: 'Buy Gold', amountInr: '₹ 5,000', goldGrams: '0.73 g', status: 'Successful' },
      { date: '2025-02-19 19:02', type: 'Convert to Physical', amountInr: '₹ 15,000', goldGrams: '2.20 g', status: 'Pending' },
      { date: '2025-02-18 17:40', type: 'Buy Gold', amountInr: '₹ 2,000', goldGrams: '0.29 g', status: 'Failed' },
      { date: '2025-02-18 12:15', type: 'Buy Gold', amountInr: '₹ 10,000', goldGrams: '1.47 g', status: 'Successful' }
    ];
  }

  private calculatePortfolioPercentages(): void {
    const totalGold = this.virtualGoldGrams + this.physicalGoldGrams;
    if (totalGold > 0) {
      this.virtualGoldPercentage = Math.round((this.virtualGoldGrams / totalGold) * 100);
      this.physicalGoldPercentage = Math.round((this.physicalGoldGrams / totalGold) * 100);
    } else {
      this.virtualGoldPercentage = 0;
      this.physicalGoldPercentage = 0;
    }
  }

  getTotalGoldGrams(): number {
    return this.virtualGoldGrams + this.physicalGoldGrams;
  }

  getPortfolioValue(): number {
    return this.getTotalGoldGrams() * this.currentGoldPrice;
  }

  getStatusClasses(status: RecentTransaction['status']): string {
    switch (status) {
      case 'Successful':
        return 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/30';
      case 'Failed':
        return 'bg-red-500/10 text-red-400 border border-red-500/30';
      default:
        return 'bg-amber-500/10 text-amber-300 border border-amber-500/30';
    }
  }

  // Calculate price based on selected weight
  get calculatePrice(): number {
    return this.currentGoldPrice * this.selectedWeight;
  }

  // Update selected weight
  updateSelectedWeight(weight: number): void {
    this.selectedWeight = weight;
  }

  private fetchGoldPrice(): void {
    this.loadingGoldPrice = true;
    this.userService.getAllVendors().subscribe({
      next: (vendors: any[]) => {
        if (vendors && vendors.length > 0) {
          // Get the first vendor's current gold price and total gold quantity
          const vendor = vendors[0];
          this.currentGoldPrice = vendor.currentGoldPrice ? Number(vendor.currentGoldPrice) : 0;
          this.totalGoldAvailable = vendor.totalGoldQuantity ? Number(vendor.totalGoldQuantity) : 0;
          this.goldPriceUpdatedAt = new Date();
        }
        this.loadingGoldPrice = false;
      },
      error: () => {
        // Fallback to sample data
        this.currentGoldPrice = 6500;
        this.totalGoldAvailable = 500;
        this.goldPriceUpdatedAt = new Date();
        this.loadingGoldPrice = false;
      }
    });
  }

  refreshGoldPrice(): void {
    this.fetchGoldPrice();
  }

  // Quick action handlers
  buyGold(): void {
    this.router.navigate(['/dashboard/buy']);
  }

  sellOrConvert(): void {
    this.router.navigate(['/dashboard/transactions']);
  }

  viewHoldings(): void {
    this.router.navigate(['/dashboard/holdings']);
  }

  downloadStatement(): void {
    alert('Download Statement feature coming soon!');
    // In future: generate and download PDF statement
  }
}
