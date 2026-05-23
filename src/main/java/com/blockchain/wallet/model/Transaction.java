package com.blockchain.wallet.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Entité Transaction BTC — stockée dans MongoDB
 * Membre 1 - Backend Architect
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "transactions")
public class Transaction {

    @Id
    private String id;

    /** Hash de la transaction sur la blockchain BTC */
    @Indexed(unique = true, sparse = true)
    private String txHash;

    /** Adresse source */
    private String fromAddress;

    /** Adresse destination */
    private String toAddress;

    /** Montant en Satoshis */
    private Long amountSatoshis;

    /** Montant en BTC */
    private Double amountBTC;

    /** Frais de transaction en Satoshis */
    private Long feeSatoshis;

    /** Statut actuel de la transaction */
    private TransactionStatus status;

    /** Nombre de confirmations sur la blockchain */
    private Integer confirmations;

    /** Hauteur du bloc contenant la transaction */
    private Long blockHeight;

    /** Date de création */
    private LocalDateTime createdAt;

    /** Date de confirmation */
    private LocalDateTime confirmedAt;

    /** Réseau : TESTNET */
    private String network;

    /** Message/memo optionnel */
    private String memo;

    /** Type de transaction */
    private TransactionType type;

    public enum TransactionStatus {
        PENDING,     // En attente de broadcast
        BROADCAST,   // Envoyée sur le réseau, pas encore confirmée
        CONFIRMED,   // 1+ confirmation
        COMPLETED,   // 6+ confirmations
        FAILED,      // Échec
        CANCELLED    // Annulée
    }

    public enum TransactionType {
        SEND,        // Envoi
        RECEIVE,     // Réception
        INTERNAL     // Interne
    }
}
