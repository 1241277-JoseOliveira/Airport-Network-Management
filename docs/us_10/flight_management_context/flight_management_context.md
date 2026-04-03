# Domain Model Artifacts: Flight Management Context

This document describes the domain artifacts belonging to the **Flight Management Context**. This context is responsible for managing flight simulations, flight plans and info on said flights.

The modeling follows **Domain-Driven Design (DDD)** principles, dividing the context into two main Aggregates to ensure transactional consistency, optimal database performance, and strict protection of business rules.

---

## 1. Aggregate: Simulation

This aggregate represents the simulation of one or multiple flights.

### **Aggregate Root**
* **`Simulation`**: The root of the aggregate. It's used to manage each simulation and its info, such as area, time range, status or report,

### **Value Objects (VOs)**
* **`SimulationReport`**: Represents the report of the simulation with safety violations and total flights made by the simulation.
* **`SafetyViolation`**: Represents a safety violation in a flight, with the time that the violation happened.
* **`TimeRange`**: Represents the time in which the simulation takes place, with a start and end date and time.
* **`SimulationStatus`**: Represents the status of the simulation (Pending, Running, Completing, Failed)

![Simulation Aggregate](simulation_aggregate.svg)

---

## 2. Aggregate: Flight Plan

This aggregate represents a flight plan, which contains all the info for a flight that is used in a simulation.

### **Aggregate Root**
* **`FlightPlan`**: The root of the aggregate. It manages the designator, type, route, pilot and legs of a flight.

### **Value Objects (VOs)**
* **`FlightLeg`**: Represents one of the legs of a flight plan, it stores the departure and the arrival of the leg.
* **`FlightDesignator`**: Represents the designator of a flight plan, it stores the airline code, flight number and operational suffix.
* **`FlightPlanStatus`**: Represents the status of a flight plan (DRAFT, VALIDATED, SUBMITTED, CANCELED).
* **`FlightType`**: Represents the type of flight plan (REGULAR, CHARTER).
* **`FlightSegment`**: Represents a segment of a flight leg, it stores coordinates of the start and the end of the segment, wind condition and allowed altitude slots.
* **`TravelInfo`**: Represents info of a departure or an arrival, it stores the airport and the scheduled time.
* **`AltitudeSlot`**: Represents the altitude slot of a flight segment, it stores the altitude and the width.
* **`WindCondition`**: Represents the condition of the wind, it stores its direction and degrees.
* **`Coordinates`**: Represents the latitude and longitude.

![Flight Plan Aggregate](flight_plan_aggregate.svg)