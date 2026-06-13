# AlSafe Web UI

React frontend for the AlSafe air traffic control system.

## Prerequisites

- Node.js 18+
- Running AlSafe Web API (`../eapli.base/run-web.sh`)

## Development

```bash
npm install
npm run dev
```

Open http://localhost:5173

## Demo credentials

| User | Password | Role |
|------|----------|------|
| `atc1` | `Password1` | Air Transport Collaborator |
| `pilot1` | `Password1` | Pilot |
| `weather1` | `Password1` | Weather Person |
| `operator1` | `Password1` | Backoffice Operator |

## Build

```bash
npm run build
```

Output is written to `dist/`.
