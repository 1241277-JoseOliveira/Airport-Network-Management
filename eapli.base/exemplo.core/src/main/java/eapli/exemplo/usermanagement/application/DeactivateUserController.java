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
package eapli.exemplo.usermanagement.application;

import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.time.util.CurrentTimeCalendars;

/**
 *
 * @author Fernando
 */
@UseCaseController
public class DeactivateUserController {

    private final AuthorizationService authz;
    private final UserRepository userRepository;

    public DeactivateUserController() {
        this.authz = AuthzRegistry.authorizationService();
        this.userRepository = PersistenceContext.repositories().users();
    }

    public DeactivateUserController(final AuthorizationService authz, final UserRepository userRepository) {
        this.authz = authz;
        this.userRepository = userRepository;
    }

    public Iterable<SystemUser> activeUsers() {
        // Segurança Primeiro: Primeira instrução garante acesso apenas a Administradores (e Power Users)
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);

        // Retorna a lista de utilizadores filtrada a partir do repositório
        return userRepository.findByActive(true);
    }

    public SystemUser deactivateUser(final SystemUser user) {
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.POWER_USER, AlSafeRoles.ADMIN);

        // Lógica de Negócio Rica: O agregado SystemUser possui os métodos de negócio deactivate(),
        // garantindo a consistência interna (ex. regista data e motivo). 
        // Não utilizamos métodos setStatus() para evitar um modelo anémico.
        user.deactivate(CurrentTimeCalendars.now());

        // Regra 'One Use Case = One Aggregate':
        // Apenas o estado de um único Agregado selecionado é modificado e persistido na transação
        return userRepository.save(user);
    }
}
