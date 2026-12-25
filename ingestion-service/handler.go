package main

import (
	"encoding/json"
	"io"
	"log/slog"
	"net/http"
)

const maxBodyBytes = 5 << 20 // 5 MiB cap per request

type Server struct {
	enricher  *Enricher
	publisher *FirehosePublisher
}

func NewServer(enricher *Enricher, publisher *FirehosePublisher) *Server {
	return &Server{enricher: enricher, publisher: publisher}
}

func (s *Server) Routes() *http.ServeMux {
	mux := http.NewServeMux()
	mux.HandleFunc("GET /health", func(w http.ResponseWriter, _ *http.Request) {
		w.WriteHeader(http.StatusOK)
	})
	mux.HandleFunc("POST /api/v1/logs/bid-won", s.handle(streamDefault, decode[BidWon]))
	mux.HandleFunc("POST /api/v1/logs/page-view", s.handle(streamDefault, decode[PageView]))
	mux.HandleFunc("POST /api/v1/logs/auction-end", s.handle(streamAuctionEnd, decode[AuctionEnd]))
	return mux
}

// decode unmarshals the request body into a slice of T and returns them as the
// Record interface so the handler can treat every endpoint uniformly.
func decode[T any, PT interface {
	*T
	Record
}](body []byte) ([]Record, error) {
	var items []T
	if err := json.Unmarshal(body, &items); err != nil {
		return nil, err
	}
	records := make([]Record, len(items))
	for i := range items {
		records[i] = PT(&items[i])
	}
	return records, nil
}

func (s *Server) handle(stream string, decodeFn func([]byte) ([]Record, error)) http.HandlerFunc {
	return func(w http.ResponseWriter, r *http.Request) {
		body, err := io.ReadAll(http.MaxBytesReader(w, r.Body, maxBodyBytes))
		if err != nil {
			writeError(w, "Some error occurred")
			return
		}

		records, err := decodeFn(body)
		if err != nil {
			slog.Error("decode payload", "stream", stream, "err", err)
			writeError(w, "Some error occurred")
			return
		}

		enrichment := s.enricher.Enrich(r.Header.Get("X-Forwarded-For"), r.Header.Get("User-Agent"))
		for _, rec := range records {
			rec.base().enrich(enrichment)
			rec.applyDefaults()
		}

		result, err := s.publisher.Publish(r.Context(), stream, records)
		if err != nil {
			slog.Error("publish to firehose", "stream", stream, "err", err)
			writeError(w, "Some error occurred")
			return
		}

		writeJSON(w, http.StatusOK, result)
	}
}

func writeJSON(w http.ResponseWriter, status int, body any) {
	w.Header().Set("Content-Type", "application/json")
	w.WriteHeader(status)
	_ = json.NewEncoder(w).Encode(body)
}

func writeError(w http.ResponseWriter, message string) {
	writeJSON(w, http.StatusInternalServerError, map[string]string{"message": message})
}
