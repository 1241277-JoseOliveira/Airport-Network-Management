# Análise Técnica de Código: US30, US56 e US60

Este documento fornece uma explicação detalhada, linha a linha, do código que implementa as funcionalidades solicitadas, seguindo os padrões do framework EAPLI.

---

## US30 - Authentication and Authorization

A US30 não possui um "ficheiro único", mas sim uma integração transversal. Abaixo explicamos como ela é aplicada nos controladores.

### Exemplo de Aplicação (em qualquer Controller)
```java
// L1: Injeção do serviço de autorização
private final AuthorizationService authz;

// L2: Inicialização via Registry (Padrão EAPLI)
this.authz = AuthzRegistry.authorizationService();

// L3: Verificação de permissões no método de negócio
authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);
```
- **L1:** Define uma dependência para o serviço que gere permissões.
- **L2:** O `AuthzRegistry` é uma "Factory" que fornece a instância correta do serviço configurado para o projeto.
- **L3:** O método `ensureAuthenticatedUserHasAnyOf` verifica se o utilizador logado tem pelo menos um dos papéis (Roles) indicados. Se não tiver, lança uma `UnauthorizedException`, interrompendo o fluxo imediatamente por segurança.

---

## US56 - Register Engine Model

### 1. AddAircraftEngineModelController.java
Este controlador gere o fluxo de criação de um modelo de motor.

```java
@UseCaseController // L1: Marca a classe como um controlador de caso de uso (DDD Application Layer)
public class AddAircraftEngineModelController {

    private final AuthorizationService authz; // L2: Serviço para segurança (US30)
    private final AircraftEngineModelRepository repository; // L3: Repositório para persistência

    public AddAircraftEngineModelController() {
        this.authz = AuthzRegistry.authorizationService(); // L4: Obtém serviço de auth
        this.repository = PersistenceContext.repositories().aircraftEngineModels(); // L5: Obtém repositório via PersistenceContext
    }

    public AircraftEngineModel addAircraftEngineModel(String modelName, String manufacturer, 
                                                      EngineType type, double power, 
                                                      EngineFuelType fuelType, double efficiency) {
        
        // L6: Verifica se o utilizador tem permissão (Backoffice Operator)
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);

        // L7: Regra de Negócio: Procura se já existe a combinação Nome + Fabricante
        Iterable<AircraftEngineModel> existing = repository.findByNameAndManufacturer(modelName, manufacturer);
        if (existing.iterator().hasNext()) {
            throw new IllegalArgumentException("An aircraft engine model with the same name and manufacturer already exists.");
        }

        // L8: Instanciação da Entidade usando Objetos de Valor (Value Objects) para validação forte
        AircraftEngineModel engineModel = new AircraftEngineModel(
                new EngineModelName(modelName),
                new Manufacturer(manufacturer),
                type,
                new Power(power),
                fuelType,
                new Efficiency(efficiency)
        );

        // L9: Persistência no repositório
        return repository.save(engineModel);
    }
}
```

### 2. AircraftEngineModel.java (Domínio)
```java
@Entity // L1: Define como uma entidade JPA
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"modelName", "manufacturerName"})}) // L2: Garante unicidade na BD
public class AircraftEngineModel implements AggregateRoot<Long> {

    @Id // L3: Identificador técnico da base de dados
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded // L4: Objeto de Valor (Value Object) incorporado
    private EngineModelName modelName;

    @Embedded // L5: Objeto de Valor para o fabricante
    private Manufacturer manufacturer;

    @Enumerated(EnumType.STRING) // L6: Enumeração (ex: Jato, Hélice) guardada como String
    private EngineType type;

    // ... Outros campos (Power, Efficiency) também como Value Objects ...

    public AircraftEngineModel(EngineModelName modelName, Manufacturer manufacturer, ...) {
        // L7: Invariante: Nenhum campo pode ser nulo na criação
        if (modelName == null || manufacturer == null || ...) {
            throw new IllegalArgumentException("Parameters cannot be null.");
        }
        this.modelName = modelName;
        this.manufacturer = manufacturer;
        // ...
    }
}
```

---

## US60 - Register Air Transport Company

### 1. RegisterAirTransportCompanyController.java
```java
public AirTransportCompany registerCompany(final String designation, final String iata, final String icao) {
    // L1: Segurança US30
    authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.BACKOFFICE_OPERATOR, AlSafeRoles.POWER_USER);
    
    // L2: Criação de Value Objects (Validam formato internamente)
    final IataCode iataCode = new IataCode(iata);
    final IcaoCode icaoCode = new IcaoCode(icao);
    
    // L3: Verificação de Unicidade do Identificador Principal (IATA)
    if (repo.containsOfIdentity(iataCode)) {
        throw new IllegalArgumentException("IATA code already exists.");
    }
    
    // L4: Verificação de Unicidade do ICAO (Percorre a coleção)
    for (AirTransportCompany existing : repo.findAll()) {
        if (existing.icaoCode().equals(icaoCode)) {
            throw new IllegalArgumentException("ICAO code already exists.");
        }
    }
    
    // L5: Criação e Gravação
    final AirTransportCompany newCompany = new AirTransportCompany(iataCode, icaoCode, designation);
    return repo.save(newCompany);
}
```

### 2. AirTransportCompany.java (Domínio)
```java
@Entity
public class AirTransportCompany implements AggregateRoot<IataCode> { // L1: O ID é o próprio IataCode

    @EmbeddedId // L2: O IataCode é a Primary Key na base de dados
    private IataCode iataCode;

    @Embedded
    @AttributeOverride(name = "code", column = @Column(name = "icao_code", unique = true)) // L3: ICAO marcado como único na BD
    private IcaoCode icaoCode;

    @Column(nullable = false)
    private String designation; // L4: Nome da companhia

    public AirTransportCompany(final IataCode iataCode, final IcaoCode icaoCode, final String designation) {
        // L5: Validações de pré-condição (Framework EAPLI)
        Preconditions.nonNull(iataCode);
        Preconditions.nonEmpty(designation);
        
        this.iataCode = iataCode;
        this.icaoCode = icaoCode;
        this.designation = designation;
    }
    
    @Override
    public IataCode identity() {
        return this.iataCode; // L6: Define a identidade para o AggregateRoot
    }
}
```

---

## Processo de Bootstrap (US56 e US60)

O framework EAPLI permite o pré-carregamento de dados através de classes de Bootstrap. Isto é fundamental para garantir que o sistema tenha dados iniciais consistentes.

### 1. EngineModelBootstrapper.java (US56)
Este ficheiro utiliza o controlador da US56 para inserir dados automaticamente no arranque.
```java
// L1: Chamada ao controlador dentro do bootstrapper
final AddAircraftEngineModelController controller = new AddAircraftEngineModelController();
controller.addAircraftEngineModel("CFM56", "CFM International", EngineType.TURBOFAN, 27000, EngineFuelType.JET_A1, 0.35);
```
- **L1:** O bootstrapper não acede diretamente ao repositório; ele utiliza o **Controller**. Isto garante que todas as regras de negócio e validações (incluindo a US30 se o bootstrapper estiver num contexto autenticado de sistema) sejam aplicadas uniformemente.

### 2. AirTransportCompanyBootstrapper.java (US60)
```java
// L1: Registo de companhia via controller
final RegisterAirTransportCompanyController controller = new RegisterAirTransportCompanyController();
controller.registerCompany("TAP Air Portugal", "TP", "TAP");
```
- **L1:** Semelhante à US56, o processo de bootstrap automatiza o que um operador faria manualmente na UI, permitindo testes rápidos e ambientes de demonstração prontos a usar.

---
**Notas Finais:**
- O código segue o princípio de **Always Valid Domain Model**, onde os objetos de valor e as entidades não permitem estados inválidos.
- A **US30** é garantida pelo uso do `AuthorizationService` no início de cada método de aplicação.
- A persistência é abstrata, permitindo trocar entre bases de dados (H2, JPA, In-Memory) sem alterar a lógica de negócio.
