# Domain Model Artifacts: Weather Service Context

This document describes the domain artifacts belonging to the **Weather Service Context**. This context is responsible for managing weather observations and reports within specific control areas to support flight safety decisions.

The modeling follows **Domain-Driven Design (DDD)** principles, ensuring that meteorological data is accurately mapped to geographical regions and timeframes.

---

## 1. Aggregate: Weather Report

This aggregate manages the meteorological data captured or predicted for a specific area at a specific point in time.

### **Aggregate Root**
* **`WeatherReport`**: The root of the aggregate. It is used to manage each report and its info, such as the area it belongs to, the time of observation, and the specific weather metrics.

### **Value Objects (VOs)**
* **`WeatherCondition`**: Represents the general state of the weather (e.g., CLEAR, RAINY, STORMY, FOGGY).
* **`WindyCondition`**: Represents the condition of the wind, it stores its direction in degrees and its speed.
* **`Visibility`**: Represents the visibility range, it stores the distance in meters and whether it is a Runway Visual Range (RVR) measurement.
* **`AtmosphericData`**: Represents technical atmospheric info, such as temperature, barometric pressure (QNH), and humidity.
* **`CloudLayer`**: Represents the cloud coverage (e.g., FEW, SCATTERED, BROKEN, OVERCAST) and the altitude of the layer.
* **`ObservationTime`**: Represents the specific date and time when the weather data was recorded or its period of validity.

![Weather Report Aggregate](weather_report_aggregate.svg)

---

## 2. Aggregate: Weather Station

This aggregate represents the physical or virtual station that provides the meteorological data.

### **Aggregate Root**
* **`WeatherStation`**: The root of the aggregate. It manages the station's identification, geographical location, and its current operational status.

### **Value Objects (VOs)**
* **`Coordinates`**: Represents the latitude and longitude of the station's location.
* **`StationStatus`**: Represents the current state of the station (ACTIVE, MAINTENANCE, OFFLINE).
* **`StationType`**: Represents the method of data collection (AUTOMATIC, MANUAL, SATELLITE).

![Weather Station Aggregate](weather_station_aggregate.svg)

---

## 3. Business Rules and Invariants

* **Immutability**: Weather reports are immutable snapshots; updates are issued as new reports with a more recent `ObservationTime`.
* **Area Link**: Every `WeatherReport` must be associated with a valid `AreaCode` or `AirportCode` (referenced by ID).
* **Safety Thresholds**: The `WeatherReport` provides data used to validate safety constraints (e.g., if wind speed exceeds the aircraft's limit).
* **Spatial Granularity**: As per client requirements, multiple reports can exist for the same `AirControlArea` to account for localized weather variations.