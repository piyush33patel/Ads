package main

import (
	"context"
	"errors"
	"log/slog"
	"net/http"
	"os"
	"os/signal"
	"syscall"
	"time"

	"github.com/aws/aws-sdk-go-v2/config"
	"github.com/aws/aws-sdk-go-v2/service/firehose"
)

const (
	streamDefault    = "PUT-S3-ads-analytics"
	streamAuctionEnd = "PUT-S3-ads-analytics-auction-end"
)

func main() {
	if err := run(); err != nil {
		slog.Error("fatal", "err", err)
		os.Exit(1)
	}
}

func run() error {
	port := getenv("PORT", "8080")
	geoDBPath := getenv("GEOIP_DB_PATH", "data/GeoLite2-Country.mmdb")

	enricher, err := NewEnricher(geoDBPath)
	if err != nil {
		return err
	}
	defer enricher.Close()

	awsCfg, err := config.LoadDefaultConfig(context.Background())
	if err != nil {
		return err
	}
	publisher := NewFirehosePublisher(firehose.NewFromConfig(awsCfg))

	server := NewServer(enricher, publisher)
	srv := &http.Server{
		Addr:              ":" + port,
		Handler:           server.Routes(),
		ReadHeaderTimeout: 5 * time.Second,
	}

	go func() {
		slog.Info("ingestion-service listening", "port", port)
		if err := srv.ListenAndServe(); err != nil && !errors.Is(err, http.ErrServerClosed) {
			slog.Error("server stopped", "err", err)
			os.Exit(1)
		}
	}()

	stop := make(chan os.Signal, 1)
	signal.Notify(stop, syscall.SIGINT, syscall.SIGTERM)
	<-stop

	slog.Info("shutting down")
	ctx, cancel := context.WithTimeout(context.Background(), 10*time.Second)
	defer cancel()
	return srv.Shutdown(ctx)
}

func getenv(key, fallback string) string {
	if v := os.Getenv(key); v != "" {
		return v
	}
	return fallback
}
