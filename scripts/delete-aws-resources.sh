#!/bin/bash
set -e

ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
REGION="eu-west-3"
TICKETS_BUCKET="utopios-tickets-${ACCOUNT_ID}"
REPORTS_BUCKET="utopios-reports-${ACCOUNT_ID}"

echo "=== Suppression des ressources AWS ==="

echo "--- Vidage et suppression des buckets S3 ---"
aws s3 rm s3://${TICKETS_BUCKET} --recursive 2>/dev/null || true
aws s3api delete-bucket --bucket ${TICKETS_BUCKET} --region ${REGION} 2>/dev/null || true
echo "Bucket ${TICKETS_BUCKET} supprimé"

aws s3 rm s3://${REPORTS_BUCKET} --recursive 2>/dev/null || true
aws s3api delete-bucket --bucket ${REPORTS_BUCKET} --region ${REGION} 2>/dev/null || true
echo "Bucket ${REPORTS_BUCKET} supprimé"

echo "--- Suppression des tables DynamoDB ---"
aws dynamodb delete-table --table-name utopios-events   --region ${REGION} 2>/dev/null || true
aws dynamodb delete-table --table-name utopios-bookings --region ${REGION} 2>/dev/null || true
echo "Tables DynamoDB supprimées"

echo "--- Suppression du cluster Kind ---"
kind delete cluster --name utopios 2>/dev/null || true
echo "Cluster Kind supprimé"

echo ""
echo "=== Nettoyage terminé ==="
