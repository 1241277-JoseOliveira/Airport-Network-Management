package eapli.exemplo.tcpclient.ui;

import eapli.exemplo.tcpclient.session.TcpClientSession;
import eapli.exemplo.tcpserver.protocol.TcpResponse;

import java.util.Scanner;

/**
 * Main menu for the Air Transport Company Collaborator remote client.
 *
 * <p>Presents numbered options and dispatches to stub handlers. Each stub
 * will be replaced by a real handler in subtask #148 once the corresponding
 * server-side handlers are wired in {@code MessageDispatcher}.</p>
 *
 * <p>Returns when the user chooses "Logout" or the connection drops.</p>
 */
public class AtccMainMenuUI {

    private static final String SEPARATOR = "=============================================";

    // ── menu option constants ─────────────────────────────────────────────────
    private static final int OPT_LIST_AIRCRAFT   = 1;
    private static final int OPT_LIST_ROUTES     = 2;
    private static final int OPT_LIST_PILOTS     = 3;
    private static final int OPT_LOGOUT          = 0;

    private final TcpClientSession session;
    private final Scanner scanner;

    public AtccMainMenuUI(final TcpClientSession session) {
        this.session = session;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Runs the menu loop. Returns when the user logs out.
     */
    public void mainLoop() {
        boolean running = true;
        while (running && session.isAuthenticated()) {
            printMenu();
            final int choice = readChoice();

            running = switch (choice) {
                case OPT_LIST_AIRCRAFT -> { listAircraft(); yield true; }
                case OPT_LIST_ROUTES   -> { listRoutes();   yield true; }
                case OPT_LIST_PILOTS   -> { listPilots();   yield true; }
                case OPT_LOGOUT        -> { performLogout(); yield false; }
                default                -> { System.out.println("Invalid option. Please try again."); yield true; }
            };
        }
    }

    // ── private UI methods ────────────────────────────────────────────────────

    private void printMenu() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("  Air Transport Company — Main Menu");
        System.out.println("  Logged in as: " + extractUsername());
        System.out.println(SEPARATOR);
        System.out.println("  " + OPT_LIST_AIRCRAFT + ". List Aircraft");
        System.out.println("  " + OPT_LIST_ROUTES   + ". List Flight Routes");
        System.out.println("  " + OPT_LIST_PILOTS   + ". List Pilots");
        System.out.println("  " + OPT_LOGOUT        + ". Logout");
        System.out.println(SEPARATOR);
        System.out.print("Option: ");
    }

    private int readChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (final NumberFormatException e) {
            return -1;
        }
    }

    // ── stubs — will be replaced in subtask #148 ──────────────────────────────

    private void listAircraft() {
        System.out.println("\n[STUB] LIST_AIRCRAFT — will be implemented in subtask #148.");
    }

    private void listRoutes() {
        System.out.println("\n[STUB] LIST_ROUTES — will be implemented in subtask #148.");
    }

    private void listPilots() {
        System.out.println("\n[STUB] LIST_PILOTS — will be implemented in subtask #148.");
    }

    private void performLogout() {
        System.out.println("\nLogging out…");
        final TcpResponse response = session.logout();
        System.out.println("[" + response.status() + "] " + response.message());
    }

    private String extractUsername() {
        // The token is a UUID and does not embed the username, so we show a
        // placeholder. The real username can be stored in TcpClientSession
        // when the LoginUI sets it — that enhancement belongs to #148.
        return "(authenticated)";
    }
}
