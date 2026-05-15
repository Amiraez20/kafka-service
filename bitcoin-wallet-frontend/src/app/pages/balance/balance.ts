import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-balance',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './balance.html',
  styleUrl: './balance.css'
})
export class Balance implements OnInit {

  address: string = 'bc1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh';
  balance: number = 0;
  balanceUsd: number = 0;
  totalReceived: number = 0;
  totalSent: number = 0;
  txCount: number = 0;
  loading: boolean = true;
  error: string = '';

  ngOnInit() {
    this.useFakeData();
  }

  useFakeData() {
    this.balance = 0.00458;
    this.balanceUsd = 432.50;
    this.totalReceived = 0.0055;
    this.totalSent = 0.001;
    this.txCount = 3;
    this.loading = false;
  }
}