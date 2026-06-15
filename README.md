# TP Microservices Cloud - UtopiosTickets

Plateforme de billetterie événementielle en microservices déployée sur Kubernetes (Kind) avec AWS.

## Architecture

3 microservices Spring Boot + 1 job batch :

- **event-service** (port 8081) : gestion des événements, décrémentation des places
- **ticket-service** (port 8082) : génération des billets et dépôt sur S3
- **booking-service** (port 8083) : orchestration du flux de réservation
- **report-job** : export quotidien des réservations vers S3 (CronJob K8s)

Les services communiquent entre eux via le DNS Kubernetes (pas d'IP en dur).

AWS :
- DynamoDB : `utopios-events`, `utopios-bookings`
- S3 : `utopios-tickets-<ACCOUNT_ID>`, `utopios-reports-<ACCOUNT_ID>`

## Prérequis

- Java 21+, Maven, Docker
- kubectl, kind
- AWS CLI configuré (`aws configure`)

## Démarrage

### 1. Créer les ressources AWS

```bash
bash scripts/create-aws-resources.sh
```

### 2. Créer le cluster Kind

```bash
kind create cluster --name utopios --config k8s/kind-config.yaml
```

### 3. Builder les images Docker

```bash
cd event-service   && docker build -t event-service:latest   . && cd ..
cd ticket-service  && docker build -t ticket-service:latest  . && cd ..
cd booking-service && docker build -t booking-service:latest . && cd ..
cd report-job      && docker build -t report-job:latest      . && cd ..
```

### 4. Déployer sur Kubernetes

```bash
bash scripts/deploy.sh
```

Le script charge les images dans Kind, crée le namespace, le ConfigMap, le Secret AWS et déploie tout.

## Tester

Créer un événement :
```bash
curl -X POST http://localhost:8081/events \
  -H "Content-Type: application/json" \
  -d '{"name":"Concert","location":"Paris","date":"2026-09-15","capacity":100,"availableSeats":100,"price":49.99}'
```

Faire une réservation :
```bash
curl -X POST http://localhost:8083/bookings \
  -H "Content-Type: application/json" \
  -d '{"customerId":"c1","customerName":"Dorian","eventId":"<ID>","quantity":2}'
```

Déclencher le rapport manuellement :
```bash
kubectl create job --from=cronjob/report-job report-test -n utopios
kubectl logs -n utopios -l job-name=report-test
```

## Nettoyage

```bash
bash scripts/delete-aws-resources.sh
```

Supprime les buckets S3, les tables DynamoDB et le cluster Kind.
