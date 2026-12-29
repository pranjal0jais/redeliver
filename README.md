# Redeliver

A self-hosted webhook relay. Redeliver accepts incoming webhooks, stores them in MySQL and delivers them to your service. If your service is down, it tries again later.

## Features

- Stores each webhook in the database for delivery
- Retries deliveries when the receiver is unavailable
- Forwards the original headers and adds `X-Delivery-Id`
- Marks deliveries that can't be completed as `DEAD`
- Replays `DEAD` deliveries through the API

## How it works

```
Sender ──► Redeliver (ingest) ──► MySQL ──► Delivery worker ──► Your service
                                    ▲              │
                                    └─ retry/DEAD ─┘
```

1. Create an endpoint that points to your service.
2. Send webhooks to Redeliver instead of calling your service directly.
3. Redeliver saves each request, then delivers it.
4. Failed deliveries are retried. Those that end up `DEAD` can be replayed.

## Tech stack

- Java and Spring Boot
- MySQL

## Getting started

### Prerequisites

- JDK 17 or later
- MySQL 8

### 1. Create the database

```sql
CREATE DATABASE redeliver;
```

Redeliver does not use a migration tool.

### 2. Configure

In `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/redeliver
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
redeliver.max-retries=${MAX_RETRIES:6}
redeliver.max-size=${MAX_BYTES:1048576}
```

### 3. Run

```bash
./mvnw spring-boot:run
```

## REST API

| Method | Path | Purpose |
|---|---|---|
| POST | `/in/{endpointId}` | Receive a webhook |
| POST | `/api/endpoints` | Create an endpoint |
| GET | `/api/endpoints` | List active endpoints |
| GET | `/api/endpoints/{endpointId}` | Get an endpoint |
| DELETE | `/api/endpoints/{endpointId}` | Deactivate an endpoint |
| GET | `/api/deliveries` | List DEAD deliveries |
| PATCH | `/api/deliveries/replay/{deliveryId}` | Replay a DEAD delivery |
| GET | `/api/deliveries/stats` | Delivery statistics |


## Receiver notes

Use `X-Delivery-Id` to ignore repeats. A delivery may be sent more than once, for example if Redeliver stops after your service responds but before the result is saved.

## Test results

Local tests with 1000 webhooks and a 60-second receiver outage:

| Scenario | Accepted | Delivered | Lost | Duplicates | Recovery |
|---|---|---|---|---|---|
| Receiver outage | 1000/1000 in 7.2 s | 1000 | 0 | 0 | 72 s |
| Receiver outage and Redeliver restart | 1000/1000 in 6.8 s | 1000 | 0 | 0 | 160 s |