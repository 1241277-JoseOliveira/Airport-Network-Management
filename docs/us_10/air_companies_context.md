# Domain Model Artifacts: Air Companies Context

This document describes the domain artifacts belonging to the **Air Companies Context**. This context is responsible for managing air transport companies, their fleets (physical aircraft), their employees (such as pilots), and the flight routes they operate.

The modeling follows **Domain-Driven Design (DDD)** principles, dividing the context into three main Aggregates to ensure transactional consistency and protect business rules.

---

## 1. Aggregate: Air Transport Company

This aggregate is the commercial operational core. It represents the corporate entity and the human resources (collaborators) that manage and operate it.

### **Aggregate Root**
* **`AirTransportCompany`**: The root of the aggregate. It guarantees the company's uniqueness through its codes (IATA and ICAO) and acts as the single entry point to add or manage the state of its collaborators.

### **Entities**
* **`Collaborator`**: Represents a company employee (e.g., a pilot or a company backoffice operator). It is an internal **Entity** because it has a lifecycle and a state that changes over time (it can be activated/deactivated and receive new aircraft model certifications), but its identity only makes sense within the boundary of the company it belongs to.

### **Value Objects (VOs)**
* **`AirlineDesignator`**: Represents the company's IATA code. Enforces the business rule of containing exactly 2 uppercase letters.
* **`CompanyIcaoCode`**: Represents the company's ICAO code. Enforces the business rule of containing 2 to 3 uppercase letters.

---

## 2. Aggregate: Aircraft

This aggregate represents the physical aircraft (the actual plane of metal and wire) that belongs to a company's fleet.

### **Aggregate Root**
* **`Aircraft`**: The root of the aggregate. It has its own lifecycle independent of the company (it can be bought, sold, or decommissioned). Therefore, it is modeled as a separate aggregate. It references its catalog model (`AircraftModelVariantId`) and its owning company (`AirTransportCompanyId`) exclusively by ID.

### **Value Objects (VOs)**
* **`Registration`**: The aircraft's tail number/registration. It is a natural, worldwide unique identifier and cannot be blank.
* **`CabinConfiguration`**: Groups the seating arrangement of the aircraft. It enforces the invariant that no class has 0 seats and calculates the total available seats.
* **`CrewSize`**: Represents the size of the technical flight crew required to operate the aircraft.
* **`AircraftStatus` (Enum)**: Defines the finite state machine of the aircraft (`OPERATIONAL`, `MAINTENANCE`, `DECOMMISSIONED`).
* **`CabinClass` (Enum)**: Standardizes the available classes (`FIRST`, `BUSINESS`, `ECONOMY`).

---

## 3. Aggregate: Flight Route

Represents a planned commercial route between two airports, operated by a specific airline.

### **Aggregate Root**
* **`FlightRoute`**: The root of the aggregate. It defines the spatial and temporal rules of a journey. It is an autonomous aggregate because flight plans (`FlightPlan` in the *Flight Management* context) depend heavily on its existence and activation state. It references the owning company and the origin/destination airports exclusively by ID.

### **Value Objects (VOs)**
* **`FlightRouteName`**: The identifying name of the route. Enforces the business rule that the name must start with the owning company's IATA prefix (2 letters) followed by 1 to 4 digits (e.g., "TP123").
* **`FlightType` (Enum)**: Indicates the type of operation planned for this route (e.g., `REGULAR`, `CHARTER`).

---

## 4. Cross-Context References (Integration)

To maintain loose coupling and respect DDD boundaries, this context references concepts from other contexts **exclusively through Identifiers (IDs)**:

* **To the *Shared Kernel*:**
    * `Collaborator` uses `SystemUserId` to link to global access and user profile data.
    * `Aircraft` uses `CountryCode` to identify the country where its registration was issued.
* **To the *Backoffice Configuration*:**
    * `FlightRoute` uses `IataCode` to identify the origin and destination airports, delegating geographic responsibility to the Backoffice.
    * `Aircraft` uses `AircraftModelVariantId` to link to the technical characteristics (weights, aerodynamics) of its catalog model.