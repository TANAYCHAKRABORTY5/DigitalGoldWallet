import { Component } from '@angular/core';
import { AuthService } from 'src/app/core/auth/login-signup/auth.service';

@Component({
  selector: 'app-dashboard-sidebar',
  templateUrl: './dashboard-sidebar.component.html',
  styleUrls: ['./dashboard-sidebar.component.css']
})
export class DashboardSidebarComponent {
  year = new Date().getFullYear();
  isAdmin: boolean = false;

  constructor(private authService: AuthService) {
    this.isAdmin = this.authService.isAdmin();
  }
}
