package com.blockchain.wallet.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Data Transfer Objects — Requêtes et Réponses de l'API REST
 * Membre 1 - Backend Architect
 */
public class WalletDTO {

    // ─── REQUESTS ────────────────────────────────────────────

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CreateWalletRequest {
        @NotBlank(message = "Le label est obligatoire")
        private String label;
        private String userId;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class SendTransactionRequest {
        @NotBlank(message = "L'adresse source est obligatoire")
        private String fromAddress;

        @NotBlank(message = "L'adresse destination est obligatoire")
        private String toAddress;

        @NotNull(message = "Le montant est obligatoire")
        @Min(value = 1, message = "Le montant doit être > 0 satoshis")
        private Long amountSatoshis;

        @NotBlank(message = "La clé privée WIF est obligatoire pour signer")
        private String privateKeyWIF;

        private String memo;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class EncryptMessageRequest {
        @NotBlank(message = "L'adresse est obligatoire")
        private String address;

        @NotBlank(message = "Le message est obligatoire")
        private String message;

        @NotBlank(message = "La clé privée WIF est obligatoire")
        private String privateKeyWIF;
    }

    // ─── RESPONSES ───────────────────────────────────────────

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class WalletResponse {
        private String id;
        private String address;
        private String publicKey;
        private String label;
        private String network;
        private Long balanceSatoshis;
        private Double balanceBTC;
        private String createdAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class BalanceResponse {
        private String address;
        private Long confirmedSatoshis;
        private Double confirmedBTC;
        private Long unconfirmedSatoshis;
        private Double unconfirmedBTC;
        private String lastUpdated;
        private String network;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class TransactionResponse {
        private String id;
        private String txHash;
        private String fromAddress;
        private String toAddress;
        private Long amountSatoshis;
        private Double amountBTC;
        private Long feeSatoshis;
        private String status;
        private Integer confirmations;
        private String createdAt;
        private String network;
        private String memo;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class EncryptedMessageResponse {
        private String address;
        private String originalMessage;
        private String signature;
        private boolean verified;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;
        private String timestamp;
    }
}
