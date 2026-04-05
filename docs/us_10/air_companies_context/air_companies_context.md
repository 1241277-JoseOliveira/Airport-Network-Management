# US11 — Aggregate Justification: Air Companies Context

> **US11:** *"As Project Manager, I want the team to illustrate one representative scenario per aggregate with a sequence diagram and a short explanation, so that the aggregate's responsibility is demonstrated through an invariant it enforces."*

---

## Overview

This document covers the four aggregates belonging to the **Air Companies** bounded context: `AirTransportCompany`, `Collaborator`, `Aircraft`, and `FlightRoute`. For each aggregate, a representative scenario is presented via a UML sequence diagram, followed by a short explanation of the invariant being enforced and why the aggregate is the correct transactional boundary for that rule.

---

## Aggregate 1: AirTransportCompany

### Invariant Demonstrated

> *An air transport company must have an IATA designator (exactly 2 uppercase letters) and an ICAO code (2-3 uppercase letters) that are globally unique across the system.*

### Scenario

A **Backoffice Operator** attempts to register a new air transport company using an IATA code that has already been assigned to another airline. The system rejects the operation.

![AirTransportCompany Sequence](./sequence_diagrams/US11_AirTransportCompany_DuplicateIATA.svg)

### Explanation

`AirTransportCompany` is the root entity for the airline's identity. Its uniqueness relies heavily on the `AirlineDesignator` and `CompanyIcaoCode` value objects. While the value objects themselves enforce formatting rules (e.g., length and uppercase characters), the uniqueness invariant must be validated by a Domain Service before the aggregate is created and persisted. By keeping this aggregate independent and free of large internal collections (like staff or fleet), we ensure that validating and saving its core identity is highly performant and free of locking issues.

---

## Aggregate 2: Collaborator

### Invariant Demonstrated

> *A collaborator must be linked to a valid employer, which can dynamically be either an Air Transport Company OR an Air Control Area. The employer type must strictly belong to the allowed `CustomerType` enumeration.*

### Scenario

A **Backoffice Operator** attempts to register a collaborator with an unrecognized or invalid employer type. The value object rejects the creation.

![Collaborator Sequence](./sequence_diagrams/US11_Collaborator_InvalidEmployer.svg)

### Explanation

`Collaborator` was promoted to an Aggregate Root specifically to handle the business rule (US061) that an employee can work for different types of organizations (Airline or Control Area). The invariant is protected by the `EmployerReference` value object, which structurally binds a `referenceId` to a specific `CustomerType`. By enforcing this at the Value Object level during the aggregate's construction, the system guarantees that no collaborator can exist in an ambiguous employment state, and it prevents tight coupling to the `AirTransportCompany` aggregate.

---

## Aggregate 3: Aircraft

### Invariant Demonstrated

> *An aircraft's cabin configuration must be physically coherent; no declared passenger class (First, Business, Economy) can have 0 seats, and the total capacity must be logically calculated.*

### Scenario

An **Air Transport Company Collaborator** tries to add a new aircraft to the fleet but submits a cabin configuration where one of the declared classes has 0 seats. The creation is blocked.

![Aircraft Sequence](./sequence_diagrams/US11_Aircraft_InvalidCabin.svg)

### Explanation

The `Aircraft` aggregate encapsulates its physical attributes and lifecycle separately from the company it belongs to. The `CabinConfiguration` value object acts as the guardian for the seating arrangement invariant. When instantiated, it enforces that any map of seats provided contains valid, positive integers for the respective `CabinClass`. Enforcing this at the VO level guarantees that the `Aircraft` aggregate is never placed into an invalid state regarding its capacity, which is crucial for downstream systems like flight planning and ticketing.

---

## Aggregate 4: Pilot

### Invariant Demonstrated

> *A pilot must be certified for at least one aircraft model upon creation. A pilot with no certified models cannot be registered in the system.*

### Scenario

An **Air Transport Company Collaborator** attempts to add a new pilot to the company roster without providing any certified aircraft model. The system rejects the operation.

![Pilot Sequence](./sequence_diagrams/US11_Pilot_NoCertifiedModel.svg)

### Explanation

`Pilot` is an Aggregate Root that extends the notion of a `Collaborator` with aviation-specific responsibilities. The invariant requiring at least one certified `AircraftModel` is enforced at construction time within the aggregate itself, by validating that `certifiedModels` is neither null nor empty. This rule derives directly from US075, which states that a pilot must be certified to pilot one or more aircraft models. Separating `Pilot` from `Collaborator` as its own aggregate avoids polluting the generic collaborator concept with aviation-specific rules, and ensures that no `Pilot` can ever be persisted in a state where it would be impossible to assign them to any flight.

---

## Aggregate 5: FlightRoute

### Invariant Demonstrated

> *A flight route's name must inherently link to its operating company by starting with the company's 2-letter IATA prefix, followed by 1 to 4 digits.*

### Scenario

An **Air Transport Company Collaborator** tries to create a flight route with a name that does not match their company's designated IATA prefix (e.g., trying to use "BA123" when their company is "TP").

![FlightRoute Sequence](./sequence_diagrams/US11_FlightRoute_InvalidName.svg)

### Explanation

`FlightRoute` acts as an autonomous aggregate because flight plans are heavily dependent on it. The invariant regarding the route's nomenclature is enforced by the `FlightRouteName` value object. To enforce this rule, the aggregate requires contextual data (the owning company's IATA code) at the moment of creation. By injecting the company's prefix into the value object validation, the aggregate ensures that no route can be successfully instantiated or persisted with a mismatched or unauthorized nomenclature.