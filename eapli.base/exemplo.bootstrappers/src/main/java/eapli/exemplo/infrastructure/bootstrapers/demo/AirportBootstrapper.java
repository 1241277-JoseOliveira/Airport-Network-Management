package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.airportmanagement.application.AddAirportController;
import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import eapli.framework.actions.Action;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AirportBootstrapper implements Action {
    private static final Logger LOGGER = LogManager.getLogger(AirportBootstrapper.class);

    @Override
    public boolean execute() {
        final AddAirportController controller = new AddAirportController();

        // Find EUR01 and EUR02 from the repository
        AirControlArea eur01 = null;
        AirControlArea eur02 = null;
        for (AirControlArea area : controller.airControlAreas()) {
            String code = area.areaCode().toString();
            if ("EUR01".equals(code)) eur01 = area;
            else if ("EUR02".equals(code)) eur02 = area;
        }

        if (eur01 == null) {
            LOGGER.error("-> EUR01 not found. Cannot bootstrap EUR01 airports.");
        } else {
            // --- EUR01 airports: lat [30,50], lon [-20,10] ---
            addAirport(controller, "OPO", "LPPR", "Francisco Sa Carneiro", "Porto",    "PT",  41.2481, -8.6813,   69.0, eur01);
            addAirport(controller, "LIS", "LPPT", "Humberto Delgado",      "Lisboa",   "PT",  38.7742, -9.1342,  114.0, eur01);
            addAirport(controller, "FAO", "LPFR", "Faro",                  "Faro",     "PT",  37.0144, -7.9659,    7.0, eur01);
            addAirport(controller, "MAD", "LEMD", "Adolfo Suarez Barajas", "Madrid",   "ES",  40.4800, -3.5600,  609.0, eur01);
            addAirport(controller, "BCN", "LEBL", "El Prat de Llobregat",  "Barcelona","ES",  41.2971,  2.0785,    4.0, eur01);
            addAirport(controller, "SVQ", "LEZL", "San Pablo",             "Sevilla",  "ES",  37.4180, -5.8931,   34.0, eur01);
            addAirport(controller, "AGP", "LEMG", "Costa del Sol",         "Malaga",   "ES",  36.6749, -4.4991,   52.0, eur01);
            addAirport(controller, "BIO", "LEBB", "Bilbao",                "Bilbao",   "ES",  43.3011, -2.9106,   42.0, eur01);
            addAirport(controller, "NCE", "LFMN", "Cote dAzur",           "Nice",     "FR",  43.6584,  7.2159,    3.0, eur01);
            addAirport(controller, "MXP", "LIMC", "Malpensa",              "Milano",   "IT",  45.6306,  8.7231,  234.0, eur01);
            addAirport(controller, "GVA", "LSGG", "Geneve Cointrin",       "Geneva",   "CH",  46.2381,  6.1089,  430.0, eur01);
            addAirport(controller, "TLS", "LFBO", "Toulouse Blagnac",      "Toulouse", "FR",  43.6293,  1.3638,  152.0, eur01);
            addAirport(controller, "CDG", "LFPG", "Charles de Gaulle",     "Paris",    "FR",  49.0097,  2.5479,  119.0, eur01);
        }

        if (eur02 == null) {
            LOGGER.error("-> EUR02 not found. Cannot bootstrap EUR02 airports.");
        } else {
            // --- EUR02 airports: lat [48,58], lon [-3,15] ---
            addAirport(controller, "FRA", "EDDF", "Frankfurt am Main",     "Frankfurt",   "DE",  50.0379,  8.5622,  111.0, eur02);
            addAirport(controller, "LHR", "EGLL", "London Heathrow",       "London",      "GB",  51.4700, -0.4543,   25.0, eur02);
            addAirport(controller, "AMS", "EHAM", "Amsterdam Schiphol",    "Amsterdam",   "NL",  52.3086,  4.7639,   -4.0, eur02);
            addAirport(controller, "BRU", "EBBR", "Brussels National",     "Brussels",    "BE",  50.9014,  4.4844,   56.0, eur02);
            addAirport(controller, "DUS", "EDDL", "Dusseldorf",            "Dusseldorf",  "DE",  51.2895,  6.7668,   45.0, eur02);
            addAirport(controller, "MAN", "EGCC", "Manchester",            "Manchester",  "GB",  53.3537, -2.2750,   78.0, eur02);
            addAirport(controller, "HAM", "EDDH", "Hamburg",               "Hamburg",     "DE",  53.6303,  9.9882,   16.0, eur02);
            addAirport(controller, "CPH", "EKCH", "Kastrup",               "Copenhagen",  "DK",  55.6180, 12.6561,    5.0, eur02);
        }

        return true;
    }

    private void addAirport(AddAirportController ctrl,
                             String iata, String icao, String name, String city,
                             String country, double lat, double lon,
                             double elevation, AirControlArea area) {
        try {
            ctrl.addAirport(iata, icao, name, city, country, lat, lon, elevation, area);
            LOGGER.info("-> Airport '{}' ({}) bootstrapped.", iata, icao);
        } catch (Exception e) {
            LOGGER.warn("-> Airport '{}' already exists or error: {}", iata, e.getMessage());
        }
    }
}