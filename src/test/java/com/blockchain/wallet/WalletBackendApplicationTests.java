package com.blockchain.wallet;

import com.blockchain.wallet.service.BitcoinService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires — Fonctionnalités Bitcoin TestNet
 * Membre 1 - Backend Architect
 *
 * Pour lancer : mvn test
 */
@SpringBootTest
@TestPropertySource(properties = {
    "spring.data.mongodb.uri=mongodb://localhost:27017/test_blockchain",
    "spring.kafka.bootstrap-servers=localhost:9092"
})
class WalletBackendApplicationTests {

    private BitcoinService bitcoinService;

    @BeforeEach
    void setUp() {
        bitcoinService = new BitcoinService();
    }

    // ─── TEST 1 : Création d'adresse ──────────────────────────

    @Test
    @DisplayName("Créer une adresse BTC TestNet valide")
    void testCreateAddress() {
        BitcoinService.WalletCreationResult result = bitcoinService.createNewAddress();

        assertNotNull(result.getAddress(), "L'adresse ne doit pas être null");
        assertNotNull(result.getPublicKeyHex(), "La clé publique ne doit pas être null");
        assertNotNull(result.getPrivateKeyWIF(), "La clé privée WIF ne doit pas être null");
        assertEquals("TESTNET", result.getNetwork());

        // Les adresses TestNet commencent par 'm' ou 'n'
        assertTrue(
            result.getAddress().startsWith("m") || result.getAddress().startsWith("n"),
            "Une adresse TestNet doit commencer par 'm' ou 'n', adresse obtenue : " + result.getAddress()
        );

        System.out.println("✅ Adresse créée : " + result.getAddress());
        System.out.println("✅ Clé publique  : " + result.getPublicKeyHex());
    }

    // ─── TEST 2 : Deux adresses différentes ──────────────────

    @Test
    @DisplayName("Deux adresses générées doivent être différentes")
    void testAddressesAreUnique() {
        BitcoinService.WalletCreationResult r1 = bitcoinService.createNewAddress();
        BitcoinService.WalletCreationResult r2 = bitcoinService.createNewAddress();

        assertNotEquals(r1.getAddress(), r2.getAddress(), "Deux adresses générées doivent être uniques");
        assertNotEquals(r1.getPrivateKeyWIF(), r2.getPrivateKeyWIF(), "Deux clés privées doivent être différentes");

        System.out.println("✅ Adresse 1 : " + r1.getAddress());
        System.out.println("✅ Adresse 2 : " + r2.getAddress());
    }

    // ─── TEST 3 : Validation d'adresse ───────────────────────

    @Test
    @DisplayName("Valider une adresse TestNet correcte")
    void testValidAddress() {
        BitcoinService.WalletCreationResult result = bitcoinService.createNewAddress();
        assertTrue(bitcoinService.isValidAddress(result.getAddress()), "L'adresse générée doit être valide");
        System.out.println("✅ Adresse valide : " + result.getAddress());
    }

    @Test
    @DisplayName("Rejeter une adresse invalide")
    void testInvalidAddress() {
        assertFalse(bitcoinService.isValidAddress("adresse_invalide_123"), "Une adresse invalide doit retourner false");
        assertFalse(bitcoinService.isValidAddress(""), "Une adresse vide doit retourner false");
        System.out.println("✅ Adresses invalides correctement rejetées");
    }

    // ─── TEST 4 : Signature de message ───────────────────────

    @Test
    @DisplayName("Signer un message et vérifier la signature")
    void testSignAndVerifyMessage() {
        BitcoinService.WalletCreationResult wallet = bitcoinService.createNewAddress();
        String message = "Bonjour, je suis le propriétaire de ce wallet Bitcoin TestNet";

        // Signer
        BitcoinService.MessageSignResult signResult = bitcoinService.signMessage(message, wallet.getPrivateKeyWIF());

        assertNotNull(signResult.getSignature(), "La signature ne doit pas être null");
        assertEquals(wallet.getAddress(), signResult.getAddress(), "L'adresse doit correspondre");
        assertEquals(message, signResult.getOriginalMessage());

        // Vérifier
        boolean valid = bitcoinService.verifyMessage(wallet.getAddress(), message, signResult.getSignature());
        assertTrue(valid, "La signature doit être valide");

        System.out.println("✅ Message signé et vérifié pour : " + wallet.getAddress());
        System.out.println("✅ Signature : " + signResult.getSignature().substring(0, 20) + "...");
    }

    @Test
    @DisplayName("Une signature invalide doit être rejetée")
    void testInvalidSignature() {
        BitcoinService.WalletCreationResult wallet = bitcoinService.createNewAddress();
        boolean valid = bitcoinService.verifyMessage(wallet.getAddress(), "message", "signature_invalide");
        assertFalse(valid, "Une signature invalide doit retourner false");
        System.out.println("✅ Signature invalide correctement rejetée");
    }

    // ─── TEST 5 : Préparation de transaction ─────────────────

    @Test
    @DisplayName("Préparer une transaction valide")
    void testPrepareTransaction() {
        BitcoinService.WalletCreationResult sender = bitcoinService.createNewAddress();
        BitcoinService.WalletCreationResult receiver = bitcoinService.createNewAddress();

        BitcoinService.TransactionPreparation prep = bitcoinService.prepareTransaction(
                sender.getAddress(), receiver.getAddress(),
                50_000L, sender.getPrivateKeyWIF()
        );

        assertNotNull(prep);
        assertEquals(sender.getAddress(), prep.getFromAddress());
        assertEquals(receiver.getAddress(), prep.getToAddress());
        assertEquals(50_000L, prep.getAmountSatoshis());
        assertEquals("READY_TO_BROADCAST", prep.getStatus());

        System.out.println("✅ Transaction préparée : " + prep.getAmountSatoshis() + " sats");
    }

    @Test
    @DisplayName("Rejeter une transaction avec mauvaise clé privée")
    void testTransactionWrongKey() {
        BitcoinService.WalletCreationResult sender = bitcoinService.createNewAddress();
        BitcoinService.WalletCreationResult other = bitcoinService.createNewAddress();
        BitcoinService.WalletCreationResult receiver = bitcoinService.createNewAddress();

        // Utiliser la clé privée d'une autre adresse → doit lever une exception
        assertThrows(IllegalArgumentException.class, () ->
                bitcoinService.prepareTransaction(
                        sender.getAddress(), receiver.getAddress(),
                        50_000L, other.getPrivateKeyWIF() // Mauvaise clé !
                )
        );
        System.out.println("✅ Transaction avec mauvaise clé correctement rejetée");
    }
}
