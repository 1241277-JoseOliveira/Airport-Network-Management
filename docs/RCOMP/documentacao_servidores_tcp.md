# Arquitetura e Implementação dos Servidores TCP

Este documento descreve a implementação detalhada dos servidores TCP desenvolvidos para a aplicação de Backoffice. A abordagem assenta em conceitos de concorrência, protocolos de comunicação estruturados, e um sistema forte de roteamento de comandos.

## 1. Abordagem Arquitetural Escolhida

A implementação baseia-se num **Servidor TCP Embutido (Embedded TCP Server)** que gere ligações através do uso de `java.net.ServerSocket`. As decisões arquiteturais chave foram:

*   **Modelo Multithreading (Asynchronous Handling):** O servidor principal (Classe `TcpServer`) roda numa *daemon thread* para não bloquear a JVM. Cada cliente que se liga gera uma nova `ClientSession`, que é instanciada na sua própria `Thread`. Isto garante que múltiplos clientes (Pilotos, Controladores) podem enviar pedidos simultaneamente sem bloquear o servidor.
*   **Protocolo de Comunicação Baseado em JSON:** Em vez de fluxos de bytes puros ou strings soltas, o protocolo de rede é estruturado. Todo o tráfego é encapsulado em duas classes: `TcpRequest` (que contém o campo `action`, o `token` de sessão e o `payload` dinâmico) e `TcpResponse` (com `code` de sucesso/erro, `message` e a resposta da aplicação no `data`). O transporte faz o parse em tempo real usando *BufferedReader* e *PrintWriter*.

## 2. Gestão de Sessões, Logins e Handlers

O sistema adota o padrão de desenho **Command** integrado com um **Dispatcher**:

*   **Autenticação e Login (`LoginHandler`):** Quando a ação `"LOGIN"` chega, o `LoginHandler` consulta a Base de Dados ou o serviço de Autenticação para validar as credenciais. Se for bem-sucedido, gera um **Token Aleatório UUID**, que é registado no `SessionManager` (Singleton em Memória). Todos os pedidos subsequentes exigem o envio deste Token, impedindo acessos não autorizados.
*   **Roteamento via `MessageDispatcher`:** Este é o coração do sistema. Ele lê a `action` do pedido JSON e mapeia-a para o respetivo Handler. Se receber `"LIST_FLEET"`, invoca o `ListFleetHandler.handle()`. Se receber `"CREATE_FLIGHT_PLAN"`, direciona para o `CreateFlightPlanHandler.handle()`.
*   **LogOut Graceful (`LogoutHandler`):** Ao receber um `"LOGOUT"`, o token é invalidado do `SessionManager` e a variável `shouldDisconnect` fecha o `Socket` pacificamente de imediato sem rebentar a aplicação.

## 3. Decisões de Negócio (Business Rules)

*   **Acesso por Papéis (Roles):** O dispatcher não confia apenas no token. A nível interno do sistema, foi decidido isolar as operações com base no utilizador (`ATCC` e `PILOT`). O `SessionManager` memoriza qual o *Role* daquele token, garantindo que um Piloto não possa executar a ação `"RETIRE_AIRCRAFT"` ou `"ADD_PILOT"`.
*   **Auditoria Contínua (UDP Logging):** Uma decisão técnica forte foi a inclusão de um Logger passivo via protocolo UDP (`UdpLogger.log()`). Ele relata de forma instantânea (e sem peso extra no servidor) quando uma sessão termina repentinamente ou eventos críticos decorrem.
*   **Consolas CLI Distintas:** Decidiu-se separar o software "Cliente" fisicamente em várias consolas (projetos Maven) de acordo com o ator que o opera:
    1.  `app.tcp.client.console` (Para o Gestor de Frotas / Companhia Aérea - ATCC)
    2.  `app.tcp.pilot.console` (Para os Pilotos gerirem voos)
    3.  `app.tcp.weatherperson.console` (Para as condições meteorológicas)

---

## Dúvidas colocadas com o Cliente

Dear Client,

Regarding the implementation of US078 (Air Transport Company Collaborator remote access), we would like to clarify the following requirement:

Does the TCP server need to support multiple simultaneous client connections, or is it acceptable for only one client to be connected at a time?

Thank you in advance for your clarification.

Dear Pereira,

In real life it would need to support multiple client connections, but that requirement is connected to what you have actually learnt to do in RCOMP. Please ask your RCOMP teacher.

Best regards,
Angelo Martins


