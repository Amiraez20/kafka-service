package com.blockchain.wallet.controller;

import com.blockchain.wallet.dto.WalletDTO;
import com.blockchain.wallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrôleur REST — Tous les endpoints de l'API
 * BASE URL : http://localhost:8080/api/v1
 *
 * Endpoints :
 *   POST   /wallets                  → Créer un wallet
 *   GET    /wallets/{address}        → Obtenir un wallet
 *   GET    /wallets/user/{userId}    → Wallets d'un utilisateur
 *   GET    /balance/{address}        → Balance d'une adresse
 *   POST   /transactions/send        → Initier une transaction
 *   GET    /transactions/{address}   → Historique transactions
 *   POST   /crypto/sign              → Signer un message
 *   GET    /health                   → Santé de l'API
 *
 * Membre 1 - Backend Architect
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@CrossOrigin(origins = "${cors.allowed-origins}")
public class WalletController {

    private final WalletService walletService;

    // ─── WALLETS ─────────────────────────────────────────────

    /** POST /api/v1/wallets — Créer une nouvelle adresse BTC TestNet */
    @PostMapping("/wallets")
    public ResponseEntity<WalletDTO.ApiResponse<WalletDTO.WalletResponse>> createWallet(
            @Valid @RequestBody WalletDTO.CreateWalletRequest request) {

        log.info("POST /wallets");
        WalletDTO.WalletResponse wallet = walletService.createWallet(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(success("Wallet créé avec succès", wallet));
    }

    /** GET /api/v1/wallets/{address} — Obtenir un wallet par adresse */
    @GetMapping("/wallets/{address}")
    public ResponseEntity<WalletDTO.ApiResponse<WalletDTO.WalletResponse>> getWallet(
            @PathVariable String address) {

        log.info("GET /wallets/{}", address);
        return walletService.getWalletByAddress(address)
                .map(w -> ResponseEntity.ok(success("Wallet trouvé", w)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(error("Wallet non trouvé : " + address)));
    }

    /** GET /api/v1/wallets/user/{userId} — Lister les wallets d'un utilisateur */
    @GetMapping("/wallets/user/{userId}")
    public ResponseEntity<WalletDTO.ApiResponse<List<WalletDTO.WalletResponse>>> getUserWallets(
            @PathVariable String userId) {

        log.info("GET /wallets/user/{}", userId);
        List<WalletDTO.WalletResponse> wallets = walletService.getWalletsByUser(userId);
        return ResponseEntity.ok(success(wallets.size() + " wallet(s) trouvé(s)", wallets));
    }

    // ─── BALANCE ─────────────────────────────────────────────

    /** GET /api/v1/balance/{address} — Balance d'une adresse BTC */
    @GetMapping("/balance/{address}")
    public ResponseEntity<WalletDTO.ApiResponse<WalletDTO.BalanceResponse>> getBalance(
            @PathVariable String address) {

        log.info("GET /balance/{}", address);
        WalletDTO.BalanceResponse balance = walletService.getBalance(address);
        return ResponseEntity.ok(success("Balance récupérée", balance));
    }

    // ─── TRANSACTIONS ────────────────────────────────────────

    /** POST /api/v1/transactions/send — Initier une transaction BTC */
    @PostMapping("/transactions/send")
    public ResponseEntity<WalletDTO.ApiResponse<WalletDTO.TransactionResponse>> sendTransaction(
            @Valid @RequestBody WalletDTO.SendTransactionRequest request) {

        log.info("POST /transactions/send : {} sats", request.getAmountSatoshis());
        WalletDTO.TransactionResponse tx = walletService.sendTransaction(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(success("Transaction initiée", tx));
    }

    /** GET /api/v1/transactions/{address} — Historique des transactions d'une adresse */
    @GetMapping("/transactions/{address}")
    public ResponseEntity<WalletDTO.ApiResponse<List<WalletDTO.TransactionResponse>>> getTransactions(
            @PathVariable String address) {

        log.info("GET /transactions/{}", address);
        List<WalletDTO.TransactionResponse> txs = walletService.getTransactionsByAddress(address);
        return ResponseEntity.ok(success(txs.size() + " transaction(s)", txs));
    }

    // ─── CRYPTOGRAPHIE ───────────────────────────────────────

    /** POST /api/v1/crypto/sign — Signer un message avec clé privée (ECDSA) */
    @PostMapping("/crypto/sign")
    public ResponseEntity<WalletDTO.ApiResponse<WalletDTO.EncryptedMessageResponse>> signMessage(
            @Valid @RequestBody WalletDTO.EncryptMessageRequest request) {

        log.info("POST /crypto/sign pour : {}", request.getAddress());
        WalletDTO.EncryptedMessageResponse result = walletService.signMessage(request);
        return ResponseEntity.ok(success("Message signé avec succès", result));
    }

    // ─── HEALTH CHECK ────────────────────────────────────────

    /** GET /api/v1/health — Vérifier que l'API fonctionne */
    @GetMapping("/health")
    public ResponseEntity<WalletDTO.ApiResponse<String>> health() {
        return ResponseEntity.ok(success("API opérationnelle", "UP - BTC TestNet - Membre 1"));
    }

    // ─── HELPERS ─────────────────────────────────────────────

    private <T> WalletDTO.ApiResponse<T> success(String message, T data) {
        return WalletDTO.ApiResponse.<T>builder()
                .success(true).message(message).data(data)
                .timestamp(LocalDateTime.now().toString()).build();
    }

    private <T> WalletDTO.ApiResponse<T> error(String message) {
        return WalletDTO.ApiResponse.<T>builder()
                .success(false).message(message).data(null)
                .timestamp(LocalDateTime.now().toString()).build();
    }
}
