# Stock Filtering Service

A Spring Boot 4 application for filtering Vietnamese stocks based on technical analysis strategies.

## Features

- **Two Trading Strategies:**
  - Bottom Reversal (V-Shape): Detects potential trend reversals in downtrends
  - 52-Week High Breakout: Identifies momentum stocks breaking to new highs

- **Automated Daily Scans:** Runs at 4:00 PM on weekdays (Monday-Friday)
- **Email Alerts:** Sends HTML emails with results via Brevo
- **Web Dashboard:** Manual filtering with TradingView charts

## Prerequisites

- Java 25 or later
- Maven 3.9+
- Brevo account with SMTP credentials

## Quick Start

1. Clone the repository
2. Copy `.env.sample` to `.env` and fill in your credentials:
   ```bash
   cp .env.sample .env
   ```
3. Build the application:
   ```bash
   ./mvnw clean install
   ```
4. Run the application:
   ```bash
   source .env && ./mvnw spring-boot:run
   ```

## Configuration

Edit `src/main/resources/application.properties`:

```properties
# Brevo SMTP
spring.mail.username=${BREVO_USERNAME}
spring.mail.password=${BREVO_SMTP_KEY}

# Email recipients
stock.filter.email-recipient=${EMAIL_RECIPIENT}
stock.filter.email-from=${EMAIL_FROM}

# Batch size (default: 100)
stock.filter.batch-size=100
```

## API Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/filter/all` | POST | Filter all symbols |
| `/api/filter/symbols` | POST | Filter specific symbols (body: `["VNM", "FPT"]`) |
| `/api/filter/exchange/{exchange}` | POST | Filter by exchange (HOSE, HNX) |
| `/api/filter/group/{group}` | POST | Filter by group (VN30, HNX, UPCOM) |
| `/api/filter/run-and-email` | POST | Run filter and send email |

## Web Interface

- **Dashboard:** http://localhost:8080/
- **Charts:** http://localhost:8080/charts/{symbol}?timeframe=daily|weekly

## Strategies

### Strategy 1: Bottom Reversal (V-Shape)

**Setup (Yesterday):**
- Close below all MAs (10, 20, 50, 200)
- MAs stacked downward

**Confirmation (Today):**
- Bullish green candle
- Close in top 10% of daily range
- Above MA10 and MA20
- Higher volume than last 2 days

### Strategy 2: 52-Week High Breakout

**Setup (Yesterday):**
- Bearish day (pullback)

**Confirmation (Today):**
- New 52-week high
- Close in top 10% of daily range
- Above MA10 and MA20
- Higher volume than last 2 days
- MAs stacked upward

## Architecture

```
+----------------------------------+
|        Scheduled Job             |
|        (4PM Daily)               |
+-------------+--------------------+
              |
              v
+-------------+--------------------+
|   StockFilteringService          |
|   (Batch Processing: 100)        |
+-------------+--------------------+
              |
      +-------+-------+
      |               |
      v               v
+-----+-----+   +-----+-----+
| Bottom    |   | High      |
| Reversal  |   | Breakout  |
| Strategy  |   | Strategy  |
+-----+-----+   +-----+-----+
      |               |
      v               v
+-------------+-------------+
|      VNStock KBS Library   |
+----------------------------+
```

## Tech Stack

- Java 25
- Spring Boot 4.0.3
- vnstock-java-kbs 1.0.0
- Thymeleaf
- TradingView lightweight-charts
- Brevo SMTP

## License

MIT License
