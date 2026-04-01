# Queue Management System

Production-grade full-stack Queue Management System for Indian public service workflows (RTO, hospitals, banks, SDM offices).

This repository contains two applications:
- `Queue-Management-System/` -> Spring Boot backend
- `qms-ui/` -> React (Vite) frontend

## Tech Stack

### Backend
- Java 21
- Spring Boot 3
- PostgreSQL
- Redis
- Kafka
- SockJS + STOMP WebSockets
- Flyway

### Frontend
- React + Vite
- Tailwind CSS
- Zustand
- Axios
- SockJS + STOMP client

## Repository Layout

- `Queue-Management-System/` backend API, queue engine, auth, admin, notifications
- `qms-ui/` frontend user/admin applications

## Core Features

### User features
- OTP login via mobile number
- Browse centers and services
- Remote token booking
- Live token status and queue progress
- Near-turn notifications

### Admin features
- Queue monitoring and controls (call next, pause, resume, complete)
- Service center management
- Service management

### Super Admin features
- Create centers
- Create services
- Assign admins to centers

## Authentication

OTP-based authentication for all roles:
- `POST /api/v1/auth/send-otp`
- `POST /api/v1/auth/verify-otp`

Role access is derived from backend user records and JWT claims (`USER`, `ADMIN`, `SUPER_ADMIN`).

## Quick Start (Docker)

From repository root:

```bash
cd Queue-Management-System
docker compose up --build
```

Services started:
- Backend API: `http://localhost:8080`
- PostgreSQL: `localhost:5432`
- Redis: `localhost:6379`
- Kafka: `localhost:9092`
- ZooKeeper: `localhost:2181`

Then run frontend in a separate terminal:

```bash
cd qms-ui
npm install
npm run dev
```

Frontend URL:
- `http://localhost:5173`

## Local Development (without Docker for backend)

### Backend

```bash
cd Queue-Management-System
./mvnw clean package
./mvnw spring-boot:run
```

Required environment variables (defaults are configured in `application.yaml`):
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `REDIS_HOST`
- `REDIS_PORT`
- `KAFKA_BOOTSTRAP_SERVERS`
- `JWT_SECRET`
- `JWT_ACCESS_MINUTES`

### Frontend

Create `qms-ui/.env`:

```bash
VITE_API_BASE_URL=http://localhost:8080
```

Run:

```bash
cd qms-ui
npm install
npm run dev
```

## API Areas

- Auth: `/api/v1/auth/*`
- Catalog: `/api/v1/catalog/*`
- Queue: `/api/v1/queue/*`
- Admin: `/api/v1/admin/*`

## WebSocket

- Endpoint: `/ws`
- Queue updates topic: `/topic/queue/{centerId}`
- User near-turn topic: `/user/queue/turn-near`

## Build Commands

### Backend

```bash
cd Queue-Management-System
./mvnw -DskipTests compile
./mvnw test
```

### Frontend

```bash
cd qms-ui
npm run build
```


## Notes

- Queue ordering is managed in Redis (ZSET), not in PostgreSQL.
- Events are published to Kafka topic `qms.queue.events`.
- Schema migrations are managed with Flyway.
