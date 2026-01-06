import { Component, OnInit } from '@angular/core';
import { UserService } from 'src/app/core/services/user.service';
import { AuthService } from 'src/app/core/auth/login-signup/auth.service';

@Component({
  selector: 'app-admin-users',
  templateUrl: './admin-users.component.html'
})
export class AdminUsersComponent implements OnInit {
  users: any[] = [];
  filteredUsers: any[] = [];
  loading = false;
  error = '';
  success = '';
  searchQuery = '';

  // Selected user for the "View" modal
  selectedUser: any = null;
  showRawUserJson = false;

  constructor(private userService: UserService, private auth: AuthService) {}

  ngOnInit(): void {
    this.loading = true;
    this.userService.getAllUsers().subscribe({
      next: (res) => {
        this.users = Array.isArray(res) ? res : [];
        this.filteredUsers = this.users;
        this.loading = false;
      },
      error: (e) => {
        if (e?.status === 403) {
          this.error = 'Forbidden: admin role required to view all users';
        } else {
          this.error = 'Failed to load users';
        }
        this.loading = false;
      }
    });
  }

  onSearch(query: string): void {
    this.searchQuery = query.toLowerCase();
    this.filteredUsers = this.users.filter(user =>
      (user.name && user.name.toLowerCase().includes(this.searchQuery)) ||
      (user.email && user.email.toLowerCase().includes(this.searchQuery)) ||
      (user.userId && user.userId.toString().includes(this.searchQuery)) ||
      (user.id && user.id.toString().includes(this.searchQuery))
    );
  }

  clearSearch(): void {
    this.searchQuery = '';
    this.filteredUsers = this.users;
  }

  promoteToAdmin(u: any) {
    this.error = '';
    const email = u.email;
    if (!email) { this.error = 'User has no email'; return; }
    this.userService.promoteUserToAdmin(email).subscribe({
      next: (res) => {
        // show success and refresh list
        this.loading = true;
        this.userService.getAllUsers().subscribe({
          next: (r) => {
            this.users = Array.isArray(r) ? r : [];
            this.filteredUsers = this.users;
            this.loading = false;
            this.success = 'User promoted';
            setTimeout(() => this.success = '', 3000);
          },
          error: () => { this.loading = false; }
        });
      },
      error: (e) => { this.error = e?.error?.message || 'Failed to promote user'; }
    });
  }

  // Open the user details modal
  viewUser(u: any) {
    this.selectedUser = u || null;
    this.showRawUserJson = false;
  }

  // Close the modal
  closeUserView() {
    this.selectedUser = null;
    this.showRawUserJson = false;
  }

  isCurrentAdmin(): boolean {
    return this.auth.isAdmin();
  }
}
