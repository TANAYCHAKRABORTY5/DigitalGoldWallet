import { Component } from '@angular/core';
import { UserService } from 'src/app/core/services/user.service';

@Component({
  selector: 'app-admin-users-create',
  template: `
  <div class="space-y-3">
    <div class="grid grid-cols-2 gap-3">
      <div>
        <label class="text-xs text-slate-400 mb-1 block">Name *</label>
        <input [(ngModel)]="name" placeholder="Full name" class="w-full p-2 bg-slate-800 text-slate-100 rounded border border-slate-700 text-sm focus:border-yellow-400 focus:outline-none transition" />
      </div>
      <div>
        <label class="text-xs text-slate-400 mb-1 block">Email</label>
        <input [(ngModel)]="email" placeholder="user@example.com" type="email" class="w-full p-2 bg-slate-800 text-slate-100 rounded border border-slate-700 text-sm focus:border-yellow-400 focus:outline-none transition" />
      </div>
    </div>

    <div class="flex items-center gap-2">
      <button (click)="create()" class="px-4 py-2 rounded bg-gradient-to-r from-yellow-400 to-yellow-500 text-slate-900 text-xs font-semibold hover:brightness-110 transition">
        Create User
      </button>
      <span *ngIf="error" class="text-xs text-red-400">{{ error }}</span>
      <span *ngIf="success" class="text-xs text-emerald-400">{{ success }}</span>
    </div>
  </div>
  `
})
export class AdminUsersCreateComponent {
  name = '';
  email = '';
  error = '';
  success = '';

  constructor(private userService: UserService) {}

  create() {
    this.error = '';
    this.success = '';
    if (!this.name) { this.error = 'Name is required'; return; }
    this.userService.addUser({ name: this.name, email: this.email || null }).subscribe({
      next: (r) => {
        this.success = `User "${this.name}" created successfully (ID: ${r.userId || r.id})`;
        this.name = '';
        this.email = '';
        setTimeout(() => { this.success = ''; }, 3000);
      },
      error: (e) => { this.error = e?.error?.message || 'Failed to create user'; }
    });
  }
}
