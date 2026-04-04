# US11 — Aggregate Justification: Weather Service Context

> **US11:** *"As Project Manager, I want the team to illustrate one representative scenario per aggregate with a sequence diagram and a short explanation, so that the aggregate's responsibility is demonstrated through an invariant it enforces."*

---

## Overview

This document covers the single aggregate belonging to the **Weather Service** bounded context: `WeatherReport`. A representative scenario is presented via a UML sequence diagram, followed by a short explanation of the invariant being enforced and why the aggregate is the correct transactional boundary for that rule.

---

## Aggregate 1: WeatherReport

### Invariant Demonstrated

> *A WeatherReport must contain weather conditions for every segment present in its associated flight plan. Submitting a report with missing segment coverage is forbidden.*

### Scenario

A **Pilot** attempts to add weather data to a flight plan, but omits conditions for one or more of the plan's segments. The domain service detects the gap and the aggregate rejects the submission.

![WeatherReport Sequence](us11_weather_report_ddd.svg)

### Explanation

`WeatherReport` is the aggregate root responsible for holding all `SegmentWeatherCondition` entities — one per segment of the associated flight plan. The central invariant enforced here is **complete segment coverage**: every segment declared in the flight plan must have a corresponding weather entry before the report can be persisted. A partial report is operationally meaningless, as the downstream simulation module requires full atmospheric data across all segments to model aircraft behaviour correctly.

The invariant is enforced in two layers. First, `WeatherReportDomainService` performs a cross-aggregate validation by comparing the segments of the referenced `FlightPlan` against the set of `SegmentWeatherCondition` entries provided by the pilot. This responsibility belongs to a domain service rather than to either aggregate root, because the check requires knowledge of both `FlightPlan` and `WeatherReport` — neither should depend on the internals of the other. The cross-aggregate reference is maintained exclusively by `FlightPlanId` (a value object), never by direct object reference, preserving loose coupling. Second, the `WeatherReport` constructor enforces the structural invariant that `conditions` is never empty (`conditions.size() >= 1`), acting as a last line of defence against a malformed object graph.

Additionally, each `SegmentWeatherCondition` entity encapsulates its own fine-grained invariants via its value objects: wind speed and visibility must be non-negative, and temperature must lie within a physically plausible range. These are enforced at construction time, ensuring no invalid atmospheric state can enter the domain model. The aggregate is also designed to be effectively immutable once submitted — the `collectedAt : Timestamp` value object records the moment of collection, and weather data is not partially updated after the fact. A new `WeatherReport` supersedes the previous one if a revision is needed.

---
