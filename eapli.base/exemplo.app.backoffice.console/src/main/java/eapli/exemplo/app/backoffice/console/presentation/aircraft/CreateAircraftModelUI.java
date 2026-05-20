package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.application.CreateAircraftModelController;
import eapli.exemplo.aircraftmanagement.domain.AircraftType;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.HashSet;
import java.util.Set;

public class CreateAircraftModelUI extends AbstractUI {

    private final CreateAircraftModelController controller = new CreateAircraftModelController();

    @Override
    protected boolean doShow() {
        final String modelName = Console.readLine("Nome do Modelo (ex: 737 MAX 8): ");
        final String manufacturer = Console.readLine("Fabricante (ex: Boeing): ");

        System.out.println("Tipo de Avião: 1-Passageiros, 2-Carga, 3-Misto");
        int typeOption = Console.readInteger("Escolha o tipo: ");
        AircraftType type = (typeOption == 2) ? AircraftType.CARGO : (typeOption == 3) ? AircraftType.MIXED : AircraftType.PASSENGER;

        final String motorization = Console.readLine("Motorização (ex: Turbofan): ");
        final double emptyWeight = Console.readDouble("Peso Vazio (kg): ");
        final double mtow = Console.readDouble("Peso Máximo Descolagem - MTOW (kg): ");
        final double maxFuel = Console.readDouble("Capacidade Máxima de Combustível (Litros): ");
        final double ceiling = Console.readDouble("Teto de Serviço (metros): ");
        final double speed = Console.readDouble("Velocidade de Cruzeiro (km/h): ");
        final double wingArea = Console.readDouble("Área da Asa (m2): ");
        final double cd = Console.readDouble("Coeficiente de Arrasto (Cd): ");
        final double cl = Console.readDouble("Coeficiente de Sustentação (Cl): ");

        Set<String> engines = new HashSet<>();
        engines.add(Console.readLine("Indique pelo menos 1 modelo de motor certificado: "));

        int maxCapacity;
        if (type == AircraftType.CARGO) {
            maxCapacity = Console.readInteger("Capacidade máxima de passageiros (0 para modelo apenas de carga): ");
        } else {
            do {
                maxCapacity = Console.readInteger("Capacidade máxima de passageiros (obrigatória, > 0): ");
                if (maxCapacity <= 0) {
                    System.out.println("Modelos de passageiros ou mistos devem ter capacidade máxima superior a zero (US070 AC2).");
                }
            } while (maxCapacity <= 0);
        }

        try {
            controller.createAircraftModel(modelName, manufacturer, type, motorization, emptyWeight, mtow, maxFuel, ceiling, speed, wingArea, cd, cl, engines, maxCapacity);
            System.out.println("\n>>> Modelo de Avião registado com sucesso! <<<");
        } catch (Exception e) {
            System.out.println("\n❌ ERRO: " + e.getMessage());
        }
        return false;
    }

    @Override
    public String headline() {
        return "Registar Novo Modelo de Avião";
    }
}