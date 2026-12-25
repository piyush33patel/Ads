package main

import (
	"net"
	"strings"

	"github.com/oschwald/geoip2-golang"
	"github.com/ua-parser/uap-go/uaparser"
)

const (
	defaultCountry = "Others"

	deviceDesktop     = "Desktop"
	deviceSmartphone  = "Smartphone"
	deviceTablet      = "Tablet"
	deviceConnectedTV = "Connected TV"
	deviceOthers      = "Others"
)

var (
	tabletKeywords     = []string{"ipad", "tablet", "kindle fire", "nexus 7", "nexus 9", "nexus 10", "galaxy tab"}
	smartphoneKeywords = []string{"iphone", "ipod", "mobile", "phone", "android", "blackberry", "nokia", "pixel", "galaxy", "huawei", "xiaomi", "oppo", "vivo", "oneplus"}
	connectedTVKeywords = []string{"tv", "playstation", "xbox", "nintendo", "chromecast", "fire tv", "apple tv", "roku", "shield", "tivo", "webos"}
	mobileOSKeywords   = []string{"android", "ios", "windows phone", "blackberry"}
	desktopOSKeywords  = []string{"windows", "mac os", "linux", "chrome os", "ubuntu", "debian", "fedora"}
)

// Enrichment is the set of server-derived attributes added to every record.
type Enrichment struct {
	Country         string
	OperatingSystem string
	DeviceCategory  string
	BrowserCategory string
}

// Enricher resolves country from IP (MaxMind) and device/OS/browser from the
// User-Agent (uap-go), mirroring GeoIpLookupService + UserAgentUtil in Java.
type Enricher struct {
	geo    *geoip2.Reader
	uaPool chan *uaparser.Parser
}

func NewEnricher(geoDBPath string) (*Enricher, error) {
	reader, err := geoip2.Open(geoDBPath)
	if err != nil {
		return nil, err
	}
	// uap-go parsers are not safe for concurrent reuse of the regex caches, so
	// keep a small pool sized to typical ECS vCPU counts.
	const pool = 8
	parsers := make(chan *uaparser.Parser, pool)
	for i := 0; i < pool; i++ {
		parsers <- uaparser.NewFromSaved()
	}
	return &Enricher{geo: reader, uaPool: parsers}, nil
}

func (e *Enricher) Close() error { return e.geo.Close() }

// Enrich derives country, OS, device and browser for a single request. The
// User-Agent is parsed once and reused across all three attributes.
func (e *Enricher) Enrich(xForwardedFor, userAgent string) Enrichment {
	p := <-e.uaPool
	client := p.Parse(userAgent)
	e.uaPool <- p

	return Enrichment{
		Country:         e.country(firstValidIP(xForwardedFor)),
		OperatingSystem: client.Os.Family,
		BrowserCategory: client.UserAgent.Family,
		DeviceCategory:  deviceCategory(client),
	}
}

func (e *Enricher) country(ip string) string {
	if ip == "" {
		return defaultCountry
	}
	parsed := net.ParseIP(ip)
	if parsed == nil {
		return defaultCountry
	}
	rec, err := e.geo.Country(parsed)
	if err != nil || rec == nil {
		return defaultCountry
	}
	if iso := rec.Country.IsoCode; iso != "" {
		return iso
	}
	return defaultCountry
}

func firstValidIP(xForwardedFor string) string {
	if xForwardedFor == "" {
		return ""
	}
	for _, part := range strings.Split(xForwardedFor, ",") {
		ip := strings.TrimSpace(part)
		if ip != "" && net.ParseIP(ip) != nil {
			return ip
		}
	}
	return ""
}

func deviceCategory(client *uaparser.Client) string {
	device := client.Device.Family
	if device == "" {
		device = "Other"
	}
	deviceLower := strings.ToLower(device)

	if anyContains(deviceLower, tabletKeywords) {
		return deviceTablet
	}
	if anyContains(deviceLower, smartphoneKeywords) {
		return deviceSmartphone
	}
	if anyContains(deviceLower, connectedTVKeywords) {
		return deviceConnectedTV
	}

	osLower := strings.ToLower(client.Os.Family)
	if osLower != "" {
		if anyContains(osLower, mobileOSKeywords) {
			return deviceSmartphone
		}
		if anyContains(osLower, desktopOSKeywords) {
			return deviceDesktop
		}
	}
	return deviceOthers
}

func anyContains(s string, keywords []string) bool {
	for _, k := range keywords {
		if strings.Contains(s, k) {
			return true
		}
	}
	return false
}
