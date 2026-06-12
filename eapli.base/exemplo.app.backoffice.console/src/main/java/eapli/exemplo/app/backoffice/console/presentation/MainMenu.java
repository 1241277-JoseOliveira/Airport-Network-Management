/*
 * Copyright (c) 2013-2024 the original author or authors.
 *
 * MIT License
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package eapli.exemplo.app.backoffice.console.presentation;

import eapli.exemplo.Application;
import eapli.exemplo.app.backoffice.console.presentation.aircraft.*;
import eapli.exemplo.app.backoffice.console.presentation.airport.AddAirportAction;
import eapli.exemplo.app.backoffice.console.presentation.aircontrolarea.RegisterAirControlAreaUI;
import eapli.exemplo.app.backoffice.console.presentation.aircontrolarea.GenerateSimulationReportUI;
import eapli.exemplo.app.backoffice.console.presentation.collaborator.AddCollaboratorUI;
import eapli.exemplo.app.backoffice.console.presentation.collaborator.DisableCustomerCollaboratorUI;
import eapli.exemplo.app.backoffice.console.presentation.collaborator.EditCustomerCollaboratorAction;
import eapli.exemplo.app.backoffice.console.presentation.collaborator.ListCustomerCollaboratorsAction;
import eapli.exemplo.app.backoffice.console.presentation.company.ListCompanyFleetUI;
import eapli.exemplo.app.backoffice.console.presentation.company.RegisterAirTransportCompanyUI;
// import eapli.exemplo.app.backoffice.console.presentation.flightplan.CreateFlightRouteUI;
import eapli.exemplo.app.backoffice.console.presentation.flightplan.CreateFlightRouteUI;
import eapli.exemplo.app.backoffice.console.presentation.flightplan.DeleteFlightRouteUI;
import eapli.exemplo.app.backoffice.console.presentation.flightplan.CreateFlightPlanUI;
import eapli.exemplo.app.backoffice.console.presentation.flightplan.ImportFlightPlanUI;
import eapli.exemplo.app.backoffice.console.presentation.authz.AddUserUI;
import eapli.exemplo.app.backoffice.console.presentation.authz.DeactivateUserAction;
import eapli.exemplo.app.backoffice.console.presentation.authz.ActivateUserAction;
import eapli.exemplo.app.backoffice.console.presentation.authz.ListBackofficeUsersAction;
import eapli.exemplo.app.backoffice.console.presentation.flightplan.InsertFlightWeatherDataUI;
import eapli.exemplo.app.backoffice.console.presentation.utente.AcceptRefuseSignupRequestAction;
import eapli.exemplo.app.backoffice.console.presentation.weather.ConsultWeatherDataUI;
import eapli.exemplo.app.backoffice.console.presentation.weather.ImportBulkWeatherDataAction;
import eapli.exemplo.app.backoffice.console.presentation.weather.RegisterWeatherDataAction;
import eapli.exemplo.app.common.console.presentation.authz.MyUserMenu;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.actions.Actions;
import eapli.framework.actions.menu.Menu;
import eapli.framework.actions.menu.MenuItem;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.ExitWithMessageAction;
import eapli.framework.presentation.console.ShowMessageAction;
import eapli.framework.presentation.console.menu.HorizontalMenuRenderer;
import eapli.framework.presentation.console.menu.MenuItemRenderer;
import eapli.framework.presentation.console.menu.MenuRenderer;
import eapli.framework.presentation.console.menu.VerticalMenuRenderer;

/**
 * TODO split this class in more specialized classes for each menu
 *
 * @author Paulo Gandra Sousa
 */
public class MainMenu extends AbstractUI {

    private static final String RETURN_LABEL = "Return ";

    private static final int EXIT_OPTION = 0;

    // USERS
    private static final int ADD_USER_OPTION = 1;
    private static final int LIST_USERS_OPTION = 2;
    private static final int DEACTIVATE_USER_OPTION = 3;
    private static final int ACTIVATE_USER_OPTION = 4;
    private static final int ACCEPT_REFUSE_SIGNUP_REQUEST_OPTION = 5;

    // SETTINGS
    private static final int SET_KITCHEN_ALERT_LIMIT_OPTION = 1;

    // MAIN MENU
    private static final int MY_USER_OPTION = 1;
    private static final int USERS_OPTION = 2;
    private static final int SETTINGS_OPTION = 4;
    private static final int COMPANY_OPTION = 5;
    private static final int AIRCRAFT_OPTION = 6;
    private static final int FLEET_OPTION = 11;
    private static final int FLIGHT_PLAN_OPTION = 7;
    private static final int COLLABORATOR_OPTION = 8;
    private static final int AIR_CONTROL_AREA_OPTION = 9;
    private static final int WEATHER_OPTION = 10;

    private static final String SEPARATOR_LABEL = "--------------";

    private final AuthorizationService authz = AuthzRegistry.authorizationService();

    private static final int AIRPORT_OPTION = 3;

    @Override
    public boolean show() {
        drawFormTitle();
        return doShow();
    }

    /**
     * @return true if the user selected the exit option
     */
    @Override
    public boolean doShow() {
        final var menu = buildMainMenu();
        final MenuRenderer renderer;
        if (Application.settings().isMenuLayoutHorizontal()) {
            renderer = new HorizontalMenuRenderer(menu, MenuItemRenderer.DEFAULT);
        } else {
            renderer = new VerticalMenuRenderer(menu, MenuItemRenderer.DEFAULT);
        }
        return renderer.render();
    }

    @Override
    public String headline() {

        return authz.session().map(s -> "AlSafe Backoffice [ @" + s.authenticatedUser().identity() + " ]")
                .orElse("AlSafe Backoffice [ ==Anonymous== ]");
    }

    private Menu buildMainMenu() {
        final var mainMenu = new Menu();

        final Menu myUserMenu = new MyUserMenu();
        mainMenu.addSubMenu(MY_USER_OPTION, myUserMenu);

        if (!Application.settings().isMenuLayoutHorizontal()) {
            mainMenu.addItem(MenuItem.separator(SEPARATOR_LABEL));
        }

        if (authz.isAuthenticatedUserAuthorizedTo(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN)) {
            final var usersMenu = buildUsersMenu();
            mainMenu.addSubMenu(USERS_OPTION, usersMenu);
            final var settingsMenu = buildAdminSettingsMenu();
            mainMenu.addSubMenu(SETTINGS_OPTION, settingsMenu);
        }

        if (authz.isAuthenticatedUserAuthorizedTo(AlSafeRoles.BACKOFFICE_OPERATOR)) {
            final var airportMenu = buildAirportMenu();
            mainMenu.addSubMenu(AIRPORT_OPTION, airportMenu);

            final var companyMenu = buildCompanyMenu();
            mainMenu.addSubMenu(COMPANY_OPTION, companyMenu);

            final var aircraftMenu = buildAircraftModelsMenu();
            mainMenu.addSubMenu(AIRCRAFT_OPTION, aircraftMenu);

            final var collaboratorMenu = buildCollaboratorMenu();
            mainMenu.addSubMenu(COLLABORATOR_OPTION, collaboratorMenu);
        }

        if (authz.isAuthenticatedUserAuthorizedTo(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.FLIGHT_CONTROL_OPERATOR, AlSafeRoles.ADMIN)) {
            final var airControlAreaMenu = buildAirControlAreaMenu();
            mainMenu.addSubMenu(AIR_CONTROL_AREA_OPTION, airControlAreaMenu);
        }

        if (authz.isAuthenticatedUserAuthorizedTo(AlSafeRoles.WEATHER_PERSON)) {
            mainMenu.addSubMenu(WEATHER_OPTION, buildWeatherMenu());
        }

        if (authz.isAuthenticatedUserAuthorizedTo(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)) {
            final var fleetMenu = buildFleetMenu();
            mainMenu.addSubMenu(FLEET_OPTION, fleetMenu);
        }

        if (authz.isAuthenticatedUserAuthorizedTo(AlSafeRoles.PILOT)) {
            final var pilotMenu = buildPilotMenu();
            mainMenu.addSubMenu(FLIGHT_PLAN_OPTION, pilotMenu);
        }

        if (!Application.settings().isMenuLayoutHorizontal()) {
            mainMenu.addItem(MenuItem.separator(SEPARATOR_LABEL));
        }

        mainMenu.addItem(EXIT_OPTION, "Exit", new ExitWithMessageAction("Bye, Bye"));

        return mainMenu;
    }

    private Menu buildAdminSettingsMenu() {
        final var menu = new Menu("Settings >");

        menu.addItem(SET_KITCHEN_ALERT_LIMIT_OPTION, "Set kitchen alert limit",
                new ShowMessageAction("Not implemented yet"));
        menu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);

        return menu;
    }

    private Menu buildUsersMenu() {
        final var menu = new Menu("Users >");

        menu.addItem(ADD_USER_OPTION, "Add User", new AddUserUI()::show);
        menu.addItem(LIST_USERS_OPTION, "List Backoffice Users", new ListBackofficeUsersAction());
        menu.addItem(DEACTIVATE_USER_OPTION, "Deactivate User", new DeactivateUserAction());
        menu.addItem(ACTIVATE_USER_OPTION, "Activate User", new ActivateUserAction());
        menu.addItem(ACCEPT_REFUSE_SIGNUP_REQUEST_OPTION, "Accept/Refuse Signup Request",
                new AcceptRefuseSignupRequestAction());
        menu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);

        return menu;
    }

    private Menu buildAirportMenu() {
        final var menu = new Menu("Aeroportos >");
        // Aqui invocamos a Action que criaste
        menu.addItem(1, "Registar Aeroporto", new AddAirportAction());
        menu.addItem(0, "Voltar", Actions.SUCCESS);
        return menu;
    }

    private Menu buildCompanyMenu() {
        final var menu = new Menu("Air Transport Companies >");
        menu.addItem(1, "Register Air Transport Company", new RegisterAirTransportCompanyUI()::show);
        menu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return menu;
    }

    private Menu buildAircraftModelsMenu() {
        final var menu = new Menu("Aircraft Models >");
        menu.addItem(1, "Register Aircraft Model", new CreateAircraftModelUI()::show);
        menu.addItem(2, "Register Aircraft Engine Model", new AddAircraftEngineModelUI()::show);
        menu.addItem(3, "Add an engine model to an Aircraft", new AddEngineModeltoAircraftUI()::show);
        menu.addItem(4, "Remove Engine Model from Aircraft Model", new RemoveEngineModelUI()::show);
        menu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return menu;
    }

    private Menu buildFleetMenu() {
        final var menu = new Menu("Company Fleet >");
        menu.addItem(1, "Add Aircraft to Fleet", new AddAircraftUI()::show);
        menu.addItem(2, "Retire Aircraft from Fleet", new RetireAircraftUI()::show);
        menu.addItem(3, "Create Flight", new CreateFlightUI()::show);
        menu.addItem(4, "List Air Company Aircraft Fleet", new ListCompanyFleetUI()::show);
        menu.addItem(5, "Add Pilot to Company (US075)", new AddPilotUI()::show);
        menu.addItem(6, "List Company Pilot Roster (US076)", new eapli.exemplo.app.backoffice.console.presentation.aircraft.ListPilotRosterUI()::show);
        menu.addItem(7, "Deactivate Pilot (US077)", new DeactivatePilotUI()::show);
        menu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return menu;
    }

    private Menu buildPilotMenu() {
        final var menu = new Menu("Flight Plans >");
        menu.addItem(1, "Create flight plan", new CreateFlightPlanUI()::show);
        menu.addItem(2, "Import Flight Plan (US81)", new ImportFlightPlanUI()::show);
        menu.addItem(3, "Insert Flight Weather Data in a Flight Plan", new InsertFlightWeatherDataUI()::show);
        menu.addItem(4, "Validate/Simulate flight plan (US085)", new eapli.exemplo.app.backoffice.console.presentation.flightplan.ValidateFlightPlanUI()::show);
        menu.addItem(5, "Consult Weather Data (US043)", new ConsultWeatherDataUI()::show);
        menu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return menu;
    }

    private Menu buildCollaboratorMenu() {
        final var menu = new Menu("Collaborators >");
        menu.addItem(1, "Register Customer's Collaborator", new AddCollaboratorUI()::show);
        menu.addItem(2, "List Customer's Collaborators (US062)", new ListCustomerCollaboratorsAction());
        menu.addItem(3, "Edit Customer's Collaborator (US063)", new EditCustomerCollaboratorAction());
        menu.addItem(4, "Disable Customer's Collaborator", new DisableCustomerCollaboratorUI()::show);
        menu.addItem(5, "Create Flight Route", new CreateFlightRouteUI()::show);
        menu.addItem(6, "Delete Flight Route", new DeleteFlightRouteUI()::show);
        menu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return menu;
    }

    private Menu buildAirControlAreaMenu() {
        final var menu = new Menu("Air Control Areas >");
        menu.addItem(1, "Registar Air Control Area (US050)", new RegisterAirControlAreaUI()::show);
        menu.addItem(2, "Generate Simulation Report (US111)", new GenerateSimulationReportUI()::show);
        menu.addItem(3, "Generate Monthly Statistics Report (US112)", new eapli.exemplo.app.backoffice.console.presentation.report.GenerateMonthlyReportAction());
        menu.addItem(4, "Consult Weather Data (US043)", new ConsultWeatherDataUI()::show);
        menu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return menu;
    }

    private Menu buildWeatherMenu() {
        final var menu = new Menu("Weather >");
        menu.addItem(1, "Register Weather Data (US041)", new RegisterWeatherDataAction());
        menu.addItem(2, "Import bulk weather data (US042)", new ImportBulkWeatherDataAction());
        menu.addItem(3, "Consult Weather Data (US043)", new ConsultWeatherDataUI()::show);
        menu.addItem(EXIT_OPTION, RETURN_LABEL, Actions.SUCCESS);
        return menu;
    }

}