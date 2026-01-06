import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

export interface LandingContent {
  hero: { title: string; subtitle: string; ctas?: { text: string; link: string }[] };
  features: { icon?: string; title: string; description: string }[];
  testimonials?: { name: string; quote: string }[];
  snapshot?: { walletBalance?: string; digitalHoldings?: string; goldPrice?: string };
}

const FALLBACK: LandingContent = {
  hero: {
    title: 'Own Digital Gold in Seconds.',
    subtitle: 'Buy, store and convert digital gold securely with live pricing and instant settlement.',
    ctas: [{ text: 'Get Started', link: '/register' }, { text: 'Log in', link: '/login' }]
  },
  features: [
    { icon: '🛡️', title: 'Secure Storage', description: 'Your gold is stored in insured, regulated vaults with bank-grade encryption.' },
    { icon: '⚡', title: 'Instant Purchase', description: 'Buy gold in seconds with UPI, netbanking or cards – no paperwork.' },
    { icon: '🔄', title: 'Easy Conversion', description: 'Convert digital gold to physical delivery through verified vendor branches.' },
    { icon: '✅', title: 'Transparent Pricing', description: 'Live vendor rates, clear spreads and complete transaction history for every gram.' }
  ],
  testimonials: [
    { name: 'Asha K.', quote: 'Easy and trustworthy — I started saving in gold within minutes.' },
    { name: 'Ravi P.', quote: 'Instant purchases and clear charges. Highly recommended.' }
  ],
  snapshot: { walletBalance: '₹ 0', digitalHoldings: '0 g', goldPrice: '₹ 0 / g' }
};

@Injectable({ providedIn: 'root' })
export class LandingContentService {
  constructor(private http: HttpClient) {}

  getContent(): Observable<LandingContent> {
    return this.http.get<LandingContent>('/assets/landing.json').pipe(catchError(() => of(FALLBACK)));
  }
}

