import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { DashboardComponent } from './dashboard.component';
import { DashboardHeaderComponent } from './dashboard-header/dashboard-header.component';
import { DashboardHomeComponent } from './dashboard-home/dashboard-home.component';
import { DashboardLayoutComponent } from './dashboard-layout/dashboard-layout.component';
import { DashboardSidebarComponent } from './dashboard-sidebar/dashboard-sidebar.component';
import { AdminGuard } from 'src/app/core/guards/admin.guard';
import { DashboardHoldingsComponent } from './dashboard-holdings/dashboard-holdings.component';
import { DashboardBuyComponent } from './dashboard-buy/dashboard-buy.component';
import { DashboardBuyPaymentComponent } from './dashboard-buy/dashboard-buy-payment.component';
import { DashboardTransactionsComponent } from './dashboard-transactions/dashboard-transactions.component';
import { DashboardPaymentsComponent } from './dashboard-payments/dashboard-payments.component';
import { DashboardProfileComponent } from './dashboard-profile/dashboard-profile.component';
import { AdminUsersComponent } from './admin-users/admin-users.component';
import { AdminUsersCreateComponent } from './admin-users/admin-users-create.component';
import { AdminVendorsComponent } from './admin-vendors/admin-vendors.component';
import { AdminReportsComponent } from './admin-reports/admin-reports.component';
import { DashboardDebugComponent } from './dashboard-debug/dashboard-debug.component';
import { DashboardApiComponent } from './dashboard-api/dashboard-api.component';

@NgModule({
  declarations: [DashboardComponent,
    DashboardHeaderComponent,
    DashboardHomeComponent,
    DashboardLayoutComponent,
    DashboardSidebarComponent,
    DashboardHoldingsComponent,
    DashboardBuyComponent,
    DashboardBuyPaymentComponent,
    DashboardTransactionsComponent,
    DashboardPaymentsComponent,
    DashboardProfileComponent,
    AdminUsersComponent,
    AdminUsersCreateComponent,
    AdminVendorsComponent,
    AdminReportsComponent,
    DashboardDebugComponent,
    DashboardApiComponent
  ],
  imports: [CommonModule,
    FormsModule,
    RouterModule.forChild([
      {
        path: '',
        component: DashboardLayoutComponent,
        children: [
          { path: '', component: DashboardHomeComponent },
          { path: 'holdings', component: DashboardHoldingsComponent },
          { path: 'buy', component: DashboardBuyComponent },
          { path: 'buy/payment', component: DashboardBuyPaymentComponent },
          { path: 'transactions', component: DashboardTransactionsComponent },
          { path: 'payments', component: DashboardPaymentsComponent },
          { path: 'profile', component: DashboardProfileComponent },
          { path: 'admin/users', component: AdminUsersComponent },
          { path: 'admin/vendors', component: AdminVendorsComponent },
          { path: 'admin/reports', component: AdminReportsComponent },
          { path: 'debug', component: DashboardDebugComponent },
          { path: 'api', component: DashboardApiComponent, canActivate: [AdminGuard] }
        ]
      }
    ])]
})
export class DashboardModule {}
