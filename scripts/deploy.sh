#!/bin/bash
set -e

AWS_ACCESS_KEY_ID="${AWS_ACCESS_KEY_ID:-$(aws configure get aws_access_key_id)}"
AWS_SECRET_ACCESS_KEY="${AWS_SECRET_ACCESS_KEY:-$(aws configure get aws_secret_access_key)}"

echo "=== Chargement des images dans Kind ==="
kind load docker-image event-service:latest  --name utopios
kind load docker-image ticket-service:latest --name utopios
kind load docker-image booking-service:latest --name utopios
kind load docker-image report-job:latest --name utopios

echo "=== Application des manifestes ==="
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/configmap.yaml

echo "=== Création du Secret AWS ==="
kubectl create secret generic utopios-aws-secret \
  --namespace utopios \
  --from-literal=AWS_ACCESS_KEY_ID="${AWS_ACCESS_KEY_ID}" \
  --from-literal=AWS_SECRET_ACCESS_KEY="${AWS_SECRET_ACCESS_KEY}" \
  --dry-run=client -o yaml | kubectl apply -f -

kubectl apply -f k8s/event-service.yaml
kubectl apply -f k8s/ticket-service.yaml
kubectl apply -f k8s/booking-service.yaml
kubectl apply -f k8s/report-cronjob.yaml

echo "=== Attente du démarrage des pods ==="
kubectl rollout status deployment/event-service  -n utopios --timeout=120s
kubectl rollout status deployment/ticket-service -n utopios --timeout=120s
kubectl rollout status deployment/booking-service -n utopios --timeout=120s

echo ""
echo "=== Déploiement terminé ==="
kubectl get pods -n utopios
echo ""
echo "Endpoints disponibles :"
echo "  event-service  : http://localhost:8081"
echo "  ticket-service : http://localhost:8082"
echo "  booking-service: http://localhost:8083"
