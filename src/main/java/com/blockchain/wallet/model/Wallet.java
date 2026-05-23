package com.blockchain.wallet.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Entité Wallet — stockée dans MongoDB
 * Représente une adresse BTC TestNet
 * Membre 1 - Backend Architect
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "wallets")
public class Wallet {

    @Id
    private String id;

    /** Adresse Bitcoin publique TestNet (ex: mxyz...) */
    @Indexed(unique = true)
    private String address;

    /** Clé publique en hexadécimal */
    private String publicKey;

    /**
     * Clé privée au format WIF (Wallet Import Format)
     * ⚠️ En production : toujours chiffrer avec AES avant de stocker
     */
    private String encryptedPrivateKey;

    /** Nom/label donné au wallet */
    private String label;

    /** ID de l'utilisateur propriétaire */
    private String userId;

    /** Balance confirmée en Satoshis (1 BTC = 100 000 000 satoshis) */
    private Long balanceSatoshis;

    /** Balance formatée en BTC */
    private Double balanceBTC;

    /** Date de création */
    private LocalDateTime createdAt;

    /** Dernière mise à jour de la balance */
    private LocalDateTime lastBalanceUpdate;

    /** Réseau utilisé : TESTNET */
    private String network;

    /** Wallet actif ou archivé */
    private boolean active;
}
