import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/core/auth/login-signup/auth.service';
import { UserService } from 'src/app/core/services/user.service';

@Component({
  selector: 'app-dashboard-header',
  templateUrl: './dashboard-header.component.html',
  styleUrls: ['./dashboard-header.component.css']
})
export class DashboardHeaderComponent implements OnInit {
  userName = 'User';
  userId = '';

  constructor(private router: Router, public authService: AuthService, private userService: UserService) {}

  ngOnInit() {
    // Try to get username from local storage via AuthService
    const username = this.authService.getUsername();
    const id = this.authService.getUserId();

    if (username) {
      this.userName = username;
      this.userId = id ? `U${id}` : '';
      return;
    }

    // If username not available but userId exists, fetch user from backend
    if (id) {
      this.userService.getUserById(id).subscribe({
        next: (user) => {
          this.userName = user?.name || `User`;
          this.userId = user?.userId ? `U${user.userId}` : `U${id}`;
          // cache username for future
          this.authService.saveUsername(this.userName);
        },
        error: () => {
          this.userName = 'User';
          this.userId = `U${id}`;
        }
      });
    }
  }

  getFirstLetter(): string {
    return this.userName ? this.userName.charAt(0).toUpperCase() : 'U';
  }

  logout() {
    this.authService.logout();
    // Redirect to login page
    this.router.navigate(['/login']);
  }
}
