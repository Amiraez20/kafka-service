package com.blockchain.blockchain_service.service;

import com.blockchain.blockchain_service.dto.SendTransactionRequest;
import com.blockchain.blockchain_service.dto.WalletResponse;
import com.blockchain.blockchain_service.dto.BalanceResponse;
import com.blockchain.blockchain_service.dto.TransactionResponse;
import com.blockchain.blockchain_service.dto.MessageCryptResponse;
import org.bitcoinj.core.*;
import org.bitcoinj.crypto.KeyCrypterException;
import org.bitcoinj.net.discovery.DnsDiscovery;
import org.bitcoinj.params.TestNet3Params;
import org.bitcoinj.script.Script;
import org.bitcoinj.wallet.SendRequest;
import org.bitcoinj.wallet.Wallet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Service principal — Membre 2 Blockchain Dev.
 *
 * Fonctionnalités :
 *   1. createWallet()      → crée une adresse BTC TestNet + publie sur Kafka
 *   2. getBalance()        → interroge le wallet local + publie sur Kafka
 *   3. sendTransaction()   → envoie des BTC sur le TestNet + publie sur Kafka
 *   4. encryptMessage()    → chiffrement d'un message avec la clé privée (Base64/ECDSA)
 *
 * Chaque opération publie l'événement Kafka correspondant vers le Membre 3.
 */
@Service
public class BitcoinService {

    private static final Logger log = LoggerFactory.getLogger(BitcoinService.class);

    private final Wallet              wallet;
    private final PeerGroup           peerGroup;
    private final NetworkParameters   params;
    private final KafkaProducerService kafkaProducer;

    public BitcoinService(Wallet wallet,
                          PeerGroup peerGroup,
                          NetworkParameters params,
                          KafkaProducerService kafkaProducer) {
        this.wallet        = wallet;
        this.peerGroup     = peerGroup;
        this.params        = params;
        this.kafkaProducer = kafkaProducer;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Cycle de vie
    // ─────────────────────────────────────────────────────────────────────────

  @PostConstruct
public void startPeerGroup() {
    log.info("Démarrage du PeerGroup BitcoinJ (TestNet)…");
    peerGroup.start();
    log.info("PeerGroup démarré. Adresse principale du wallet : {}",
            wallet.currentReceiveAddress());
}

    @PreDestroy
    public void stopPeerGroup() {
        log.info("Arrêt du PeerGroup BitcoinJ…");
        peerGroup.stop();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  1. Créer un wallet (nouvelle adresse de réception)
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Génère une nouvelle adresse BTC TestNet et publie l'événement Kafka
     * "wallet-created" → reçu par le Membre 3 (TransactionConsumer).
     */
    public WalletResponse createWallet(String label) {
        Address freshAddress = wallet.freshReceiveAddress();
        String  addressStr   = freshAddress.toString();

        log.info("Nouvelle adresse créée : {} (label={})", addressStr, label);

        // ► Kafka → Membre 3
        kafkaProducer.publishWalletCreated(addressStr, label);

        return new WalletResponse(addressStr, label, "TESTNET");
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  2. Consulter la balance
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Retourne la balance confirmée (en BTC) d'une adresse gérée par ce wallet.
     * Publie l'événement "balance-checked" → reçu par le Membre 3.
     */
    public BalanceResponse getBalance(String address) {
        Coin balance = wallet.getBalance(Wallet.BalanceType.AVAILABLE);
        double btcBalance = balance.getValue() / 1e8;

        log.info("Balance pour {} : {} BTC", address, btcBalance);

        // ► Kafka → Membre 3
        kafkaProducer.publishBalanceChecked(address, btcBalance);

        return new BalanceResponse(address, btcBalance, "BTC", "TESTNET");
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  3. Envoyer une transaction
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Construit et diffuse une transaction BTC sur le TestNet.
     * Publie l'événement "transaction-initiated" → reçu par le Membre 3.
     */
    public TransactionResponse sendTransaction(SendTransactionRequest req)
            throws InsufficientMoneyException, ExecutionException,
                   InterruptedException, TimeoutException {

        Address toAddress = Address.fromString(params, req.getToAddress());
        Coin    amount    = Coin.parseCoin(String.valueOf(req.getAmount()));

        SendRequest sendReq = SendRequest.to(toAddress, amount);
        wallet.completeTx(sendReq);

        // Diffusion sur le réseau TestNet (timeout 30 s)
        TransactionBroadcast broadcast = peerGroup.broadcastTransaction(sendReq.tx);
        broadcast.future().get(30, TimeUnit.SECONDS);

        String txId   = sendReq.tx.getTxId().toString();
        String status = "INITIATED";

        log.info("Transaction diffusée : {} | {} BTC → {}", txId, req.getAmount(), req.getToAddress());

        // ► Kafka → Membre 3
        kafkaProducer.publishTransaction(req.getFromAddress(),
                                         req.getToAddress(),
                                         req.getAmount(),
                                         status);

        return new TransactionResponse(txId, req.getFromAddress(),
                                       req.getToAddress(), req.getAmount(), status);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  4. Chiffrement de message avec la clé privée
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Signe un message avec la clé privée de l'adresse indiquée (signature ECDSA).
     * Retourne la signature encodée en Base64 — vérifiable par n'importe quel
     * outil compatible Bitcoin (ex : bitcoin-cli verifymessage).
     *
     * Note : si l'adresse n'appartient pas au wallet local, une exception est levée.
     */
    public MessageCryptResponse encryptMessage(String address, String message) {
        Address addr = Address.fromString(params, address);

        // Récupère la clé privée associée à cette adresse
        ECKey key = wallet.findKeyFromAddress(addr);
        if (key == null) {
            throw new IllegalArgumentException(
                    "Adresse introuvable dans ce wallet : " + address);
        }

        // Signature ECDSA du message (compatible Bitcoin Core)
        String signature = key.signMessage(message);

        log.info("Message chiffré pour {} | sig={}", address, signature);

        return new MessageCryptResponse(address, message, signature, "ECDSA-Base64");
    }
}
