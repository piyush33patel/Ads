# ingestion-service

Go port of the Java `LogIngestionController` pipeline. Accepts batched log
payloads, enriches each record (GeoIP country + User-Agent OS/device/browser),
and ships them to AWS Firehose.

## Endpoints

| Method | Path | Firehose stream |
|--------|------|-----------------|
| POST | `/api/v1/logs/bid-won` | `PUT-S3-ads-analytics` |
| POST | `/api/v1/logs/page-view` | `PUT-S3-ads-analytics` |
| POST | `/api/v1/logs/auction-end` | `PUT-S3-ads-analytics-auction-end` |
| GET | `/health` | — (ECS/ALB health check) |

Each POST body is a JSON **array** of records. Response: `{"fail_count","status","retries"}`.

## Configuration (env vars)

| Var | Default | Notes |
|-----|---------|-------|
| `PORT` | `8080` | HTTP listen port |
| `GEOIP_DB_PATH` | `data/GeoLite2-Country.mmdb` | MaxMind DB path |
| `AWS_REGION` | — | e.g. `us-east-1`; read by the AWS SDK |

AWS credentials come from the standard chain — locally via `AWS_PROFILE` /
env vars, on ECS via the task role.

## Run locally

```bash
cd ingestion-service
go mod tidy                 # first run: resolves deps + writes go.sum
AWS_REGION=us-east-1 AWS_PROFILE=your-profile go run .
```

Smoke test:

```bash
curl -s localhost:8080/api/v1/logs/bid-won \
  -H 'Content-Type: text/plain' \
  -H 'User-Agent: Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X)' \
  -H 'X-Forwarded-For: 8.8.8.8' \
  -d '[{"adId":"61adId_987654321","cpm":123.23,"currency":"USD","adUnitCode":"div-gpt-ad-1234567890-4","bidderCode":"idx","mediaType":"banner","height":250,"width":300,"netRevenue":true,"timeToRespond":123,"refreshCount":2,"domain":"example.com","url":"/","uuid":"abc","wrapId":111}]'
```

## Build & push to ECR

Set your account/region/repo, then:

```bash
export AWS_REGION=us-east-1
export ACCOUNT_ID=123456789012
export REPO=ingestion-service
export ECR=$ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com

# One-time: create the repo
aws ecr create-repository --repository-name $REPO --region $AWS_REGION

# Authenticate Docker to ECR
aws ecr get-login-password --region $AWS_REGION \
  | docker login --username AWS --password-stdin $ECR

# Build (use linux/amd64 for Fargate x86; linux/arm64 for Graviton)
docker build --platform linux/amd64 -t $REPO:latest .

# Tag & push
docker tag $REPO:latest $ECR/$REPO:latest
docker push $ECR/$REPO:latest
```

Point your ECS task definition at `$ECR/$REPO:latest`, expose container port
`8080`, set `AWS_REGION`, grant the task role `firehose:PutRecordBatch` on both
delivery streams, and use `GET /health` as the health check.
