import { Component, OnInit } from '@angular/core';
import { LandingContentService, LandingContent } from '../../services/landing-content.service';

@Component({
  selector: 'app-landing',
  templateUrl: './landing.component.html',
  styleUrls: ['./landing.component.css']
})
export class LandingComponent implements OnInit {
  content: LandingContent | null = null;

  constructor(private landingService: LandingContentService) {}

  ngOnInit(): void {
    this.landingService.getContent().subscribe(c => (this.content = c));
  }
}
