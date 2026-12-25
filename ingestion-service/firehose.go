package main

import (
	"context"
	"encoding/json"
	"fmt"

	"github.com/aws/aws-sdk-go-v2/aws"
	"github.com/aws/aws-sdk-go-v2/service/firehose"
	"github.com/aws/aws-sdk-go-v2/service/firehose/types"
)

// PutRecordBatch accepts at most 500 records per call.
const maxBatchSize = 500

type FirehosePublisher struct {
	client *firehose.Client
}

func NewFirehosePublisher(client *firehose.Client) *FirehosePublisher {
	return &FirehosePublisher{client: client}
}

type PublishResult struct {
	FailCount int32 `json:"fail_count"`
	Status    int   `json:"status"`
	Retries   int   `json:"retries"`
}

// Publish serialises each record to JSON and ships it to the delivery stream.
// Batches larger than the Firehose limit are split into chunks of 500.
func (p *FirehosePublisher) Publish(ctx context.Context, stream string, records []Record) (PublishResult, error) {
	built := make([]types.Record, 0, len(records))
	for _, rec := range records {
		data, err := json.Marshal(rec)
		if err != nil {
			return PublishResult{}, fmt.Errorf("serialize record: %w", err)
		}
		built = append(built, types.Record{Data: data})
	}

	var failed int32
	for start := 0; start < len(built); start += maxBatchSize {
		end := start + maxBatchSize
		if end > len(built) {
			end = len(built)
		}
		out, err := p.client.PutRecordBatch(ctx, &firehose.PutRecordBatchInput{
			DeliveryStreamName: aws.String(stream),
			Records:            built[start:end],
		})
		if err != nil {
			return PublishResult{}, fmt.Errorf("put record batch to %s: %w", stream, err)
		}
		if out.FailedPutCount != nil {
			failed += *out.FailedPutCount
		}
	}

	return PublishResult{FailCount: failed, Status: 200, Retries: 0}, nil
}
