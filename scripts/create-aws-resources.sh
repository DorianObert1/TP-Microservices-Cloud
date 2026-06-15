#!/bin/bash
set -e

ACCOUNT_ID=$(aws sts get-caller-identity --query Account --output text)
REGION="eu-west-3"
TICKETS_BUCKET="utopios-tickets-${ACCOUNT_ID}"
REPORTS_BUCKET="utopios-reports-${ACCOUNT_ID}"

echo "=== Création des ressources AWS ==="
echo "Account: ${ACCOUNT_ID} | Region: ${REGION}"

# S3 Buckets
echo "--- Création des buckets S3 ---"
aws s3api create-bucket \
  --bucket "${TICKETS_BUCKET}" \
  --region "${REGION}" \
  --create-bucket-configuration LocationConstraint="${REGION}"

aws s3api put-bucket-encryption \
  --bucket "${TICKETS_BUCKET}" \
  --server-side-encryption-configuration '{"Rules":[{"ApplyServerSideEncryptionByDefault":{"SSEAlgorithm":"AES256"}}]}'

aws s3api put-public-access-block \
  --bucket "${TICKETS_BUCKET}" \
  --public-access-block-configuration "BlockPublicAcls=true,IgnorePublicAcls=true,BlockPublicPolicy=true,RestrictPublicBuckets=true"

echo "Bucket tickets créé : ${TICKETS_BUCKET}"

aws s3api create-bucket \
  --bucket "${REPORTS_BUCKET}" \
  --region "${REGION}" \
  --create-bucket-configuration LocationConstraint="${REGION}"

aws s3api put-bucket-encryption \
  --bucket "${REPORTS_BUCKET}" \
  --server-side-encryption-configuration '{"Rules":[{"ApplyServerSideEncryptionByDefault":{"SSEAlgorithm":"AES256"}}]}'

aws s3api put-public-access-block \
  --bucket "${REPORTS_BUCKET}" \
  --public-access-block-configuration "BlockPublicAcls=true,IgnorePublicAcls=true,BlockPublicPolicy=true,RestrictPublicBuckets=true"

echo "Bucket reports créé : ${REPORTS_BUCKET}"

# DynamoDB Tables
echo "--- Création des tables DynamoDB ---"
aws dynamodb create-table \
  --table-name utopios-events \
  --attribute-definitions AttributeName=id,AttributeType=S \
  --key-schema AttributeName=id,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST \
  --region "${REGION}"

echo "Table utopios-events créée"

aws dynamodb create-table \
  --table-name utopios-bookings \
  --attribute-definitions \
    AttributeName=id,AttributeType=S \
    AttributeName=customerId,AttributeType=S \
  --key-schema AttributeName=id,KeyType=HASH \
  --global-secondary-indexes '[
    {
      "IndexName": "customer-index",
      "KeySchema": [{"AttributeName":"customerId","KeyType":"HASH"}],
      "Projection": {"ProjectionType":"ALL"}
    }
  ]' \
  --billing-mode PAY_PER_REQUEST \
  --region "${REGION}"

echo "Table utopios-bookings créée"

echo ""
echo "=== Ressources AWS créées avec succès ==="
echo "TICKETS_BUCKET=${TICKETS_BUCKET}"
echo "REPORTS_BUCKET=${REPORTS_BUCKET}"
