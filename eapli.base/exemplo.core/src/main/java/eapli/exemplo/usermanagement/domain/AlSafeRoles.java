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
package eapli.exemplo.usermanagement.domain;

import eapli.framework.infrastructure.authz.domain.model.Role;

/**
 * Defines the roles available in the AlSafe air traffic control system.
 *
 * @author AlSafe Team
 */
public final class AlSafeRoles {

	/**
	 * System Administrator
	 */
	public static final Role ADMIN = Role.valueOf("ADMIN");

	/**
	 * Back-office Operator
	 */
	public static final Role BACKOFFICE_OPERATOR = Role.valueOf("BACKOFFICE_OPERATOR");

	/**
	 * Air Transport Company Collaborator
	 */
	public static final Role AIR_TRANSPORT_COMPANY_COLLABORATOR = Role.valueOf("AIR_TRANSPORT_COMPANY_COLLABORATOR");

	/**
	 * Pilot
	 */
	public static final Role PILOT = Role.valueOf("PILOT");

	/**
	 * Flight Control Operator
	 */
	public static final Role FLIGHT_CONTROL_OPERATOR = Role.valueOf("FLIGHT_CONTROL_OPERATOR");

	/**
	 * Weather Person
	 */
	public static final Role WEATHER_PERSON = Role.valueOf("WEATHER_PERSON");

	/**
	 * Registered end-user (Utente) - used by the signup flow.
	 */
	public static final Role UTENTE = Role.valueOf("UTENTE");

	/**
	 * Internal power user role used for bootstrapping operations.
	 */
	public static final Role POWER_USER = Role.valueOf("POWER_USER");

	private AlSafeRoles() {
		// ensure utility class
	}

	/**
	 * Get available role types for adding new users.
	 *
	 * @return an array of all assignable roles
	 */
	public static Role[] nonUserValues() {
		return new Role[] {
				ADMIN,
				BACKOFFICE_OPERATOR,
				AIR_TRANSPORT_COMPANY_COLLABORATOR,
				PILOT,
				FLIGHT_CONTROL_OPERATOR,
				WEATHER_PERSON
		};
	}

    public static final Role CUSTOMER_COLLABORATOR = Role.valueOf("CUSTOMER_COLLABORATOR");
}
