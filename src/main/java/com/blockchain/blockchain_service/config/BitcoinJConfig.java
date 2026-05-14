package com.blockchain.blockchain_service.config;

import org.bitcoinj.core.NetworkParameters;
import org.bitcoinj.net.discovery.DnsDiscovery;
import org.bitcoinj.params.TestNet3Params;
import org.bitcoinj.store.SPVBlockStore;
import org.bitcoinj.core.BlockChain;
import org.bitcoinj.core.PeerGroup;
import org.bitcoinj.wallet.Wallet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;

/**
 * Configuration BitcoinJ — réseau BTC TestNet3.
 *
 * Crée ou recharge un wallet SPV persisté sur disque.
 * Le PeerGroup se connecte automatiquement au TestNet via DNS discovery.
 *
 * NOTE : Le PeerGroup est démarré dans BitcoinService (@PostConstruct)
 *        pour ne pas bloquer le démarrage de Spring.
 */
@Configuration
public class BitcoinJConfig {

    private static final Logger log = LoggerFactory.getLogger(BitcoinJConfig.class);

    @Value("${bitcoinj.wallet.directory:./btc-wallet}")
    private String walletDirectory;

    @Value("${bitcoinj.wallet.filename:testnet.wallet}")
    private String walletFilename;

    @Bean
    public NetworkParameters networkParameters() {
        return TestNet3Params.get();
    }

    @Bean
    public Wallet wallet(NetworkParameters params) throws Exception {
        File dir  = new File(walletDirectory);
        File file = new File(dir, walletFilename);
        dir.mkdirs();

        if (file.exists()) {
            log.info("Chargement du wallet existant : {}", file.getAbsolutePath());
            return Wallet.loadFromFile(file);
        } else {
            log.info("Création d'un nouveau wallet TestNet : {}", file.getAbsolutePath());
            Wallet w = Wallet.createDeterministic(params,
                    org.bitcoinj.script.Script.ScriptType.P2PKH);
            w.autosaveToFile(file, 500, java.util.concurrent.TimeUnit.MILLISECONDS, null);
            return w;
        }
    }

    @Bean
    public SPVBlockStore spvBlockStore(NetworkParameters params) throws Exception {
        File dir  = new File(walletDirectory);
        dir.mkdirs();
        File chainFile = new File(dir, "testnet.spvchain");
        return new SPVBlockStore(params, chainFile);
    }

    @Bean
    public BlockChain blockChain(NetworkParameters params,
                                 Wallet wallet,
                                 SPVBlockStore spvBlockStore) throws Exception {
        BlockChain chain = new BlockChain(params, wallet, spvBlockStore);
        return chain;
    }

    @Bean
    public PeerGroup peerGroup(NetworkParameters params,
                               BlockChain blockChain,
                               Wallet wallet) {
        PeerGroup pg = new PeerGroup(params, blockChain);
        pg.addWallet(wallet);
        pg.addPeerDiscovery(new DnsDiscovery(params));
        return pg;
    }
}
