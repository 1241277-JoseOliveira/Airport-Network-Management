# Decisões Arquiteturais e Implementação do Servidor TCP (US078)

A implementação do servidor TCP (`eapli.exemplo.tcpserver`) e dos seus handlers levantou alguns desafios arquiteturais específicos devidos à forma como o *framework* base do EAPLI faz a gestão de sessões. Abaixo encontra-se o registo e justificação das decisões extra tomadas durante a implementação.

## 1. O Problema do `AuthzRegistry.session()` no contexto Multithread TCP

No EAPLI, a sessão do utilizador autenticado é normalmente gerida globalmente (via `ThreadLocal` ou mecanismo global no `AuthzRegistry`). Quando a aplicação base corre num contexto monolítico onde apenas um utilizador está ativo localmente por processo, os métodos da camada de aplicação confiam cegamente em `authz.session()` para:
1. Validar papéis (Roles) com `ensureAuthenticatedUserHasAnyOf(...)`.
2. Inferir a identidade do utilizador (ex: derivar a que empresa pertence o utilizador autenticado).

**O Conflito:**
O nosso servidor TCP foi implementado como uma *daemon thread* na `ExemploBackoffice` principal, criando threads/workers separados para servir clientes remotos (`ClientSession`). O processo de *Login* feito via TCP gera e guarda um *Token JWT-like UUID* num `SessionManager` próprio, que existe perfeitamente separado do `ThreadLocal` EAPLI.
Como resultado, quando os TCP handlers instanciavam e invocavam os *Controllers* normais (ex: `ListPilotRosterController.listPilotRoster()`), as chamadas internas a `authz.session()` falhavam lançando `IllegalStateException("No authenticated session found.")` porque a *thread* do pedido TCP não tinha uma sessão EAPLI nativa injetada.

## 2. A Solução Implementada: Overloads `*ForUser(...)`

Em vez de tentar hackear ou simular as sessões locais da framework EAPLI dentro do multithreading TCP (o que levaria a *race conditions* ou código muito acoplado e inseguro), decidimos **isolar a lógica core do caso de uso** e contornar a dependência da sessão.

Para os três controladores afetados (`ListPilotRosterController`, `AddAircraftController`, e `AddPilotController`):
1. **Refatoração da Lógica Core:** A lógica base de negócio e validações foi extraída para novos métodos públicos que recebem explicitamente o `username` como parâmetro (ex: `listPilotRosterForUser(username)`).
2. **Remoção das barreiras baseadas em sessão EAPLI nos overloads:** Nestes métodos refatorados, removemos/bypasseamos as chamadas a `authz.ensureAuthenticatedUserHasAnyOf(...)` e `authz.session().map(...)`.
3. **Preservação de Retrocompatibilidade:** Os métodos originais (usados pela UI local de consola) foram mantidos. Eles continuam a fazer a validação global de `authz` e depois delegam a execução no novo método parametrizado, preservando DRY (*Don't Repeat Yourself*).

**Exemplo Prático (`AddPilotController`):**
```java
// Método antigo, mantido para a Consola UI do Backoffice local
public Pilot addPilot(...) {
    authz.ensureAuthenticatedUserHasAnyOf(...); // Depende da sessão EAPLI local
    return addPilotForUser(username_da_sessao, ...);
}

// Novo método, usado pelo TCP Handler
public Pilot addPilotForUser(username_explicit_do_SessionManager, ...) {
    // Lógica core agnóstica de sessão
}
```

## 3. Segurança Deslocada para o `Handler`

Com os métodos de negócio a ficarem agnósticos face à autenticação por injeção EAPLI, a responsabilidade de garantir as permissões não foi perdida, foi sim **movida para o limite (boundary) do protocolo**.

Agora, é o Handler do TCP (ex: `AddPilotHandler.java`) que verifica os tokens de autenticação logo no início do pedido antes de invocar o método `*ForUser`:

```java
final var maybeSession = SessionManager.getInstance().validate(request.token());
if (maybeSession.isEmpty() || !REQUIRED_ROLE.equals(maybeSession.get().role())) {
    return TcpResponse.unauthorized();
}
// Pode delegar seguro
```
Isto segue rigorosamente os princípios *Defense-in-depth* e DDD (Domain-Driven Design), mantendo as verificações de acesso estritamente vinculadas à porta de entrada (a interface TCP) sem poluir ou limitar as regras de negócio puras (no caso dos *Application Services/Controllers*).

## 4. Parsing e Passagem de JSON

Foi deliberadamente evitado que os *Controllers* tocassem em DTOs TCP, objectos JSON ou classes ligadas a Sockets.
* A interface do cliente (`AtccMainMenuUI`) gera os pedidos JSON brutos;
* A socket (`ClientSession`) lê as Strings de rede;
* O Dispatcher e Handler efetuam parsing rigoroso com `ObjectMapper` da biblioteca Jackson.
* Apenas tipos de dados simples e primitivos, ou objetos de domínio que o *Handler* vai buscar aos repositórios explicitamente através do `PersistenceContext`, são passados ao *Controller*. 

Este forte isolamento garante que no futuro, qualquer alteração ao protocolo da rede, formato de pacotes ou interface de menu não cause impacto algum no `eapli.exemplo.core`.

## 5. Extensibilidade Prevista

A estrutura criada é totalmente modular:
* O `MessageDispatcher` base tem o formato `switch (action)` que permite a inclusão rápida de rotas. Já foram deixados os marcadores para o **Weather Person (US44)** e **Pilot (US86)**.
* O componente genérico `TcpClientConnection` é agnóstico ao papel e serve diretamente para qualquer app de cliente consola extra a adicionar futuramente no mesmo porto de acesso (ex: `exemplo.app.tcp.weather` ou equivalente).
