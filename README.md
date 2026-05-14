# blockchain-service — Membre 2 (Blockchain Dev)

## Rôle dans le projet

Ce service assure **la connexion au réseau Bitcoin TestNet** via la librairie BitcoinJ.
Il est le point d'entrée pour toutes les opérations blockchain :

| Fonctionnalité | Endpoint REST | Topic Kafka émis |
|---|---|---|
| Créer une adresse BTC | `POST /api/blockchain/wallet/create` | `wallet-created` |
| Consulter la balance | `GET /api/blockchain/wallet/balance/{address}` | `balance-checked` |
| Envoyer une transaction | `POST /api/blockchain/transaction/send` | `transaction-initiated` |
| Chiffrer un message | `POST /api/blockchain/message/encrypt` | _(aucun)_ |
| Health check | `GET /api/blockchain/health` | _(aucun)_ |

Chaque opération réussie **publie automatiquement l'événement Kafka correspondant**,
qui sera reçu par le **Membre 3** (TransactionConsumer) puis sauvegardé par le **Membre 4** (MongoDB).

---

## Prérequis

- Java 17+
- Maven 3.8+
- Docker + Docker Compose (pour Kafka — lancé par le Membre 3)

---

## Démarrage

### 1. Lancer Kafka (depuis le dossier du Membre 3)

```bash
cd ../kafka-service
docker-compose up -d
```

### 2. Lancer ce service

```bash
cd blockchain-service
./mvnw spring-boot:run
```

Le service démarre sur le port **8082**.

---

## Exemples d'appels API

### Créer un wallet
```bash
curl -X POST http://localhost:8082/api/blockchain/wallet/create \
  -H "Content-Type: application/json" \
  -d '{"label": "Mon premier wallet"}'
```
**Réponse :**
```json
{
  "address": "tb1qxy2kgdygjrsqtzq2n0yrf249...",
  "label": "Mon premier wallet",
  "network": "TESTNET"
}
```

### Consulter la balance
```bash
curl http://localhost:8082/api/blockchain/wallet/balance/tb1qxy2kgdygjrsqtzq2n0yrf249...
```

### Envoyer une transaction
```bash
curl -X POST http://localhost:8082/api/blockchain/transaction/send \
  -H "Content-Type: application/json" \
  -d '{
    "fromAddress": "tb1qxy2...",
    "toAddress":   "tb1qw508d6qejxtdg4y5r3zarvary0c5xw7kxpjzsx",
    "amount":      0.001
  }'
```

### Chiffrer un message
```bash
curl -X POST http://localhost:8082/api/blockchain/message/encrypt \
  -H "Content-Type: application/json" \
  -d '{"address": "tb1qxy2...", "message": "Hello BTC"}'
```

---

## Intégration avec les autres membres

### → Membre 1 (Backend Architect)
Le Membre 1 peut appeler ce service directement via RestTemplate ou WebClient,
**ou** injecter `BitcoinService` si les deux services sont dans le même projet.

### → Membre 3 (Event Engineer / Kafka)
Les 3 topics Kafka sont émis automatiquement à chaque opération :
- `wallet-created`
- `transaction-initiated`
- `balance-checked`

**Aucune configuration supplémentaire** n'est nécessaire côté Membre 3 —
il écoute déjà ces topics avec `@KafkaListener`.

### → Membre 4 (Data Engineer / MongoDB)
Le Membre 4 complète les `TODO` dans `TransactionConsumer.java` (Membre 3)
pour sauvegarder chaque événement reçu.

### → Membre 6 (Integration Engineer)
Flux complet : Angular → Membre 1 → **Membre 2 (ce service)** → Kafka → MongoDB

---

## Structure du projet

```
blockchain-service/
├── pom.xml
└── src/main/java/com/blockchain/blockchain_service/
    ├── BlockchainServiceApplication.java
    ├── config/
    │   ├── BitcoinJConfig.java        ← Beans : Wallet, PeerGroup, BlockChain
    │   └── GlobalExceptionHandler.java
    ├── controller/
    │   └── BlockchainController.java  ← REST endpoints
    ├── service/
    │   ├── BitcoinService.java        ← Logique BitcoinJ
    │   └── KafkaProducerService.java  ← Publication vers Membre 3
    ├── dto/
    │   ├── WalletResponse.java
    │   ├── BalanceResponse.java
    │   ├── TransactionResponse.java
    │   ├── SendTransactionRequest.java
    │   ├── MessageCryptResponse.java
    │   └── EncryptMessageRequest.java
    └── events/                        ← Copie des classes du Membre 3
        ├── TransactionEvent.java
        ├── WalletCreatedEvent.java
        └── BalanceCheckedEvent.java
```
