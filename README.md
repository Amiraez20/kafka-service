# 🏦 Blockchain Wallet Backend — Membre 1 (Backend Architect)

## 📋 Ta tâche dans le projet

Tu es **Membre 1 — Backend Architect (Spring Boot)**.
Tu crées la structure principale + l'API REST que tous les autres membres utilisent.

---

## 🗂️ Structure complète du projet

```
blockchain-wallet-backend/
├── pom.xml                          ← Dépendances Maven
├── docker-compose.yml               ← MongoDB + Kafka en 1 commande
├── README.md
└── src/
    ├── main/
    │   ├── java/com/blockchain/wallet/
    │   │   ├── WalletBackendApplication.java     ← Point d'entrée Spring Boot
    │   │   ├── controller/
    │   │   │   └── WalletController.java         ← 8 endpoints REST
    │   │   ├── service/
    │   │   │   ├── WalletService.java            ← Logique métier
    │   │   │   └── BitcoinService.java           ← BitcoinJ (adresses, signature, tx)
    │   │   ├── kafka/
    │   │   │   ├── KafkaProducerService.java     ← Publie événements → autres membres
    │   │   │   └── KafkaConsumerService.java     ← Reçoit confirmations de Membre 2
    │   │   ├── model/
    │   │   │   ├── Wallet.java                   ← Entité MongoDB Wallet
    │   │   │   └── Transaction.java              ← Entité MongoDB Transaction
    │   │   ├── dto/
    │   │   │   └── WalletDTO.java                ← Requêtes & Réponses API
    │   │   ├── repository/
    │   │   │   ├── WalletRepository.java         ← Accès MongoDB Wallets
    │   │   │   └── TransactionRepository.java    ← Accès MongoDB Transactions
    │   │   ├── config/
    │   │   │   ├── SecurityConfig.java           ← CORS + Spring Security
    │   │   │   └── MongoConfig.java              ← Configuration MongoDB
    │   │   └── exception/
    │   │       └── GlobalExceptionHandler.java   ← Gestion erreurs API
    │   └── resources/
    │       └── application.properties            ← Configuration
    └── test/
        └── java/com/blockchain/wallet/
            └── WalletBackendApplicationTests.java ← 7 tests unitaires
```

---

## 🚀 Lancer le projet (étapes)

### Étape 1 — Démarrer MongoDB + Kafka via Docker
```bash
docker-compose up -d
```
Attend ~10 secondes que tout démarre.

### Étape 2 — Lancer Spring Boot
```bash
mvn spring-boot:run
```

### Étape 3 — Vérifier
Ouvre dans ton navigateur :
```
http://localhost:8080/api/v1/health
```
Tu dois voir : `"UP - BTC TestNet - Membre 1"`

---

## 📡 Tous les Endpoints REST

| Méthode | URL | Description |
|---------|-----|-------------|
| `GET`   | `/api/v1/health` | Santé de l'API |
| `POST`  | `/api/v1/wallets` | Créer une adresse BTC TestNet |
| `GET`   | `/api/v1/wallets/{address}` | Obtenir un wallet |
| `GET`   | `/api/v1/wallets/user/{userId}` | Wallets d'un utilisateur |
| `GET`   | `/api/v1/balance/{address}` | Balance d'une adresse |
| `POST`  | `/api/v1/transactions/send` | Initier une transaction |
| `GET`   | `/api/v1/transactions/{address}` | Historique transactions |
| `POST`  | `/api/v1/crypto/sign` | Signer un message (ECDSA) |

---

## 📝 Exemples JSON

### Créer un wallet
```json
POST /api/v1/wallets
{
  "label": "Mon Wallet TestNet",
  "userId": "user123"
}
```

### Voir la balance
```
GET /api/v1/balance/mxAbcd1234...
```

### Initier une transaction
```json
POST /api/v1/transactions/send
{
  "fromAddress": "mxAbcd...",
  "toAddress":   "mxEfgh...",
  "amountSatoshis": 100000,
  "privateKeyWIF": "cNxyz...",
  "memo": "Paiement test"
}
```

### Signer un message
```json
POST /api/v1/crypto/sign
{
  "address": "mxAbcd...",
  "message": "Je suis le propriétaire de ce wallet",
  "privateKeyWIF": "cNxyz..."
}
```

---

## 🧪 Lancer les tests

```bash
mvn test
```

7 tests unitaires couvrent :
- Création d'adresse TestNet
- Unicité des adresses
- Validation d'adresse
- Signature ECDSA d'un message
- Vérification de signature
- Préparation de transaction
- Rejet d'une mauvaise clé privée

---

## 🔗 Interactions avec les autres membres

| Membre | Rôle | Interaction |
|--------|------|-------------|
| **M2** Blockchain Dev | BitcoinJ + TestNet | Consomme `transaction-events` Kafka pour broadcaster sur BTC |
| **M3** Kafka Engineer | Setup Kafka | Configure les topics que tu utilises |
| **M4** Data Engineer | MongoDB | Modélise et optimise les collections `wallets` / `transactions` |
| **M5** Frontend Dev | Angular (port 4200) | Consomme ton API REST |
| **M6** Integration | JWT + Auth | Ajoute la sécurité JWT sur tes endpoints |

---

## ⚠️ Notes importantes

- **Réseau TestNet** : les adresses commencent par `m` ou `n` (pas `1` du MainNet)
- **Bitcoin de test** : obtenir des BTC TestNet gratuits sur https://testnet-faucet.com
- **Clé privée** : jamais exposée dans les logs. En production → chiffrer avec AES
- **Balance** : récupérée via l'API publique BlockCypher, pas de nœud BTC requis
