# Glossary

**Terms, Expressions, and Acronyms (TEA) must be organized alphabetically.**

| **_TEA_** (EN) | **_Description_** (EN) |
|:---|:---|
| **ADMIN** | A system actor responsible for managing users of the backoffice, including registering, enabling, and disabling them. |
| **AGGREGATE** | A Domain-Driven Design (DDD) pattern clustering associated objects treated as a unit for data changes, ensuring all internal invariants are enforced. |
| **AIR CONTROL AREA** | A geographic area with boundaries where flight simulation and air traffic coordination take place. The area code must be unique in the system, and geographic boundaries must be valid. |
| **AIR TRANSPORT COMPANY** | A company that uses the system to register aircraft and flights. A company has a company name, an IATA code (2 letters), and an ICAO code (2-3 letters) that must be unique. |
| **AIR TRANSPORT COMPANY COLLABORATOR (ATCC)** | A system user associated with an air transport company capable of registering aircraft, flight routes, and managing pilots. |
| **AIRCRAFT** | An instance of a specific aircraft model. It is characterized by a unique registration, Maximum Zero Fuel Weight (MZFW), company, cabin configuration (number of seats in each class), and number of elements of the flight crew. |
| **AIRCRAFT MODEL** | A motorized commercial aircraft definition. It is characterized by its Model ID, maker, type (passenger, cargo, mixed), motorization, empty weight, Maximum take-off weight (MTOW), maximum fuel capacity, service ceiling, cruise speed, wing area, drag coefficient, and lift coefficient. |
| **AIRPORT** | A geographic point characterized by a name, town, country, IATA airport code, ICAO airport code, coordinates, and altitude above sea level. |
| **ANEMIC DOMAIN MODEL** | An anti-pattern in object-oriented design where objects are merely data structures devoid of behavior, with all logic concentrated in separate service classes. |
| **ATMOSPHERIC DATA** | Represents info of the atmosphere, it stores temperature, barometric pressure (QNH), and humidity. |
| **BACKOFFICE OPERATOR** | A system actor who feeds base system information (e.g., aircraft models, airports, air traffic areas) into the system so that clients are not overloaded. |
| **CLOUD LAYER** | Represents info of the clouds, it stores the coverage type and the altitude of the layer. |
| **CONCURRENCY BLOCK** | A logical grouping of DRAFT flight plans that operate during the same date and time shift (e.g., Morning, Afternoon, Night), used to perform batch simulations and detect airspace overlapping. |
| **CORE FLIGHT DSL** | A Domain Specific Language used to formally describe flight plans, which must be imported, lexically, syntactically and semantically validated, and processed using ANTLR. |
| **C-SIMULATOR** | An external system component (written in C) responsible for simulating the physical dynamics of a flight, calculating fuel consumption, and detecting airspace collisions in batch validations. |
| **DOMAIN-DRIVEN DESIGN (DDD)** | A software engineering approach for tackling complexity in the heart of software by organizing the code to align closely with the business domain. |
| **DRAG** | An aerodynamic force applied to the aircraft, calculated using the drag coefficient, air density, wing area, and aircraft velocity. |
| **ENTITY** | A domain object with rich behavior that requires tracking its unique identity over time. |
| **FACTORY** | A DDD pattern used to provide encapsulation when the creation of an entire aggregate or a complex value object becomes complicated. |
| **FLIGHT** | A connection between two airports. While there may be direct flights and flights with stops, only direct flights are considered. A flight has a unique flight designator (format: $xxn(n)(n)(n)(a)$), type (regular or charter), departure day/time, and scheduled arrival. A flight is an "instantiation" of a route, including flight-specific information like the date/time, aircraft, and load (people and cargo). |
| **FLIGHT CONTROL OPERATOR (FCO)** | A user from a flight control entity responsible for testing flight plans and simulating air control. |
| **FLIGHT PLAN** | Describes how a flight takes place, including the fuel load. It represents a complete flight operation and may include multiple take-offs and landings. It is defined by a flight block containing a unique identifier, type, and one or more leg blocks. |
| **FLIGHT PROFILE** | An operational definition within a flight leg that dictates the specific parameters for the aircraft's phases: Climb, Cruise, and Descend, including targeted speeds, altitudes, and vertical rates. |
| **LEG (FLIGHT LEG)** | A single, non-stop journey segment between two airports within a flight plan, defined by one take-off and one landing. Each leg contains its own operational data, including departure, arrival, segments, and fuel. |
| **LIFT** | An aerodynamic force applied to the aircraft, calculated using the lift coefficient, air density, wing area, and aircraft velocity. |
| **NODE (JUNCTION)** | A connection between two or more segments, so that the aircraft may move between segments. |
| **OBSERVATION TIME** | Represents info of the time, it stores the specific date and time when the weather data was recorded. |
| **PILOT** | A system user certified to pilot one or more aircraft models, responsible for registering and testing flight plans. |
| **REPOSITORY** | A DDD concept used to abstract and hide the details of persisting and reconstructing objects from the rest of the application code, behaving like a collection. |
| **RETROSPECTIVE** | A team session held after a sprint to reflect on the work process, identifying positive points and areas to improve for the next iteration. |
| **ROUTE (FLIGHT ROUTE)** | A planned path between a start and end airport. It has a unique name consisting of 2 letters (the company's initials) and up to 4 numbers (e.g., TP123). |
| **SEGMENT** | A linear path connecting two points. It is characterized by the coordinates of the beginning and ending nodes, allowed altitude slots, width for each altitude slot, and wind direction/speed. |
| **THRUST** | A propulsion parameter supplied by the manufacturer, usually at sea level and at two speeds, which decreases with altitude. |
| **TSFC (Thrust Specific Fuel Consumption)** | Describes the fuel efficiency of an engine design with respect to thrust output, representing fuel consumption per unit of thrust. |
| **UBIQUITOUS LANGUAGE** | A shared vocabulary utilized by both domain experts and software developers to ensure clear communication and to directly reflect domain concepts in the code. |
| **USER STORY** | A short, simple description of a feature or task to be carried out by the development team, reflecting the requirements requested by the client. |
| **VALUE OBJECT** | An immutable DDD object identified by the equality of its attributes, used to describe, quantify, or classify an Entity without needing its own unique identity. |
| **VISIBILITY** | Represents the visibility range, it stores the distance in meters and whether it is a Runway Visual Range (RVR) measurement. |
| **VISITOR PATTERN** | A behavioral software design pattern utilized in the processing of the Core Flight DSL. It separates the syntax parsing logic from the semantic validations and Domain Object creation. |
| **WEATHER CONDITION** | Represents the general state of the weather (e.g., CLEAR, RAINY, STORMY, FOGGY). |
| **WEATHER PERSON** | A system actor responsible for registering and importing bulk weather data for specific air control areas into the system. |
| **WEATHER REPORT** | The root of an aggregate used to manage meteorological data captured or predicted for a specific area at a specific point in time. |
| **WIND CONDITION** | Represents the condition of the wind, it stores its direction and degrees and its speed. |