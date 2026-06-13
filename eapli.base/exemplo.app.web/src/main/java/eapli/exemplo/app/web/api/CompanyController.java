package eapli.exemplo.app.web.api;

import eapli.exemplo.app.web.support.EntityMappers;
import eapli.exemplo.app.web.support.WebApiRunner;
import eapli.exemplo.collaboratormanagement.application.AddCollaboratorController;
import eapli.exemplo.collaboratormanagement.application.DisableCustomerCollaboratorController;
import eapli.exemplo.collaboratormanagement.application.EditCustomerCollaboratorController;
import eapli.exemplo.collaboratormanagement.application.ListCustomerCollaboratorsController;
import eapli.exemplo.collaboratormanagement.domain.CustomerType;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.exemplo.companymanagement.application.RegisterAirTransportCompanyController;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final WebApiRunner runner;

    public CompanyController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @GetMapping
    public List<Map<String, Object>> list(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                PersistenceContext.repositories().companies().findAll(), EntityMappers::company));
    }

    @PostMapping
    public Map<String, Object> register(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.company(
                new RegisterAirTransportCompanyController().registerCompany(
                        body.get("designation"), body.get("iata"), body.get("icao"))));
    }
}

@RestController
@RequestMapping("/api/collaborators")
class CollaboratorController {

    private final WebApiRunner runner;

    CollaboratorController(final WebApiRunner runner) {
        this.runner = runner;
    }

    @GetMapping("/customers")
    public List<Map<String, Object>> customers(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new ListCustomerCollaboratorsController().customers(), EntityMappers::customer));
    }

    @GetMapping
    public List<Map<String, Object>> listByCustomer(
            @RequestParam("customerId") final String customerId,
            final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new ListCustomerCollaboratorsController().collaboratorsOfCustomer(new CustomerDTO(customerId)),
                EntityMappers::collaborator));
    }

    @GetMapping("/employers/companies")
    public List<Map<String, Object>> companyEmployers(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new AddCollaboratorController().getAirTransportCompanies(),
                c -> Map.of("id", c.referenceId)));
    }

    @GetMapping("/employers/areas")
    public List<Map<String, Object>> areaEmployers(final HttpServletRequest request) {
        return runner.run(request, () -> EntityMappers.mapAll(
                new AddCollaboratorController().getAirControlAreas(),
                c -> Map.of("id", c.referenceId)));
    }

    @PostMapping
    public Map<String, Object> add(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final var c = new AddCollaboratorController().addCollaborator(
                    body.get("username"), body.get("password"), body.get("firstName"), body.get("lastName"),
                    body.get("email"), body.get("phoneNumber"), body.get("employerId"),
                    CustomerType.valueOf(body.get("customerType").toUpperCase()),
                    body.get("positionTitle"), LocalDate.parse(body.get("clearanceDate")));
            return Map.of("username", c.systemUsername(), "employer", c.customerReferenceId());
        });
    }

    @PostMapping("/edit")
    public Map<String, Object> edit(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            final var c = new EditCustomerCollaboratorController().editCollaboratorContact(
                    new CustomerDTO(body.get("customerId")), body.get("username"),
                    body.get("email"), body.get("phoneNumber"));
            return Map.of("username", c.systemUsername(), "email", c.email().toString());
        });
    }

    @PostMapping("/disable")
    public Map<String, Object> disable(@RequestBody final Map<String, String> body, final HttpServletRequest request) {
        return runner.run(request, () -> {
            Long id = null;
            for (final var c : PersistenceContext.repositories().collaborators().findAll()) {
                if (c.systemUsername().equals(body.get("username"))
                        && c.customerReferenceId().equals(body.get("customerId"))) {
                    id = c.identity();
                    break;
                }
            }
            if (id == null) {
                throw new IllegalArgumentException("Collaborator not found");
            }
            final var result = new DisableCustomerCollaboratorController().DisableCollaborator(id, body.get("customerId"));
            return Map.of("message", result.getKey(), "success", result.getValue());
        });
    }
}
