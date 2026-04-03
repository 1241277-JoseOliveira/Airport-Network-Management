# US11 — Aggregate Justification: Backoffice Configuration Context

> **US11:** *"As Project Manager, I want the team to illustrate one representative scenario per aggregate with a sequence diagram and a short explanation, so that the aggregate's responsibility is demonstrated through an invariant it enforces."*

---

## Overview

This document covers the four aggregates belonging to the **Backoffice Configuration** bounded context: `AirControlArea`, `Airport`, `EngineModel`, and `AircraftModel`. For each aggregate, a representative scenario is presented via a UML sequence diagram, followed by a short explanation of the invariant being enforced and why the aggregate is the correct transactional boundary for that rule.

---

## Aggregate 1: AirControlArea

### Invariant Demonstrated

> *The geographic boundary of an air control area must be a valid, non-overlapping rectangle (4 vertices forming a closed polygon). Two areas cannot have overlapping boundaries.*

### Scenario

A **Backoffice Operator** attempts to register a new air control area with a boundary that overlaps an existing one. The aggregate rejects it.

![AirControlArea Sequence](../backoffice_confirguration_context/sequence_diagrams/US11_AirControlArea_BoundaryOverlap.svg)

### Explanation

`AirControlArea` is the natural guardian of geographic consistency. Its `GeographicBoundary` value object enforces that the boundary is a closed rectangle (client clarification), and the aggregate creation is only allowed when no existing area overlaps the proposed boundary. Without this aggregate boundary, concurrent registrations could produce ambiguous geographic assignments for airports. The invariant is enforced at construction time, making it impossible to persist an `AirControlArea` with an invalid or conflicting boundary.

---

## Aggregate 2: Airport

### Invariant Demonstrated

> *An airport must belong to exactly one air control area, and its coordinates must fall strictly within that area's geographic boundary. Additionally, its IATA and ICAO codes must be unique worldwide.*

### Scenario

A **Backoffice Operator** tries to register an airport whose coordinates do not fall inside the declared air control area. The system rejects it.

![Airport Sequence](../backoffice_confirguration_context/sequence_diagrams/US11_Airport_CoordinatesOutsideBoundary.svg)

### Explanation

`Airport` enforces two critical invariants simultaneously: the uniqueness of its IATA and ICAO codes worldwide, and the geographic coherence that its coordinates must lie within its assigned `AirControlArea` boundary (confirmed by client clarification). Separating `Airport` from `AirControlArea` as distinct aggregates follows DDD principles — an airport has its own lifecycle independently of the area's boundary definition. The cross-aggregate reference is made exclusively by `AreaCode` (value object), never by direct object reference, preserving loose coupling between aggregates.

---

## Aggregate 3: EngineModel

### Invariant Demonstrated

> *The combination of model name and manufacturer must be unique in the system. Additionally, thrust profile values must be strictly positive.*

### Scenario

A **Backoffice Operator** tries to register an engine model whose name + manufacturer combination already exists in the system.

![EngineModel Sequence](../backoffice_confirguration_context/sequence_diagrams/US11_EngineModel_DuplicateIdentity.svg)

### Explanation

`EngineModel` owns the invariant that its identity — the combination of `modelName` and `Manufacturer` — is unique across the system. This identity is encapsulated in `EngineModelIdentity`, a value object that exposes a `sameValueAs()` operation for equality checks. Note that per client clarification, a single entity can be both an aircraft and an engine manufacturer, so `Manufacturer` is a shared value object reused across contexts. Additionally, the `ThrustProfile` value object enforces that both static and cruise thrust values are strictly positive, which is a prerequisite for any valid physics simulation downstream.

---

## Aggregate 4: AircraftModel

### Invariant Demonstrated

> *An aircraft model must always retain at least one certified engine model (variant). Removing the last certified engine is forbidden (US058).*

### Scenario

A **Backoffice Operator** attempts to remove the only remaining certified engine from an aircraft model. The aggregate root detects the violation and blocks the operation.

![AircraftModel Sequence](../backoffice_confirguration_context/sequence_diagrams/US11_AircraftModel_RemoveLastEngine.svg)

### Explanation

`AircraftModel` is the aggregate root responsible for managing its collection of `AircraftModelVariant` entities — each variant representing a certified engine configuration (one model + one engine pairing). The aggregate enforces the invariant that `variants` is never empty: an aircraft model without at least one certified engine is physically meaningless and cannot support any simulation. This invariant can only be safely enforced by the aggregate root, which controls all write access to the internal `variants` collection, making it the correct transactional boundary for this business rule. Client clarification also confirmed that engines from different manufacturers can be certified for the same aircraft model, which is precisely why the variant approach was adopted.

---

*Document produced for Sprint1 — US11 Backoffice Configuration Context.*