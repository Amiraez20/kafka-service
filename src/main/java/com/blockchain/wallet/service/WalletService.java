package com.blockchain.wallet.service;

import com.blockchain.wallet.dto.WalletDTO;
import com.blockchain.wallet.kafka.KafkaProducerService;
import com.blockchain.wallet.model.Transaction;
import com.blockchain.wallet.model.Wallet;
import com.blockchain.wallet.repository.TransactionRepository;
import com.blockchain.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service principal — Logique métier Wallets & Transactions
 *
 * Orchestration :
 *   BitcoinService (génération adresses, signature)
 *   + WalletRepository / TransactionRepository (MongoDB)
 *   + KafkaProducerService (événements vers autres membres)
 *   + BlockCypher API (balance en temps réel)
 *
 * Membre 1 - Backend Architect
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final BitcoinService bitcoinService;
    private final KafkaProducerService kafkaProducerService;
    private final RestTemplate restTemplate;

    // API publique BlockCypher pour les données TestNet (pas de nœud complet requis)
    private static final String BLOCKCYPHER_BASE = "https://api.blockcypher.com/v1/btc/test3";

    // ─── 1. CRÉER UN WALLET ───────────────────────────────────

    /**
     * Crée un nouveau wallet BTC TestNet :
     * 1. Génère adresse + clés via BitcoinJ
     * 2. Sauvegarde en MongoDB
     * 3. Publie événement Kafka WALLET_CREATED
     */
    public WalletDTO.WalletResponse createWallet(WalletDTO.CreateWalletRequest request) {
        log.info("Création wallet pour userId: {}", request.getUserId());

        BitcoinService.WalletCreationResult result = bitcoinService.createNewAddress();

        Wallet wallet = Wallet.builder()
                .address(result.getAddress())
                .publicKey(result.getPublicKeyHex())
                .encryptedPrivateKey(result.getPrivateKeyWIF())
                .label(request.getLabel())
                .userId(request.getUserId())
                .balanceSatoshis(0L)
                .balanceBTC(0.0)
                .network("TESTNET")
                .active(true)
                .createdAt(LocalDateTime.now())
                .lastBalanceUpdate(LocalDateTime.now())
                .build();

        Wallet saved = walletRepository.save(wallet);
        log.info("Wallet sauvegardé en MongoDB : {}", saved.getAddress());

        kafkaProducerService.publishWalletCreated(saved);

        return toWalletResponse(saved);
    }

    // ─── 2. BALANCE D'UNE ADRESSE ────────────────────────────

    /**
     * Récupère la balance via API BlockCypher (TestNet).
     * Met à jour MongoDB et publie un événement Kafka.
     * Fallback sur MongoDB si l'API est indisponible.
     */
    public WalletDTO.BalanceResponse getBalance(String address) {
        log.info("Récupération balance : {}", address);
        bitcoinService.validateAddress(address);

        try {
            String url = BLOCKCYPHER_BASE + "/addrs/" + address + "/balance";
            Map<String, Object> resp = restTemplate.getForObject(url, Map.class);

            if (resp != null) {
                Long confirmed = toLong(resp.get("balance"));
                Long unconfirmed = toLong(resp.get("unconfirmed_balance"));

                // Mise à jour MongoDB
                walletRepository.findByAddress(address).ifPresent(w -> {
                    w.setBalanceSatoshis(confirmed);
                    w.setBalanceBTC(tobtc(confirmed));
                    w.setLastBalanceUpdate(LocalDateTime.now());
                    walletRepository.save(w);
                });

                kafkaProducerService.publishBalanceUpdated(address, confirmed);

                return WalletDTO.BalanceResponse.builder()
                        .address(address)
                        .confirmedSatoshis(confirmed)
                        .confirmedBTC(tobtc(confirmed))
                        .unconfirmedSatoshis(unconfirmed)
                        .unconfirmedBTC(tobtc(unconfirmed))
                        .lastUpdated(now())
                        .network("TESTNET")
                        .build();
            }
        } catch (Exception e) {
            log.warn("BlockCypher indisponible, fallback MongoDB : {}", e.getMessage());
        }

        // Fallback MongoDB
        return walletRepository.findByAddress(address)
                .map(w -> WalletDTO.BalanceResponse.builder()
                        .address(address)
                        .confirmedSatoshis(w.getBalanceSatoshis())
                        .confirmedBTC(w.getBalanceBTC())
                        .unconfirmedSatoshis(0L)
                        .unconfirmedBTC(0.0)
                        .lastUpdated(w.getLastBalanceUpdate() != null ? w.getLastBalanceUpdate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : "N/A")
                        .network("TESTNET")
                        .build())
                .orElseThrow(() -> new RuntimeException("Adresse non trouvée : " + address));
    }

    // ─── 3. INITIER UNE TRANSACTION ──────────────────────────

    /**
     * Initie une transaction BTC :
     * 1. Valide via BitcoinService
     * 2. Sauvegarde en MongoDB (status PENDING)
     * 3. Publie événement Kafka → Membre 2 va broadcaster sur BTC TestNet
     */
    public WalletDTO.TransactionResponse sendTransaction(WalletDTO.SendTransactionRequest req) {
        log.info("Initiation tx : {} -> {} ({} sats)", req.getFromAddress(), req.getToAddress(), req.getAmountSatoshis());

        bitcoinService.prepareTransaction(
                req.getFromAddress(), req.getToAddress(),
                req.getAmountSatoshis(), req.getPrivateKeyWIF());

        Transaction tx = Transaction.builder()
                .fromAddress(req.getFromAddress())
                .toAddress(req.getToAddress())
                .amountSatoshis(req.getAmountSatoshis())
                .amountBTC(tobtc(req.getAmountSatoshis()))
                .feeSatoshis(10_000L) // ~0.0001 BTC frais TestNet
                .status(Transaction.TransactionStatus.PENDING)
                .confirmations(0)
                .createdAt(LocalDateTime.now())
                .network("TESTNET")
                .memo(req.getMemo())
                .type(Transaction.TransactionType.SEND)
                .build();

        Transaction saved = transactionRepository.save(tx);
        log.info("Transaction PENDING sauvegardée : {}", saved.getId());

        kafkaProducerService.publishTransactionInitiated(saved, req.getPrivateKeyWIF());

        return toTransactionResponse(saved);
    }

    // ─── 4. SIGNER UN MESSAGE ────────────────────────────────

    public WalletDTO.EncryptedMessageResponse signMessage(WalletDTO.EncryptMessageRequest req) {
        log.info("Signature message pour : {}", req.getAddress());

        BitcoinService.MessageSignResult result = bitcoinService.signMessage(req.getMessage(), req.getPrivateKeyWIF());
        boolean valid = bitcoinService.verifyMessage(result.getAddress(), req.getMessage(), result.getSignature());

        return WalletDTO.EncryptedMessageResponse.builder()
                .address(result.getAddress())
                .originalMessage(req.getMessage())
                .signature(result.getSignature())
                .verified(valid)
                .build();
    }

    // ─── 5. LISTER LES WALLETS ───────────────────────────────

    public List<WalletDTO.WalletResponse> getWalletsByUser(String userId) {
        return walletRepository.findByUserIdAndActiveTrue(userId)
                .stream().map(this::toWalletResponse).collect(Collectors.toList());
    }

    public Optional<WalletDTO.WalletResponse> getWalletByAddress(String address) {
        return walletRepository.findByAddress(address).map(this::toWalletResponse);
    }

    public List<WalletDTO.TransactionResponse> getTransactionsByAddress(String address) {
        return transactionRepository.findByFromAddressOrToAddress(address, address)
                .stream().map(this::toTransactionResponse).collect(Collectors.toList());
    }

    // ─── HELPERS ─────────────────────────────────────────────

    private double tobtc(Long sats) { return sats == null ? 0.0 : sats / 100_000_000.0; }
    private Long toLong(Object val) { return val == null ? 0L : ((Number) val).longValue(); }
    private String now() { return LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME); }

    private WalletDTO.WalletResponse toWalletResponse(Wallet w) {
        return WalletDTO.WalletResponse.builder()
                .id(w.getId()).address(w.getAddress()).publicKey(w.getPublicKey())
                .label(w.getLabel()).network(w.getNetwork())
                .balanceSatoshis(w.getBalanceSatoshis()).balanceBTC(w.getBalanceBTC())
                .createdAt(w.getCreatedAt() != null ? w.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)
                .build();
    }

    private WalletDTO.TransactionResponse toTransactionResponse(Transaction tx) {
        return WalletDTO.TransactionResponse.builder()
                .id(tx.getId()).txHash(tx.getTxHash())
                .fromAddress(tx.getFromAddress()).toAddress(tx.getToAddress())
                .amountSatoshis(tx.getAmountSatoshis()).amountBTC(tx.getAmountBTC())
                .feeSatoshis(tx.getFeeSatoshis()).status(tx.getStatus().name())
                .confirmations(tx.getConfirmations()).network(tx.getNetwork()).memo(tx.getMemo())
                .createdAt(tx.getCreatedAt() != null ? tx.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) : null)
                .build();
    }
}
