# Domain Model Artifacts: Air Companies Context

This document describes the domain artifacts belonging to the **Air Companies Context**. This context is responsible for managing air transport companies, their fleets (physical aircraft), their employees (such as pilots), and the flight routes they operate.

The modeling follows **Domain-Driven Design (DDD)** principles, dividing the context into four main Aggregates to ensure transactional consistency, optimal database performance, and strict protection of business rules.

---

## 1. Aggregate: Air Transport Company

This aggregate is the commercial operational core. It represents the corporate entity of an airline.

### **Aggregate Root**
* **`AirTransportCompany`**: The root of the aggregate. It guarantees the company's uniqueness through its core identification attributes (IATA and ICAO codes).
* **Design Choice (No internal collections):** To avoid the **Large Collection Anti-Pattern**, this aggregate *does not* hold a list of its employees. Loading a company with potentially thousands of staff members into memory just to register one new pilot would cause severe performance bottlenecks and database concurrency issues (locking). Instead, the relationship is inverted: the Collaborators hold a reference to the Company.

### **Value Objects (VOs)**
* **`AirlineDesignator`**: Represents the company's IATA code. Enforces the business rule of containing exactly 2 uppercase letters.
* **`CompanyIcaoCode`**: Represents the company's ICAO code. Enforces the business rule of containing 2 to 3 uppercase letters.

---

## 2. Aggregate: Collaborator

This aggregate represents an employee/user working for a customer (e.g., a pilot or a backoffice operator).

### **Aggregate Root**
* **`Collaborator`**: The root of the aggregate. It manages the employee's certifications, position, and active status.
  * **Design Choice (Why it was promoted to a Root)**:
      1. **Flexibility (US061):** Business rules strictly state that a collaborator can work for an *Air Transport Company* **OR** an *Air Control Area*. If the Collaborator was an internal entity trapped inside the `AirTransportCompany` aggregate, it would be impossible to assign them to an Air Control Area.
      2. **Efficiency:** By being an independent Aggregate Root, Backoffice Operators can instantly register or update a collaborator directly in the repository, maintaining high system performance.

### **Value Objects (VOs)**
* **`EmployerReference`**: A specialized Value Object that links the collaborator to their employer. It stores the `referenceId` (the ID of the employer) and the `type` of employer, allowing dynamic association.
* **`CustomerType` (Enum)**: Defines the allowed employer types (`AIR_TRANSPORT_COMPANY` or `AIR_CONTROL_AREA`).

---

## 3. Aggregate: Aircraft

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

## 4. Aggregate: Flight Route

Represents a planned commercial route between two airports, operated by a specific airline.

### **Aggregate Root**
* **`FlightRoute`**: The root of the aggregate. It defines the spatial and temporal rules of a journey. It is an autonomous aggregate because flight plans (`FlightPlan` in the *Flight Management* context) depend heavily on its existence and activation state. It references the owning company and the origin/destination airports exclusively by ID.

### **Value Objects (VOs)**
* **`FlightRouteName`**: The identifying name of the route. Enforces the business rule that the name must start with the owning company's IATA prefix (2 letters) followed by 1 to 4 digits (e.g., "TP123").

---

## 5. Cross-Context References (Integration on the General Domain Model)

To maintain loose coupling and respect DDD boundaries, aggregates in this context communicate with outside contexts **exclusively through Identifiers (IDs)**:

* **To the *Shared Kernel*:**
    * `Collaborator` uses `SystemUserId` to link to global access and user profile data (email, password, clearance).
    * `Aircraft` uses `CountryCode` to identify the country where its registration was issued.
* **To the *Backoffice Configuration*:**
    * `Collaborator` uses `EmployerReference` which can dynamically point to an `AirControlArea` ID if the employee works for traffic control instead of an airline.
    * `FlightRoute` uses `IataCode` to identify the origin and destination airports, delegating geographic responsibility to the Backoffice.
    * `Aircraft` uses `AircraftModelVariantId` to link to the technical characteristics (weights, aerodynamics) of its catalog model.