# AlSafe Web API

Spring Boot REST API that exposes existing EAPLI controllers to the React frontend.

## Run

From `eapli.base/`:

```bash
./build-all.sh package
chmod +x run-web.sh
./run-web.sh
```

API listens on **http://localhost:8081**

## Endpoints

| Method | Path | Role | Description |
|--------|------|------|-------------|
| GET | `/api/health` | public | Health check |
| POST | `/api/auth/login` | public | Login, returns JWT |
| GET | `/api/auth/me` | authenticated | Current user profile |
| GET | `/api/pilots/roster` | ATCC | List company pilots |
| GET | `/api/fleet?iataCode=LH` | ATCC | List company fleet |
| GET | `/api/weather/areas` | Pilot/Weather/FCO | List air control areas |
| GET | `/api/weather?areaCode=EUR01&date=2025-01-15` | Pilot/Weather/FCO | Consult weather |

## Architecture notes

- Reuses existing controllers from `exemplo.core` — no business logic duplication.
- JWT for stateless HTTP auth; EAPLI session is established per request via `SessionBridge`.
- EAPLI's `AuthorizationService` is singleton and not thread-safe — requests are synchronized.
