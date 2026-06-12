package eapli.exemplo.flightmanagement.application;

import eapli.exemplo.flightmanagement.application.SimulationReportData.FlightStatusDTO;
import eapli.exemplo.flightmanagement.application.SimulationReportData.ViolationEventDTO;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GenerateSimulationReportControllerTest {

    private MockedStatic<AuthzRegistry> mockedAuthzRegistry;
    private AuthorizationService mockAuthzService;

    private GenerateSimulationReportController controller;
    private File tempReportFile;
    private File tempMarkdownFile;

    @BeforeEach
    public void setUp() throws IOException {
        mockAuthzService = mock(AuthorizationService.class);
        mockedAuthzRegistry = mockStatic(AuthzRegistry.class);
        mockedAuthzRegistry.when(AuthzRegistry::authorizationService).thenReturn(mockAuthzService);

        controller = new GenerateSimulationReportController();

        // Create a temporary mock simulation report file (Portuguese layout as expected by parser)
        tempReportFile = File.createTempFile("mock_sim_report", ".txt");
        tempMarkdownFile = File.createTempFile("mock_sim_markdown", ".md");

        try (FileWriter writer = new FileWriter(tempReportFile)) {
            writer.write("=== RELATÓRIO DE SIMULAÇÃO ===\n");
            writer.write("Voos simulados: 2\n");
            writer.write("Timestep : 60.0 s\n");
            writer.write("Violações : 1\n");
            writer.write("Resultado: APROVADO COM AVISOS\n");
            writer.write("\n");
            writer.write("Voo 101 | Estado: CONCLUÍDO | Combustível restante: 2500.5 kg\n");
            writer.write("Tempo simulado: 3600.0 s\n");
            writer.write("Posição final: (41.1234°, -8.6110°) | Alt: 10000.0 m\n");
            writer.write("Passos: 60 | Distância: 850.5 km\n");
            writer.write("\n");
            writer.write("Voo 202 | Estado: ABORTADO | Combustível restante: 100.0 kg\n");
            writer.write("Tempo simulado: 1200.0 s\n");
            writer.write("Posição final: (42.0000°, -9.0000°) | Alt: 5000.0 m\n");
            writer.write("Passos: 20 | Distância: 150.0 km\n");
            writer.write("\n");
            writer.write("=== EVENTOS DE VIOLAÇÃO DE SEGURANÇA ===\n");
            writer.write("[1] T+1200.0s (passo 20) | Voos 101 e 202 | Dist: 450.5 m\n");
            writer.write("Voo 101 | Pos: (42.0000°, -9.0000°) | Alt: 5000.0 m | Vel: 250.0 m/s\n");
            writer.write("Voo 202 | Pos: (42.0010°, -9.0010°) | Alt: 5000.0 m | Vel: 200.0 m/s\n");
        }
    }

    @AfterEach
    public void tearDown() {
        if (mockedAuthzRegistry != null) {
            mockedAuthzRegistry.close();
        }
        if (tempReportFile.exists()) tempReportFile.delete();
        if (tempMarkdownFile.exists()) tempMarkdownFile.delete();
    }

    @Test
    public void testControllerInitialization() {
        assertNotNull(controller);
    }

    @Test
    public void ensureParseReportFileWorksCorrectly() throws IOException {
        SimulationReportData data = controller.parseReportFile(tempReportFile.getAbsolutePath());

        assertNotNull(data);
        assertEquals(2, data.getNumFlights());
        assertEquals(60.0, data.getTimestep());
        assertEquals(1, data.getViolationsCount());
        assertEquals("PASSED WITH WARNINGS", data.getValidationResult());

        assertEquals(2, data.getFlights().size());

        // Validate Flight 101
        FlightStatusDTO f1 = data.getFlights().get(0);
        assertEquals(101, f1.getFlightId());
        assertEquals("COMPLETED", f1.getStatus());
        assertEquals(2500.5, f1.getRemainingFuel());
        assertEquals(3600.0, f1.getSimulatedTime());
        assertEquals(41.1234, f1.getFinalLatitude());
        assertEquals(-8.6110, f1.getFinalLongitude());
        assertEquals(10000.0, f1.getFinalAltitude());
        assertEquals(60, f1.getSteps());
        assertEquals(850.5, f1.getDistanceKm());

        // Validate Flight 202
        FlightStatusDTO f2 = data.getFlights().get(1);
        assertEquals(202, f2.getFlightId());
        assertEquals("ABORTED", f2.getStatus());
        assertEquals(100.0, f2.getRemainingFuel());

        // Validate Violations
        assertEquals(1, data.getViolations().size());
        ViolationEventDTO v1 = data.getViolations().get(0);
        assertEquals(1, v1.getIndex());
        assertEquals(1200.0, v1.getTimestampSeconds());
        assertEquals(20, v1.getTimestep());
        assertEquals(101, v1.getFlightIdA());
        assertEquals(202, v1.getFlightIdB());
        assertEquals(450.5, v1.getDistanceM());
    }

    @Test
    public void ensureGenerateMarkdownReportWritesFileCorrectly() throws Exception {
        SimulationReportData data = controller.parseReportFile(tempReportFile.getAbsolutePath());
        
        controller.generateMarkdownReport(data, tempMarkdownFile.getAbsolutePath());

        assertTrue(tempMarkdownFile.exists());
        assertTrue(tempMarkdownFile.length() > 0);

        String content = Files.readString(tempMarkdownFile.toPath());
        
        assertTrue(content.contains("# AISafe Flight Simulator"));
        assertTrue(content.contains("PASSED WITH WARNINGS"));
        assertTrue(content.contains("| Simulated Flights | 2 |"));
        assertTrue(content.contains("COMPLETED"));
        assertTrue(content.contains("Violation #1"));
    }
    
    @Test
    public void ensureMissingValidationResultInfersCorrectly() throws IOException {
        File noResultFile = File.createTempFile("mock_no_result", ".txt");
        try (FileWriter writer = new FileWriter(noResultFile)) {
            writer.write("Voos simulados: 1\n");
            writer.write("Violações : 0\n");
        }
        
        SimulationReportData data = controller.parseReportFile(noResultFile.getAbsolutePath());
        assertEquals("PASSED", data.getValidationResult());
        
        noResultFile.delete();
    }

    @Test
    public void ensureLoadReportAndGenerateMarkdownCompletesSuccessfully() throws Exception {
        // Since authz is mocked, it shouldn't throw authorization exception
        String output = controller.loadReportAndGenerateMarkdown(tempReportFile.getAbsolutePath(), tempMarkdownFile.getAbsolutePath());
        
        assertEquals(tempMarkdownFile.getAbsolutePath(), output);
        assertTrue(tempMarkdownFile.exists());
        assertTrue(tempMarkdownFile.length() > 0);

        String content = Files.readString(tempMarkdownFile.toPath());
        assertTrue(content.contains("# AISafe Flight Simulator"));
    }
}
