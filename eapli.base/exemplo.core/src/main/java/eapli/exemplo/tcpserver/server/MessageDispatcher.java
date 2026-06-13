package eapli.exemplo.tcpserver.server;

import eapli.exemplo.tcpserver.handlers.AddAircraftHandler;
import eapli.exemplo.tcpserver.handlers.AddPilotHandler;
import eapli.exemplo.tcpserver.handlers.CreateFlightRouteHandler;
import eapli.exemplo.tcpserver.handlers.DeactivatePilotHandler;
import eapli.exemplo.tcpserver.handlers.DeleteFlightRouteHandler;
import eapli.exemplo.tcpserver.handlers.InsertWeatherDataHandler;
import eapli.exemplo.tcpserver.handlers.ListFleetHandler;
import eapli.exemplo.tcpserver.handlers.ListPilotRosterHandler;
import eapli.exemplo.tcpserver.handlers.LoginHandler;
import eapli.exemplo.tcpserver.handlers.LogoutHandler;
import eapli.exemplo.tcpserver.handlers.RetireAircraftHandler;
import eapli.exemplo.tcpserver.handlers.ValidateFlightPlanHandler;
import eapli.exemplo.tcpserver.handlers.ListAirControlAreasHandler;
import eapli.exemplo.tcpserver.handlers.ConsultWeatherHandler;
import eapli.exemplo.tcpserver.handlers.ListFlightPlansHandler;
import eapli.exemplo.tcpserver.protocol.TcpRequest;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

/**
 * Routes an incoming {@link TcpRequest} to the appropriate handler based on
 * the {@code action} field.
 *
 * <h3>Registered actions</h3>
 * <table border="1">
 *   <tr><th>Action</th><th>Handler</th><th>Role required</th></tr>
 *   <tr><td>LOGIN</td><td>{@link LoginHandler}</td><td>ATCC or PILOT</td></tr>
 *   <tr><td>LOGOUT</td><td>{@link LogoutHandler}</td><td>any authenticated</td></tr>
 *   <tr><td>ADD_AIRCRAFT</td><td>{@link AddAircraftHandler}</td><td>ATCC</td></tr>
 *   <tr><td>LIST_FLEET</td><td>{@link ListFleetHandler}</td><td>ATCC</td></tr>
 *   <tr><td>RETIRE_AIRCRAFT</td><td>{@link RetireAircraftHandler}</td><td>ATCC</td></tr>
 *   <tr><td>CREATE_ROUTE</td><td>{@link CreateFlightRouteHandler}</td><td>ATCC</td></tr>
 *   <tr><td>DELETE_ROUTES</td><td>{@link DeleteFlightRouteHandler}</td><td>ATCC</td></tr>
 *   <tr><td>ADD_PILOT</td><td>{@link AddPilotHandler}</td><td>ATCC</td></tr>
 *   <tr><td>LIST_PILOTS</td><td>{@link ListPilotRosterHandler}</td><td>ATCC</td></tr>
 * </table>
 *
 * <p>Future handlers for US44 (Weather Person) and US86 (Pilot) must be
 * added here without modifying any existing case.</p>
 */
public class MessageDispatcher {

    private final LoginHandler           loginHandler          = new LoginHandler();
    private final LogoutHandler          logoutHandler         = new LogoutHandler();
    private final AddAircraftHandler     addAircraftHandler    = new AddAircraftHandler();
    private final ListFleetHandler       listFleetHandler      = new ListFleetHandler();
    private final RetireAircraftHandler  retireAircraftHandler = new RetireAircraftHandler();
    private final CreateFlightRouteHandler createRouteHandler  = new CreateFlightRouteHandler();
    private final DeleteFlightRouteHandler deleteRouteHandler  = new DeleteFlightRouteHandler();
    private final AddPilotHandler        addPilotHandler       = new AddPilotHandler();
    private final ListPilotRosterHandler listPilotsHandler     = new ListPilotRosterHandler();
    private final DeactivatePilotHandler deactivatePilotHandler = new DeactivatePilotHandler();

    private final eapli.exemplo.tcpserver.handlers.CreateFlightPlanHandler createFlightPlanHandler = new eapli.exemplo.tcpserver.handlers.CreateFlightPlanHandler();
    private final eapli.exemplo.tcpserver.handlers.CreateFlightPlanFromFileHandler createFlightPlanFromFileHandler = new eapli.exemplo.tcpserver.handlers.CreateFlightPlanFromFileHandler();
    private final InsertWeatherDataHandler insertWeatherDataHandler = new InsertWeatherDataHandler();
    private final ValidateFlightPlanHandler validateFlightPlanHandler = new ValidateFlightPlanHandler();
    
    private final ListAirControlAreasHandler listAirControlAreasHandler = new ListAirControlAreasHandler();
    private final ConsultWeatherHandler consultWeatherHandler = new ConsultWeatherHandler();
    private final ListFlightPlansHandler listFlightPlansHandler = new ListFlightPlansHandler();

    /**
     * Dispatches the request to the correct handler.
     *
     * @param request the parsed incoming request (never {@code null})
     * @return the response to send back to the client
     */
    public TcpResponse dispatch(final TcpRequest request) {
        final String action = request.action() == null ? "" : request.action().toUpperCase();

        return switch (action) {
            // ── Session ──────────────────────────────────────────────────────
            case "LOGIN"          -> loginHandler.handle(request);
            case "LOGOUT"         -> logoutHandler.handle(request);

            // ── Air Transport Company Collaborator (US78 / #148) ─────────────
            case "ADD_AIRCRAFT"   -> addAircraftHandler.handle(request);
            case "LIST_FLEET"     -> listFleetHandler.handle(request);
            case "RETIRE_AIRCRAFT"-> retireAircraftHandler.handle(request);
            case "CREATE_ROUTE"   -> createRouteHandler.handle(request);
            case "DELETE_ROUTES"  -> deleteRouteHandler.handle(request);
            case "ADD_PILOT"      -> addPilotHandler.handle(request);
            case "LIST_PILOTS"    -> listPilotsHandler.handle(request);
            case "REMOVE_PILOT"   -> deactivatePilotHandler.handle(request);

            // ── Pilot (US86) ────────────
            case "CREATE_FLIGHT_PLAN"      -> createFlightPlanHandler.handle(request);
            case "CREATE_FLIGHT_PLAN_FILE" -> createFlightPlanFromFileHandler.handle(request);
            case "INSERT_WEATHER"          -> insertWeatherDataHandler.handle(request);
            case "VALIDATE_FLIGHT_PLAN"    -> validateFlightPlanHandler.handle(request);
            case "LIST_AIR_CONTROL_AREAS"  -> listAirControlAreasHandler.handle(request);
            case "CONSULT_WEATHER"         -> consultWeatherHandler.handle(request);
            case "LIST_FLIGHT_PLANS"       -> listFlightPlansHandler.handle(request);

            default -> TcpResponse.error("Unknown action: " + request.action());
        };
    }
}
