import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink, Router } from '@angular/router';

@Component({
  selector: 'app-send',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './send.html',
  styleUrl: './send.css'
})
export class Send {

  fromAddress: string = 'bc1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh';
  toAddress: string = '';
  amount: number = 0;
  selectedFee: string = 'slow';
  loading: boolean = false;
  success: string = '';
  error: string = '';

  fees: any = {
    slow:   { label: 'Lent',   value: 0.00001 },
    normal: { label: 'Normal', value: 0.00003 },
    fast:   { label: 'Rapide', value: 0.00005 }
  };

  constructor(private router: Router) {}

  selectFee(type: string) {
    this.selectedFee = type;
  }

  getTotal(): number {
    return this.amount + this.fees[this.selectedFee].value;
  }

  onSend() {
    this.error = '';
    this.success = '';

    if (!this.toAddress) {
      this.error = 'Veuillez entrer une adresse destinataire';
      return;
    }

    if (this.amount <= 0) {
      this.error = 'Veuillez entrer un montant valide';
      return;
    }

    this.loading = true;
    this.success = 'Transaction envoyée avec succès !';
    this.loading = false;
    setTimeout(() => this.router.navigate(['/dashboard']), 2000);
  }
}