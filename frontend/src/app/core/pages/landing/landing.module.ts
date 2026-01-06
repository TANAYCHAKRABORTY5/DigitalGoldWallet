import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AboutComponent } from './about';
import { FeaturesComponent } from './features';
import { FooterComponent } from './footer';
import { HeroComponent } from './hero';
import { HomeComponent } from './home';
import { LandingComponent } from './landing.component';
import { NavbarComponent } from './navbar';
import { PricingComponent } from './pricing';



@NgModule({
  declarations: [
    LandingComponent,
    NavbarComponent,
    HeroComponent,
    FeaturesComponent,
    PricingComponent,
    AboutComponent,
    FooterComponent,
    HomeComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    RouterModule.forChild([{ path: '', component: LandingComponent }])
  ]
})
export class LandingModule {}
