import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class WalletService {

  private apiUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  getBalance(address: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/wallet/${address}/balance`);
  }

  getTransactions(address: string): Observable<any> {
    return this.http.get(`${this.apiUrl}/wallet/${address}/transactions`);
  }

  sendBitcoin(from: string, to: string, amount: number): Observable<any> {
    return this.http.post(`${this.apiUrl}/transaction/send`, {
      fromAddress: from,
      toAddress: to,
      amount: amount
    });
  }

  createWallet(): Observable<any> {
    return this.http.post(`${this.apiUrl}/wallet/create`, {});
  }

}