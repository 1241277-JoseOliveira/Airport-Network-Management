package eapli.exemplo.app.web.support;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.domain.AircraftEngineModel;
import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.pilotmanagement.dto.PilotDTO;
import eapli.exemplo.utentemanagement.domain.SignupRequest;
import eapli.exemplo.weathermanagement.application.BulkImportResult;
import eapli.exemplo.weathermanagement.dto.WeatherDataDTO;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class EntityMappers {

    private EntityMappers() {
    }

    public static Map<String, Object> pilot(final PilotDTO dto) {
        return Map.of(
                "username", dto.systemUsername,
                "company", dto.companyIataCode,
                "certifiedModelsCount", dto.certifiedModelsCount,
                "active", dto.active);
    }

    public static Map<String, Object> aircraft(final Aircraft a) {
        return Map.of(
                "registration", a.registration().toString(),
                "status", a.status().toString(),
                "company", a.company().identity().toString(),
                "model", a.model().identity().toString());
    }

    public static Map<String, Object> flightPlanSummary(final FlightPlan fp) {
        final String from = fp.legs().isEmpty() ? "?" : fp.legs().get(0).departure().airport().toString();
        final String to = fp.legs().isEmpty() ? "?" : fp.legs().get(fp.legs().size() - 1).arrival().airport().toString();
        final String date = fp.legs().isEmpty() ? "?" : fp.legs().get(0).departure().dateTime().toLocalDate().toString();
        return Map.of(
                "designator", fp.flightDesignator().value(),
                "from", from,
                "to", to,
                "date", date,
                "status", fp.status().toString());
    }

    public static Map<String, Object> weather(final WeatherDataDTO dto) {
        return Map.of(
                "areaCode", dto.areaCode,
                "referenceDate", dto.referenceDate.toString(),
                "source", dto.source,
                "conditions", dto.conditions);
    }

    public static Map<String, Object> user(final SystemUser u) {
        final Map<String, Object> m = new LinkedHashMap<>();
        m.put("username", u.username().toString());
        m.put("name", u.name().toString());
        m.put("email", u.email().toString());
        m.put("active", u.isActive());
        m.put("roles", u.roleTypes().stream().map(Object::toString).toList());
        return m;
    }

    public static Map<String, Object> signupRequest(final SignupRequest s) {
        return Map.of(
                "username", s.username().toString(),
                "email", s.email().toString(),
                "name", s.name().toString(),
                "mecanographicNumber", s.mecanographicNumber().toString());
    }

    public static Map<String, Object> collaborator(final CollaboratorDTO c) {
        return Map.of(
                "username", c.systemUsername,
                "position", c.positionTitle,
                "email", c.email,
                "phone", c.phoneNumber);
    }

    public static Map<String, Object> customer(final CustomerDTO c) {
        return Map.of("id", c.referenceId);
    }

    public static Map<String, Object> company(final AirTransportCompany c) {
        return Map.of(
                "iata", c.identity().toString(),
                "icao", c.icaoCode().toString(),
                "designation", c.designation());
    }

    public static Map<String, Object> airport(final Airport a) {
        return Map.of(
                "iata", a.identity().toString(),
                "icao", a.icaoCode().toString(),
                "location", a.location().toString(),
                "areaCode", a.areaCode().toString());
    }

    public static Map<String, Object> area(final AirControlArea a) {
        return Map.of("code", a.areaCode().toString(), "fuelCapacity", a.minimumFuelReserve().valueLitres());
    }

    public static Map<String, Object> aircraftModel(final AircraftModel m) {
        return Map.of(
                "id", m.identity(),
                "name", m.modelName(),
                "manufacturer", m.manufacturer(),
                "type", m.type().toString(),
                "maxPassengers", m.maxPassengerCapacity());
    }

    public static Map<String, Object> engineModel(final AircraftEngineModel e) {
        return Map.of(
                "id", e.identity(),
                "name", e.modelName().toString(),
                "manufacturer", e.manufacturer().toString(),
                "type", e.type().toString());
    }

    public static Map<String, Object> bulkImportResult(final BulkImportResult r) {
        return Map.of(
                "success", r.success(),
                "skipped", r.skipped(),
                "errors", r.errors(),
                "errorMessages", r.errorMessages());
    }

    public static <T> List<Map<String, Object>> mapAll(final Iterable<T> items, final java.util.function.Function<T, Map<String, Object>> fn) {
        final List<Map<String, Object>> list = new ArrayList<>();
        for (final T item : items) {
            list.add(fn.apply(item));
        }
        return list;
    }
}
