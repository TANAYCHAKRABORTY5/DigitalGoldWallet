import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/core/auth/login-signup/auth.service';
import { PaymentService } from 'src/app/core/services/payment.service';
import { GoldPurchaseService } from 'src/app/core/services/gold-purchase.service';
import { UserService } from 'src/app/core/services/user.service';

@Component({
  selector: 'app-dashboard-buy-payment',
  templateUrl: './dashboard-buy-payment.component.html'
})
export class DashboardBuyPaymentComponent implements OnInit {
  purchaseDetails: any = null;
  methods = [

    { label: 'Credit Card', value: 'CREDIT_CARD' },
    { label: 'Debit Card', value: 'DEBIT_CARD' },
    { label: 'Google Pay', value: 'GOOGLE_PAY' },
    { label: 'Amazon Pay', value: 'AMAZON_PAY' },
    { label: 'PhonePe', value: 'PHONEPE' },
    { label: 'Paytm', value: 'PAYTM' },
    { label: 'Bank Transfer', value: 'BANK_TRANSFER' }
  ];

  selectedMethod: string = 'CREDIT_CARD';
  processing = false;
  error: string | null = null;
  success: string | null = null;

  // manual inputs when no purchaseDetails
  manualAmount: number | null = null;
  manualGrams: number | null = null;

  constructor(private router: Router, private auth: AuthService, private paymentService: PaymentService, private goldPurchase: GoldPurchaseService, private userService: UserService) {}

  ngOnInit(): void {
    // Prefer using history.state to safely read navigation state. This works even when
    // the router navigation object is unavailable (for example after a full page reload)
    // and avoids TypeScript index-signature complaints.
    const st = (history && history.state) ? (history.state as any) : {};
    this.purchaseDetails = st?.purchase ?? null;

    // If purchaseDetails present, prefill amount and grams so inputs are auto-filled
    if (this.purchaseDetails) {
      this.selectedMethod = 'CREDIT_CARD';
      this.manualAmount = Number(this.purchaseDetails.total) || null;
      this.manualGrams = Number(this.purchaseDetails.grams) || null;
    }
  }

  canConfirm(): boolean {
    if (this.processing) return false;
    const userId = this.auth.getUserId();
    if (!userId) return false;

    if (this.purchaseDetails) return true; // have everything from buy flow

    // manual flow: must have amount entered
    return (this.manualAmount !== null && this.manualAmount > 0);
  }

  confirmPayment(): void {
    if (!this.canConfirm()) { this.error = 'Missing required details or user not identified.'; return; }
    this.processing = true;
    this.error = null;

    const userId = this.auth.getUserId();
    if (!userId) { this.error = 'User not identified'; this.processing = false; return; }

    let amountToPay = 0;
    if (this.purchaseDetails) {
      amountToPay = Number(this.purchaseDetails.total) || 0;
    } else {
      amountToPay = Number(this.manualAmount) || 0;
    }

    const paymentPayload = {
      userId: userId,
      amount: amountToPay,
      paymentMethod: this.selectedMethod,
      paymentTransactionType: 'DEBITED_FROM_WALLET',
      paymentStatus: 'SUCCESS'
    };

    this.paymentService.addPayment(paymentPayload).subscribe({
      next: (p) => {
        const paymentId = p?.id;
        if (this.purchaseDetails) {
          // create gold purchase with paymentId
          const purchasePayload = { quantity: this.purchaseDetails.grams, paymentId };
          this.goldPurchase.purchaseGold(purchasePayload).subscribe({
            next: (r) => {
              // notify immediately (and again after a short delay) so dashboards refresh even if backend is slightly delayed
              this.userService.notifyHoldingsChanged({ userId, virtualDelta: Number(this.purchaseDetails.grams) || 0 });
              setTimeout(() => this.userService.notifyHoldingsChanged({ userId, virtualDelta: Number(this.purchaseDetails.grams) || 0 }), 700);

              // Persist a transaction history record in backend
              const tx = {
                userId: userId,
                branchId: null,
                transactionType: 'GOLD_PURCHASE',
                transactionStatus: 'SUCCESS',
                quantity: Number(this.purchaseDetails.grams) || 0,
                amount: Number(this.purchaseDetails.total) || 0
              };
              this.userService.addTransaction(tx).subscribe({
                next: () => {
                  // notify other components that holdings changed
                  this.userService.notifyHoldingsChanged({ userId, virtualDelta: Number(this.purchaseDetails.grams) || 0 });

                  this.processing = false;
                  this.success = 'Payment & Purchase successful';
                  setTimeout(() => { this.router.navigate(['/dashboard/transactions']); }, 800);
                },
                error: (e) => { this.processing = false; this.error = e?.error?.message || e?.message || 'Failed to save transaction'; }
              });
            },
            error: (e) => { this.processing = false; this.error = e?.error?.message || e?.message || 'Purchase failed after payment'; }
          });
        } else if (this.manualGrams && this.manualGrams > 0) {
          // create purchase since user provided grams
          const purchasePayload = { quantity: this.manualGrams, paymentId };
          this.goldPurchase.purchaseGold(purchasePayload).subscribe({
            next: (r) => {
              // notify immediately (and again after a short delay) so dashboards refresh even if backend is slightly delayed
              this.userService.notifyHoldingsChanged({ userId, virtualDelta: Number(this.manualGrams) || 0 });
              setTimeout(() => this.userService.notifyHoldingsChanged({ userId, virtualDelta: Number(this.manualGrams) || 0 }), 700);

              const tx = {
                userId: userId,
                branchId: null,
                transactionType: 'GOLD_PURCHASE',
                transactionStatus: 'SUCCESS',
                quantity: Number(this.manualGrams) || 0,
                amount: Number(this.manualAmount) || 0
              };
              this.userService.addTransaction(tx).subscribe({
                next: () => {
                  // notify other components that holdings changed
                  this.userService.notifyHoldingsChanged({ userId, virtualDelta: Number(this.manualGrams) || 0 });

                  this.processing = false;
                  this.success = 'Payment & Purchase successful';
                  setTimeout(() => { this.router.navigate(['/dashboard/transactions']); }, 800);
                },
                error: (e) => { this.processing = false; this.error = e?.error?.message || e?.message || 'Failed to save transaction'; }
              });
            },
            error: (e) => { this.processing = false; this.error = e?.error?.message || e?.message || 'Purchase failed after payment'; }
          });
        } else {
          // standalone payment
          const tx = {
            userId: userId,
            branchId: null,
            transactionType: 'PAYMENT',
            transactionStatus: 'SUCCESS',
            quantity: null,
            amount: Number(paymentPayload.amount) || 0
          };
          this.userService.addTransaction(tx).subscribe({
            next: () => {
              // notify other components that holdings changed (for payments that may affect balances)
              this.userService.notifyHoldingsChanged({ userId });
              setTimeout(() => this.userService.notifyHoldingsChanged({ userId }), 700);

              this.processing = false;
              this.success = 'Payment recorded successfully';
              setTimeout(() => { this.router.navigate(['/dashboard/payments']); }, 800);
            },
            error: (e) => { this.processing = false; this.error = e?.error?.message || e?.message || 'Failed to save transaction'; }
          });
        }
      },
      error: (e) => { this.processing = false; this.error = e?.error?.message || e?.message || 'Payment failed'; }
    });
  }

  cancel(): void {
    this.router.navigate(['/dashboard/buy']);
  }
}
