import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {

  address: string = 'bc1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh';
  balance: number = 0;
  balanceUsd: number = 0;
  received: number = 0;
  sent: number = 0;
  transactions: any[] = [];
  loading: boolean = true;
  error: string = '';

  ngOnInit() {
    this.useFakeData();
  }

  useFakeData() {
    this.balance = 0.00458;
    this.balanceUsd = 432.50;
    this.received = 0.0055;
    this.sent = 0.001;
    this.loading = false;
    this.transactions = [
      { type: 'received', address: 'bc1qar0...x8mq', amount: 0.002, date: '14 Mai 2026' },
      { type: 'sent', address: 'bc1qhm...p3kz', amount: 0.001, date: '13 Mai 2026' },
      { type: 'received', address: 'bc1qzt9...r7wl', amount: 0.0035, date: '12 Mai 2026' }
    ];
  }
}