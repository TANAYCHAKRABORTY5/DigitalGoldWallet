import { Component, OnInit } from '@angular/core';
import { AuthService } from 'src/app/core/auth/login-signup/auth.service';
import { UserService } from 'src/app/core/services/user.service';

@Component({
  selector: 'app-dashboard-profile',
  templateUrl: './dashboard-profile.component.html'
})
export class DashboardProfileComponent implements OnInit {
  user: any = null;
  editedUser: any = null;
  loading = false;
  error = '';
  editMode = false;
  savingProfile = false;

  constructor(private auth: AuthService, private userService: UserService) {}

  ngOnInit(): void {
    const id = this.auth.getUserId();
    if (id) { this.loadProfile(id); return; }

    const username = this.auth.getUsername() || this.auth.getUsernameFromToken();
    if (!username) { this.error = 'User not identified'; return; }

    this.loading = true;
    this.userService.getUsersByName(username).subscribe({
      next: (users) => {
        this.loading = false;
        if (Array.isArray(users) && users.length > 0) {
          const uid = Number(users[0].userId || users[0].id);
          this.auth.saveUserId(uid);
          this.loadProfile(uid);
        } else {
          // create minimal Users profile and retry
          const payload = { name: username, email: null };
          this.userService.addUser(payload).subscribe({
            next: (created) => {
              const newId = Number(created.userId || created.id);
              this.auth.saveUserId(newId);
              this.loadProfile(newId);
            },
            error: () => { this.error = 'User not found and failed to create profile'; }
          });
        }
      },
      error: () => { this.loading = false; this.error = 'Failed to lookup user'; }
    });
  }

  private loadProfile(id: number) {
    this.loading = true;
    this.userService.getUserById(id).subscribe({
      next: (u) => { this.user = u; this.loading = false; },
      error: () => { this.error = 'Failed to load profile'; this.loading = false; }
    });
  }

  toggleEditMode(): void {
    this.editMode = !this.editMode;
    if (this.editMode) {
      // Create a deep copy of user for editing
      this.editedUser = JSON.parse(JSON.stringify(this.user));
      // Ensure address object exists
      if (!this.editedUser.address) {
        this.editedUser.address = {};
      }
    }
    this.error = '';
  }

  cancelEdit(): void {
    this.editMode = false;
    this.editedUser = null;
    this.error = '';
  }

  saveProfile(): void {
    if (!this.editedUser.name || this.editedUser.name.trim() === '') {
      this.error = 'Name is required';
      return;
    }

    this.savingProfile = true;
    this.error = '';

    const userId = this.user.userId || this.user.id;

    // Update user profile
    this.userService.updateUser(userId, this.editedUser).subscribe({
      next: (updatedUser) => {
        this.user = updatedUser;
        this.editMode = false;
        this.editedUser = null;
        this.savingProfile = false;
      },
      error: (err) => {
        this.savingProfile = false;
        this.error = 'Failed to update profile: ' + (err.error?.message || err.message || 'Unknown error');
      }
    });
  }
}
