package main

import "time"

const (
	eventPageView   = "page_view"
	eventBidWon     = "bid_won"
	eventAuctionEnd = "auction_end"

	datetimeLayout = "2006-01-02 15:04:05"
)

// Base holds the fields shared by every log record. It is embedded in each
// concrete record type and carries the server-side enriched attributes.
type Base struct {
	UUID            string `json:"uuid,omitempty"`
	SessionUUID     string `json:"sessionUuid,omitempty"`
	Datetime        string `json:"datetime"`
	Country         string `json:"country"`
	CountryRegion   string `json:"countryRegion,omitempty"`
	Domain          string `json:"domain,omitempty"`
	URL             string `json:"url"`
	OperatingSystem string `json:"operatingSystem"`
	DeviceCategory  string `json:"deviceCategory"`
	BrowserCategory string `json:"browserCategory"`
	WrapID          *int   `json:"wrapId,omitempty"`
}

func (b *Base) base() *Base { return b }

// enrich stamps the server-derived fields and the ingest timestamp, mirroring
// the Java IngestionService.enrichData + BaseLogDto.getDatetime behaviour.
func (b *Base) enrich(e Enrichment) {
	b.Country = e.Country
	b.OperatingSystem = e.OperatingSystem
	b.DeviceCategory = e.DeviceCategory
	b.BrowserCategory = e.BrowserCategory
	b.Datetime = time.Now().Format(datetimeLayout)
	if b.URL == "" {
		b.URL = "/"
	}
}

// Record is any log payload that can be enriched and have its defaults applied.
type Record interface {
	base() *Base
	applyDefaults()
}

type BidWon struct {
	Base
	AdID          string   `json:"adId,omitempty"`
	AuctionID     string   `json:"auctionId,omitempty"`
	RequestID     string   `json:"requestId,omitempty"`
	BidderCode    string   `json:"bidderCode,omitempty"`
	AdUnitCode    string   `json:"adUnitCode,omitempty"`
	AdUnit        string   `json:"adUnit,omitempty"`
	MediaType     string   `json:"mediaType,omitempty"`
	CPM           *float64 `json:"cpm,omitempty"`
	Currency      string   `json:"currency,omitempty"`
	NetRevenue    *bool    `json:"netRevenue,omitempty"`
	TimeToRespond *int     `json:"timeToRespond,omitempty"`
	RefreshCount  *int     `json:"refreshCount,omitempty"`
	Height        *int     `json:"height,omitempty"`
	Width         *int     `json:"width,omitempty"`
	Event         string   `json:"event"`
}

func (d *BidWon) applyDefaults() {
	if d.Event == "" {
		d.Event = eventBidWon
	}
}

type PageView struct {
	Base
	Event string `json:"event"`
}

func (d *PageView) applyDefaults() {
	if d.Event == "" {
		d.Event = eventPageView
	}
}

type BidderRequests struct {
	AdUnit string   `json:"adUnit,omitempty"`
	Banner []string `json:"banner,omitempty"`
	Video  []string `json:"video,omitempty"`
}

type BidsReceived struct {
	BidderCode    string   `json:"bidderCode,omitempty"`
	AdUnit        string   `json:"adUnit,omitempty"`
	RequestID     string   `json:"requestId,omitempty"`
	MediaType     string   `json:"mediaType,omitempty"`
	CPM           *float64 `json:"cpm,omitempty"`
	Currency      string   `json:"currency,omitempty"`
	TimeToRespond *int     `json:"timeToRespond,omitempty"`
	Size          string   `json:"size,omitempty"`
}

type AuctionEnd struct {
	Base
	AuctionID      string           `json:"auctionId,omitempty"`
	AuctionStart   *int64           `json:"auctionStart,omitempty"`
	AuctionEnd     *int64           `json:"auctionEnd,omitempty"`
	AdUnits        []string         `json:"adUnits,omitempty"`
	RefreshCounts  []int            `json:"refreshCounts,omitempty"`
	BidderRequests []BidderRequests `json:"bidderRequests,omitempty"`
	BidsReceived   []BidsReceived   `json:"bidsReceived,omitempty"`
	Eids           []string         `json:"eids,omitempty"`
	Sample         *int64           `json:"sample,omitempty"`
	Event          string           `json:"event"`
}

func (d *AuctionEnd) applyDefaults() {
	if d.Event == "" {
		d.Event = eventAuctionEnd
	}
}
