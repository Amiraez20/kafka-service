package com.blockchain.wallet.service;

import lombok.extern.slf4j.Slf4j;
import org.bitcoinj.core.*;
import org.bitcoinj.params.TestNet3Params;
import org.bitcoinj.script.Script;
import org.springframework.stereotype.Service;

/**
 * Service BitcoinJ — Interaction avec le réseau BTC TestNet
 *
 * Fonctionnalités :
 *   1. Créer une adresse BTC TestNet
 *   2. Valider une adresse BTC
 *   3. Préparer une transaction (broadcast par Membre 2)
 *   4. Signer un message avec clé privée (ECDSA)
 *   5. Vérifier une signature
 *
 * Membre 1 - Backend Architect
 */
@Slf4j
@Service
public class BitcoinService {

    private final NetworkParameters networkParams = TestNet3Params.get();

    // ─── 1. CRÉER UNE ADRESSE ────────────────────────────────

    /**
     * Génère une nouvelle paire de clés EC et une adresse BTC TestNet.
     * Les adresses TestNet commencent par 'm' ou 'n'.
     */
    public WalletCreationResult createNewAddress() {
        log.info("Génération nouvelle adresse BTC TestNet...");

        ECKey key = new ECKey();
        Address address = Address.fromKey(networkParams, key, Script.ScriptType.P2PKH);

        log.info("Adresse créée : {}", address);

        return WalletCreationResult.builder()
                .address(address.toString())
                .publicKeyHex(key.getPublicKeyAsHex())
                .privateKeyWIF(key.getPrivateKeyAsWiF(networkParams))
                .network("TESTNET")
                .build();
    }

    // ─── 2. VALIDER UNE ADRESSE ──────────────────────────────

    public void validateAddress(String addressStr) {
        try {
            Address.fromString(networkParams, addressStr);
        } catch (AddressFormatException e) {
            throw new IllegalArgumentException("Adresse Bitcoin invalide : " + addressStr);
        }
    }

    public boolean isValidAddress(String addressStr) {
        try {
            Address.fromString(networkParams, addressStr);
            return true;
        } catch (AddressFormatException e) {
            return false;
        }
    }

    // ─── 3. PRÉPARER UNE TRANSACTION ─────────────────────────

    /**
     * Valide et prépare une transaction.
     * Le broadcast réel sur TestNet est fait par Membre 2 (BitcoinJ PeerGroup).
     */
    public TransactionPreparation prepareTransaction(
            String fromAddress, String toAddress,
            Long amountSats, String privateKeyWIF) {

        log.info("Préparation tx : {} -> {} ({} sats)", fromAddress, toAddress, amountSats);

        validateAddress(fromAddress);
        validateAddress(toAddress);

        if (amountSats == null || amountSats <= 0)
            throw new IllegalArgumentException("Le montant doit être positif");

        ECKey senderKey = DumpedPrivateKey.fromBase58(networkParams, privateKeyWIF).getKey();
        Address senderAddress = Address.fromKey(networkParams, senderKey, Script.ScriptType.P2PKH);

        if (!senderAddress.toString().equals(fromAddress))
            throw new IllegalArgumentException("La clé privée ne correspond pas à l'adresse source");

        log.info("Transaction validée — en attente de broadcast par Membre 2");

        return TransactionPreparation.builder()
                .fromAddress(fromAddress)
                .toAddress(toAddress)
                .amountSatoshis(amountSats)
                .publicKeyHex(senderKey.getPublicKeyAsHex())
                .network("TESTNET")
                .status("READY_TO_BROADCAST")
                .build();
    }

    // ─── 4. SIGNER UN MESSAGE ────────────────────────────────

    /**
     * Signe un message avec la clé privée d'une adresse Bitcoin.
     * Algorithme : ECDSA (standard Bitcoin).
     * La signature prouve que tu es le propriétaire de l'adresse.
     */
    public MessageSignResult signMessage(String message, String privateKeyWIF) {
        log.info("Signature ECDSA du message...");

        try {
            ECKey key = DumpedPrivateKey.fromBase58(networkParams, privateKeyWIF).getKey();
            String signature = key.signMessage(message);
            Address address = Address.fromKey(networkParams, key, Script.ScriptType.P2PKH);

            log.info("Message signé pour adresse : {}", address);

            return MessageSignResult.builder()
                    .address(address.toString())
                    .originalMessage(message)
                    .signature(signature)
                    .publicKeyHex(key.getPublicKeyAsHex())
                    .build();

        } catch (Exception e) {
            log.error("Erreur signature : {}", e.getMessage());
            throw new RuntimeException("Impossible de signer le message : " + e.getMessage());
        }
    }

    // ─── 5. VÉRIFIER UNE SIGNATURE ───────────────────────────

    /**
     * Vérifie qu'un message a bien été signé par le propriétaire d'une adresse.
     * Permet à n'importe qui de valider la signature sans connaître la clé privée.
     */
    public boolean verifyMessage(String address, String message, String signature) {
        try {
            ECKey key = ECKey.signedMessageToKey(message, signature);
            Address recovered = Address.fromKey(networkParams, key, Script.ScriptType.P2PKH);
            boolean valid = recovered.toString().equals(address);
            log.info("Vérification signature [{}] : {}", address, valid ? "VALIDE ✓" : "INVALIDE ✗");
            return valid;
        } catch (Exception e) {
            log.error("Erreur vérification : {}", e.getMessage());
            return false;
        }
    }

    // ─── INNER RESULT CLASSES ────────────────────────────────

    @lombok.Data @lombok.Builder
    public static class WalletCreationResult {
        private String address;
        private String publicKeyHex;
        private String privateKeyWIF;
        private String network;
    }

    @lombok.Data @lombok.Builder
    public static class TransactionPreparation {
        private String fromAddress;
        private String toAddress;
        private Long amountSatoshis;
        private String publicKeyHex;
        private String network;
        private String status;
    }

    @lombok.Data @lombok.Builder
    public static class MessageSignResult {
        private String address;
        private String originalMessage;
        private String signature;
        private String publicKeyHex;
    }
}
