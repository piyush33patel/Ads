# ---- build stage ----
FROM golang:1.23-alpine AS build

WORKDIR /src

# Resolve dependencies (also generates go.sum on first build).
COPY go.mod ./
RUN go mod download || true

COPY *.go ./
RUN go mod tidy

# Static binary so it runs on a scratch/distroless base.
RUN CGO_ENABLED=0 GOOS=linux go build -ldflags="-s -w" -o /ingestion-service .

# ---- runtime stage ----
FROM gcr.io/distroless/static-debian12:nonroot

WORKDIR /app
COPY --from=build /ingestion-service /app/ingestion-service
COPY data/GeoLite2-Country.mmdb /app/data/GeoLite2-Country.mmdb

ENV PORT=8080
ENV GEOIP_DB_PATH=/app/data/GeoLite2-Country.mmdb
EXPOSE 8080

ENTRYPOINT ["/app/ingestion-service"]
