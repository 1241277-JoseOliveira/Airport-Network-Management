# Glossary

**Terms, Expressions, and Acronyms (TEA) must be organized alphabetically.**

| **_TEA_** (EN) | **_Description_** (EN) |
|:---|:---|
| **ADMIN** | A system actor responsible for managing users of the backoffice, including registering, enabling, and disabling them. |
| **AGGREGATE** | A Domain-Driven Design (DDD) pattern clustering associated objects treated as a unit for data changes, ensuring all internal invariants are enforced. |
| **AIR CONTROL AREA** | A geographic area with boundaries where flight simulation and air traffic coordination take place. |
| **AIR TRANSPORT COMPANY** | A company that uses the system to register aircraft and flights, identified by unique IATA and ICAO codes. |
| **AIR TRANSPORT COMPANY COLLABORATOR (ATCC)** | A system user associated with an air transport company capable of registering aircraft, flight routes, and managing pilots. |
| **AIRCRAFT** | An instance of a specific aircraft model, characterized by a unique registration, company, cabin configuration, and crew size. |
| **AIRCRAFT MODEL** | A motorized commercial aircraft definition characterized by its maker, type, motorization, weights (empty, MTOW, MZFW), fuel capacity, and aerodynamic coefficients. |
| **AIRPORT** | A geographic point characterized by a name, town, country, IATA/ICAO codes, coordinates, and altitude above sea level. |
| **ANEMIC DOMAIN MODEL** | An anti-pattern in object-oriented design where objects are merely data structures devoid of behavior, with all logic concentrated in separate service classes. |
| **ATMOSPHERIC DATA** | Represents info of the atmosphere, it stores temperature, barometric pressure (QNH), and humidity. |
| **BACKOFFICE OPERATOR** | A system actor who feeds base system information (e.g., aircraft models, airports, air transport companies) into the system to alleviate the load on clients. |
| **CLOUD LAYER** | Represents info of the clouds, it stores the coverage type and the altitude of the layer. |
| **CORE FLIGHT DSL** | A Domain Specific Language used to formally describe flight plans, which must be imported, syntactically and semantically validated, and processed using ANTLR. |
| **DOMAIN-DRIVEN DESIGN (DDD)** | A software engineering approach for tackling complexity in the heart of software by organizing the code to align closely with the business domain. |
| **DRAG** | An aerodynamic force applied to the aircraft, calculated using the drag coefficient, air density, wing area, and aircraft velocity. |
| **ENTITY** | A domain object with rich behavior that requires tracking its unique identity over time. |
| **FACTORY** | A DDD pattern used to provide encapsulation when the creation of an entire aggregate or a complex value object becomes complicated. |
| **FLIGHT** | A connection between two airports, composed of one or more flight legs, having a unique flight designator, type, departure time, and scheduled arrival. |
| **FLIGHT CONTROL OPERATOR (FCO)** | A user from a flight control entity responsible for testing flight plans and simulating air control. |
| **FLIGHT PLAN** | A formal description of how a flight takes place, instantiated from a route and including specific operational data like departure date/time, aircraft, pilot, and fuel load. |
| **LEG (FLIGHT LEG)** | A single, non-stop journey segment between two airports within a flight plan, defined by one take-off and one landing, containing operational data like departure, arrival, and fuel. |
| **LIFT** | An aerodynamic force applied to the aircraft, calculated using the lift coefficient, air density, wing area, and aircraft velocity. |
| **NODE (JUNCTION)** | A connection between two or more route segments that allows an aircraft to transition between those segments. |
| **OBSERVATION TIME** | Represents info of the time, it stores the specific date and time when the weather data was recorded. |
| **PILOT** | A system user certified to fly one or more aircraft models, responsible for registering and testing flight plans. |
| **REPOSITORY** | A DDD concept used to abstract and hide the details of persisting and reconstructing objects from the rest of the application code, behaving like a collection. |
| **RETROSPECTIVE** | A team session held after a sprint to reflect on the work process, identifying positive points and areas to improve for the next iteration. |
| **ROUTE** | A planned path between a start and end airport, identified by a unique name consisting of the company's initials and up to 4 numbers. |
| **SEGMENT** | A linear path connecting two points in space, characterized by starting and ending node coordinates, allowed altitude slots, width, and wind data. |
| **THRUST** | A propulsion parameter supplied by the manufacturer representing the engine's power, which decreases with altitude. |
| **UBIQUITOUS LANGUAGE** | A shared vocabulary utilized by both domain experts and software developers to ensure clear communication and to directly reflect domain concepts in the code. |
| **USER STORY** | A short, simple description of a feature or task to be carried out by the development team, reflecting the requirements requested by the client. |
| **VALUE OBJECT** | An immutable DDD object identified by the equality of its attributes, used to describe, quantify, or classify an Entity without needing its own unique identity. |
| **VISIBILITY** | Represents the visibility range, it stores the distance in meters and whether it is a Runway Visual Range (RVR) measurement. |
| **WEATHER CONDITION** | Represents the general state of the weather (e.g., CLEAR, RAINY, STORMY, FOGGY). |
| **WEATHER PERSON** | A system actor responsible for accessing the system to register and import bulk weather data for specific air control areas. |
| **WEATHER REPORT** | The root of an aggregate used to manage meteorological data captured or predicted for a specific area at a specific point in time. |
| **WIND CONDITION** | Represents the condition of the wind, it stores its direction and degrees and its speed. |