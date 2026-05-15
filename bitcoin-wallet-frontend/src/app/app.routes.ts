import { Routes } from '@angular/router';
import { Dashboard } from './pages/dashboard/dashboard';
import { Send } from './pages/send/send';
import { Balance } from './pages/balance/balance';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: Dashboard },
  { path: 'send', component: Send },
  { path: 'balance', component: Balance },
];
