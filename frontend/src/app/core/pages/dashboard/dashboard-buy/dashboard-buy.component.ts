import { Component, OnInit } from '@angular/core';
import { UserService } from 'src/app/core/services/user.service';
import { GoldPurchaseService } from 'src/app/core/services/gold-purchase.service';
import { AuthService } from 'src/app/core/auth/login-signup/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-dashboard-buy',
  templateUrl: './dashboard-buy.component.html',
})
export class DashboardBuyComponent implements OnInit {
  weightOptions = [
    { label: '1 gm', value: 1 },
    { label: '10 gm', value: 10 },
    { label: '100 gm', value: 100 },
    { label: '1 kg', value: 1000 }
  ];

  selectedUnit: number = 1;
  amount: number | null = 1; // number of units

  currentGoldPrice: number = 0; // per gram
  goldPriceUpdatedAt: Date = new Date();
  totalGoldAvailable: number = 0;

  purchasing = false;
  error: string | null = null;
  success: string | null = null;

  constructor(private userService: UserService, private goldPurchase: GoldPurchaseService, private auth: AuthService, private router: Router) {}

  ngOnInit(): void {
    this.fetchGoldPrice();
  }

  selectUnit(val: number) {
    this.selectedUnit = val;
  }

  get estimatedGrams(): number {
    const a = Number(this.amount) || 0;
    return a * this.selectedUnit;
  }

  get totalPrice(): number {
    return this.estimatedGrams * (this.currentGoldPrice || 0);
  }

  canPurchase(): boolean {
    return this.estimatedGrams > 0 && this.totalPrice > 0 && !!this.auth.getUserId();
  }

  fetchGoldPrice(): void {
    this.userService.getAllVendors().subscribe({
      next: (vendors) => {
        if (vendors && vendors.length > 0) {
          const vendor = vendors[0];
          this.currentGoldPrice = vendor.currentGoldPrice ? Number(vendor.currentGoldPrice) : 0;
          this.totalGoldAvailable = vendor.totalGoldQuantity ? Number(vendor.totalGoldQuantity) : 0;
          this.goldPriceUpdatedAt = new Date();
        } else {
          this.currentGoldPrice = 6500; // fallback
          this.totalGoldAvailable = 500;
        }
      },
      error: () => {
        this.currentGoldPrice = 6500;
        this.totalGoldAvailable = 500;
      }
    });
  }

  purchase(): void {
    if (!this.canPurchase()) {
      this.error = 'Invalid purchase details or user not identified.';
      return;
    }

    // Navigate to payment page with details
    const purchase = {
      grams: this.estimatedGrams,
      total: this.totalPrice,
      amount: this.amount,
      unit: this.selectedUnit,
      unitLabel: this.weightOptions.find(w => w.value === this.selectedUnit)?.label
    } as any;

    this.router.navigate(['/dashboard/buy/payment'], { state: { purchase } });
  }

  reset(): void {
    this.selectedUnit = 1;
    this.amount = 1;
    this.error = null;
    this.success = null;
  }
}
