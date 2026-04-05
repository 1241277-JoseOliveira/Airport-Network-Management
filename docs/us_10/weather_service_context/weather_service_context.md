# US11 — Aggregate Justification: Weather Service Context

> **US11:** *"As Project Manager, I want the team to illustrate one representative scenario per aggregate with a sequence diagram and a short explanation, so that the aggregate's responsibility is demonstrated through an invariant it enforces."*

---

## Overview

This document covers the two aggregates belonging to the **Weather Service** bounded context: `WeatherData` and `WeatherReport`. For each aggregate, a representative scenario is presented via a UML sequence diagram, followed by a short explanation of the invariant being enforced and why the aggregate is the correct transactional boundary for that rule.

The Weather Service was introduced as an explicit bounded context during the US010 domain review. The two aggregates address distinct concerns: `WeatherData` captures area-level atmospheric conditions registered by backoffice operators (US041, US042), while `WeatherReport` captures flight-plan-specific weather data submitted by pilots (US082). Conflating these two into a single aggregate would violate high cohesion — they have different lifecycles, different actors, and different invariants.

---

## Aggregate 1: WeatherData

### Invariant Demonstrated

> *A WeatherData entry must be associated with a valid air control area and must contain at least one area weather condition. Registering weather data without conditions is forbidden.*

### Scenario

A **Backoffice Operator** attempts to register weather data for an air control area but provides an empty list of conditions. The aggregate rejects it.

![WeatherData Sequence](WeatherData_aggregate.svg)

### Explanation

`WeatherData` is the aggregate root responsible for holding atmospheric observations recorded per air control area and reference date. It was introduced to give domain representation to US041 (register weather data for an area) and US042 (bulk import from multiple external sources) — both of which had no representation in the original domain model. Its invariant is that `conditions` must never be empty: a `WeatherData` record with no `AreaWeatherCondition` entries is meaningless and cannot be persisted.

The cross-context reference to `AirControlArea` is maintained exclusively by `AreaCode` (a value object), never by direct object reference, preserving loose coupling between contexts. The `source` attribute accommodates US042's requirement to track the origin of each dataset, allowing multiple external sources to contribute weather data for the same area without ambiguity.

---

## Aggregate 2: WeatherReport

### Invariant Demonstrated

> *A WeatherReport must contain weather conditions for every segment present in its associated flight plan. Submitting a report with missing segment coverage is forbidden.*

### Scenario

A **Pilot** attempts to add weather data to a flight plan, but omits conditions for one or more of the plan's segments. The domain service detects the gap and the aggregate rejects the submission.

![WeatherReport Sequence](WeatherReport_aggregate.svg)

### Explanation

`WeatherReport` is the aggregate root responsible for holding all `SegmentWeatherCondition` entities — one per segment of the associated flight plan. The central invariant enforced here is **complete segment coverage**: every segment declared in the flight plan must have a corresponding weather entry before the report can be persisted. A partial report is operationally meaningless, as the downstream simulation module requires full atmospheric data across all segments to model aircraft behaviour correctly.

The invariant is enforced in two layers. First, `WeatherReportDomainService` performs a cross-aggregate validation by comparing the segments of the referenced `FlightPlan` against the set of `SegmentWeatherCondition` entries provided by the pilot. This responsibility belongs to a domain service rather than to either aggregate root, because the check requires knowledge of both `FlightPlan` and `WeatherReport` — neither should depend on the internals of the other. Second, the `WeatherReport` constructor enforces the structural invariant that `conditions` is never empty (`conditions.size() >= 1`), acting as a last line of defence against a malformed object graph.

Regarding the direction of the cross-context reference: it is `FlightPlan` that holds `weatherReportId`, not the other way around. This makes `WeatherReport` an independent aggregate that can be created and validated without the `FlightPlan` needing to be aware of its internal structure, which is the correct DDD approach. The `collectedAt` attribute is stored as `LocalDateTime` directly, as wrapping it in a `Timestamp` value object provided no additional domain invariant beyond what `LocalDateTime` already guarantees as an immutable type.

Each `SegmentWeatherCondition` entity also encapsulates fine-grained invariants via its value objects: wind speed and visibility must be non-negative, and temperature must lie within a physically plausible range. These are enforced at construction time, ensuring no invalid atmospheric state can enter the domain model.

---
