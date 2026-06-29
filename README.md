# Projet Spring Boot - Wallet et Payment Service

Ce workspace contient deux applications Spring Boot independantes, sans interface graphique.

## Applications

- `badwallet-api` : API wallet sur le port `8080`
- `payment-service` : API factures/paiements sur le port `8081`

## Demarrage

Lancer d'abord `payment-service`, puis `badwallet-api`.

```bash
cd payment-service
mvn spring-boot:run
```

```bash
cd badwallet-api
mvn spring-boot:run
```

Le fichier `test.http` contient les requetes REST principales.

## Design patterns

- Strategy Pattern : `DepositStrategy`, `CreditCardDepositStrategy`, `WalletDepositStrategy`, `DepositStrategyFactory`
- Factory Pattern : `TransactionFactory`
- Proxy Pattern : `PaymentProxy` avec Spring OpenFeign

## Strategie Feature Branch

Branches prevues :

- `main`
- `develop`
- `feature/create-wallet`
- `feature/list-wallet`
- `feature/get-wallet`
- `feature/get-balance`
- `feature/deposit`
- `feature/withdraw`
- `feature/transfer`
- `feature/pay`
- `feature/pay-factures`
- `feature/history`
- `feature/factures`
- `feature/seed`
