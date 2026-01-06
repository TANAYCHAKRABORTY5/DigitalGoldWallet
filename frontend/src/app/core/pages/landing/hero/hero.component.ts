import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-hero',
  templateUrl: './hero.component.html',
  styleUrls: ['./hero.component.css']
})
export class HeroComponent {
  @Input() hero: { title?: string; subtitle?: string; ctas?: { text: string; link: string }[] } | undefined;
  @Input() snapshot: { walletBalance?: string; digitalHoldings?: string; goldPrice?: string } | undefined;
}
