package com.blockchain.blockchain_service.controller;

import com.blockchain.blockchain_service.dto.*;
import com.blockchain.blockchain_service.service.BitcoinService;
import org.bitcoinj.core.InsufficientMoneyException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

/**
 * REST Controller — Membre 2 (Blockchain Dev).
 *
 * Endpoints exposés à :
 *   - Membre 1 (Backend Architect) qui injecte ce service dans ses propres controllers
 *   - Membre 5 (Frontend Angular) via les appels API
 *
 * Tous les endpoints émettent automatiquement les événements Kafka
 * vers le Membre 3 après chaque opération réussie.
 */
@RestController
@RequestMapping("/api/blockchain")
@CrossOrigin(origins = "*")   // CORS pour Angular (Membre 5)
public class BlockchainController {

    private final BitcoinService bitcoinService;

    public BlockchainController(BitcoinService bitcoinService) {
        this.bitcoinService = bitcoinService;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  POST /api/blockchain/wallet/create
    //  Body : { "label": "Mon wallet" }
    //  → Crée une nouvelle adresse BTC TestNet
    //  → Publie "wallet-created" sur Kafka (→ Membre 3)
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/wallet/create")
    public ResponseEntity<WalletResponse> createWallet(
            @RequestBody Map<String, String> body) {

        String label = body.getOrDefault("label", "default");
        WalletResponse response = bitcoinService.createWallet(label);
        return ResponseEntity.ok(response);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  GET /api/blockchain/wallet/balance/{address}
    //  → Retourne la balance BTC de l'adresse
    //  → Publie "balance-checked" sur Kafka (→ Membre 3)
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/wallet/balance/{address}")
    public ResponseEntity<BalanceResponse> getBalance(
            @PathVariable String address) {

        BalanceResponse response = bitcoinService.getBalance(address);
        return ResponseEntity.ok(response);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  POST /api/blockchain/transaction/send
    //  Body : { "fromAddress": "...", "toAddress": "...", "amount": 0.001 }
    //  → Diffuse la transaction sur BTC TestNet
    //  → Publie "transaction-initiated" sur Kafka (→ Membre 3)
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/transaction/send")
    public ResponseEntity<?> sendTransaction(
            @RequestBody SendTransactionRequest req) {
        try {
            TransactionResponse response = bitcoinService.sendTransaction(req);
            return ResponseEntity.ok(response);

        } catch (InsufficientMoneyException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Solde insuffisant : " + e.getMessage()));

        } catch (ExecutionException | InterruptedException | TimeoutException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Erreur réseau TestNet : " + e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  POST /api/blockchain/message/encrypt
    //  Body : { "address": "tb1q...", "message": "Hello World" }
    //  → Signe le message avec la clé privée ECDSA de l'adresse
    // ─────────────────────────────────────────────────────────────────────────
    @PostMapping("/message/encrypt")
    public ResponseEntity<?> encryptMessage(
            @RequestBody EncryptMessageRequest req) {
        try {
            MessageCryptResponse response =
                    bitcoinService.encryptMessage(req.getAddress(), req.getMessage());
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  GET /api/blockchain/health
    //  → Vérification rapide (utile pour les tests d'intégration du Membre 6)
    // ─────────────────────────────────────────────────────────────────────────
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status",  "UP",
                "service", "blockchain-service",
                "network", "BTC-TestNet3"
        ));
    }
}
