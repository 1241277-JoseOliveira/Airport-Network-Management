# US11 — Aggregate Justification: Flight Management Context

> **US11:** *"As Project Manager, I want the team to illustrate one representative scenario per aggregate
> with a sequence diagram and a short explanation, so that the aggregate's responsibility is demonstrated
> through an invariant it enforces."*

---

## Overview

This document covers the three aggregates belonging to the **Flight Management** bounded context:
`Flight`, `FlightPlan`, and `Simulation`. For each aggregate, a representative scenario is presented
via a UML sequence diagram, followed by a short explanation of the invariant being enforced and why
the aggregate is the correct transactional boundary for that rule.

---

## Aggregate 1: Flight

### Invariant Demonstrated

> *A Flight is an instantiation of a FlightRoute. It may have multiple FlightPlans associated, but only
> one can be in VALIDATED or SUBMITTED status at any given time.*

### Scenario

A **Pilot** attempts to submit a second flight plan for a flight that already has one in VALIDATED
status. The `Flight` aggregate detects the conflict and rejects the operation.

![Flight Sequence](../flight_management_context/sequence_diagrams/US11_Flight.svg)

### Explanation

`Flight` is the aggregate that represents a concrete instantiation of a `FlightRoute`, holding
references to the aircraft, pilot, and schedule. Per client clarification, the relationship is
`Route → 1:N → Flight → 1:N → FlightPlan`. The `Flight` aggregate enforces the invariant that,
while a flight may accumulate multiple flight plans over time (e.g. after a rejected DSL import, the
pilot submits a corrected one), only one plan may be active (VALIDATED or SUBMITTED) at any moment.
This rule cannot be enforced by `FlightPlan` alone, as it has no visibility over its siblings —
making `Flight` the correct and necessary transactional boundary.

---

## Aggregate 2: FlightPlan

### Invariant Demonstrated

> *In a multi-leg flight plan, the arrival airport of leg N must match the departure airport of leg N+1,
> and the arrival time of leg N must precede the departure time of leg N+1.*

### Scenario

A **Pilot** imports a flight plan via DSL where two consecutive legs have a mismatched connecting
airport. The `FlightPlan` aggregate rejects the plan during validation.

![FlightPlan Sequence](../flight_management_context/sequence_diagrams/US11_FlightPlan.svg)

### Explanation

`FlightPlan` is the aggregate root responsible for the structural and temporal coherence of a
multi-leg flight. It owns a collection of `FlightLeg` entities — which are local entities valid only
within the `FlightPlan` aggregate boundary — and enforces that the sequence of legs forms a
continuous, chronologically valid journey. This invariant cannot be enforced at the `FlightLeg`
level, as a single leg has no awareness of its neighbours. Only the `FlightPlan` root, which holds
the full ordered list of legs, can guarantee this cross-leg consistency. Per client clarification,
segments and nodes are not persisted as standalone entities — they live exclusively inside the
`FlightPlan` as part of the DSL specification.

---

## Aggregate 3: Simulation

### Invariant Demonstrated

> *A Simulation must always reference at least one FlightPlan. The time range must be valid (start
> strictly before end). When the safety violation threshold is exceeded, the simulation transitions
> to FAILED and no further violations are recorded.*

### Scenario

A **Flight Control Operator** triggers a simulation. During execution, the number of detected safety
violations exceeds the predefined threshold, causing the simulation to terminate early.

![Simulation Sequence](../flight_management_context/sequence_diagrams/US11_Simulation.svg)

### Explanation

`Simulation` is the aggregate root that coordinates the execution lifecycle of an air control
simulation. It enforces three invariants simultaneously: the `flightPlanIds` list must be non-empty
(a simulation with no flights is meaningless), the `TimeRange` value object guarantees that start is
strictly before end, and the safety threshold acts as a circuit breaker — once exceeded, the
aggregate transitions to FAILED and seals the report. The `SimulationReport` value object is
immutable once the simulation completes and captures the full audit trail required by US109 and
US111, including per-violation timestamps, positions (`Coordinates`), velocity vectors, and the
final pass/fail result. Per client clarification Q3, the simulation physics are handled by the C
module — the Java aggregate receives results and enforces the business rules around them.

---

