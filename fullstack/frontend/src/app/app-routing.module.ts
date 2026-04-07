import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './core/login.component';
import { MainLayoutComponent } from './layout/main-layout.component';
import { PassengerDashboardComponent } from './features/passenger/passenger-dashboard.component';
import { DispatcherDashboardComponent } from './features/dispatcher/dispatcher-dashboard.component';
import { AdminDashboardComponent } from './features/admin/admin-dashboard.component';
import { AuthGuard } from './core/auth.guard';

const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: MainLayoutComponent,
    canActivate: [AuthGuard],
    children: [
      { path: 'passenger', component: PassengerDashboardComponent, data: { roles: ['PASSENGER', 'DISPATCHER', 'ADMIN'] } },
      { path: 'dispatcher', component: DispatcherDashboardComponent, data: { roles: ['DISPATCHER', 'ADMIN'] } },
      { path: 'admin', component: AdminDashboardComponent, data: { roles: ['ADMIN'] } },
      { path: '', redirectTo: 'passenger', pathMatch: 'full' }
    ]
  },
  { path: '**', redirectTo: 'passenger' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}
