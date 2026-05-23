package com.blockchain.kafka_service;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    private final TransactionProducer producer;

    public TestController(TransactionProducer producer) {
        this.producer = producer;
    }

    @GetMapping("/test/wallet")
    public String testWallet() {
        WalletCreatedEvent event = new WalletCreatedEvent(
                "tb1qxy2kgdygjrsqtzq2n0yrf249",
                "Mon premier wallet"
        );
        producer.sendWalletCreated(event);
        return "Wallet event envoyé !";
    }

    @GetMapping("/test/transaction")
    public String testTransaction() {
        TransactionEvent event = new TransactionEvent(
                "tb1qxy2kgdygjrsqtzq2n0yrf249",
                "tb1qw508d6qejxtdg4y5r3zarvary0c5xw7kxpjzsx",
                0.001,
                "INITIATED"
        );
        producer.sendTransaction(event);
        return "Transaction event envoyé !";
    }

    @GetMapping("/test/balance")
    public String testBalance() {
        BalanceCheckedEvent event = new BalanceCheckedEvent(
                "tb1qxy2kgdygjrsqtzq2n0yrf249",
                0.042
        );
        producer.sendBalanceChecked(event);
        return "Balance event envoyé !";
    }
}