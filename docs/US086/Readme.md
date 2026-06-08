# US086 - Pilot Remote Access

## 1. Context
This user story involves developing a remote TCP client for the Pilot role, which interacts with the backoffice server. The client connects using a line-by-line JSON protocol, leveraging the structural foundation established in US78 for the ATCC role.

## 2. Requirements
- Provide a menu to allow the Pilot to execute specific user stories:
  - US080: Create flight plan
  - US081: Create flight plan from file
  - US082: Insert weather data
  - US085: Test/validate flight plan
- No direct database access from the client; all operations go through TCP requests to server-side handlers and existing Java domain Controllers.
- Produce bash scripts to compile and run the application natively on Linux.
- Write Unit Tests ensuring >90% coverage for the new Handlers.

## 3. Analysis and Design
The development approach applies the architectural principles from US78.
- **Client Side**: `exemplo.app.tcp.pilot.console` module reusing `TcpClientConnection` and `TcpClientSession`.
- **Server Side**: Four new handlers added to `eapli.exemplo.tcpserver.handlers`, validating `AlSafeRoles.PILOT`.
- **Controllers**: Handlers forward the JSON payload to their respective EAPLI Use Case Controllers (`ImportFlightPlanController`, etc.) or use stub mechanisms if controllers are not fully implemented.

### Sequence Diagram
![Sequence Diagram](SD_US086.png)

## 4. Implementation
- `PilotApp`: The entry point for the new TCP client.
- `PilotMainMenuUI`: Dispatches the options via `TcpRequest`.
- The following handlers were implemented:
  - `CreateFlightPlanHandler`
  - `CreateFlightPlanFromFileHandler`
  - `InsertWeatherDataHandler`
  - `ValidateFlightPlanHandler`

## 5. Integration/Testing
- We added `run-pilot-client.sh` and `run-pilot-client.bat` for easy deployment.
- JUnit tests developed for all handlers to verify the validation of `token`, `role`, and `payload` boundaries.
- The build successfully passes the Maven coverage thresholds (`mvn clean install`).
