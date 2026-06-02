package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.application.CreateAircraftModelController;
import eapli.exemplo.aircraftmanagement.domain.AircraftEngineModel;
import eapli.exemplo.aircraftmanagement.domain.AircraftType;
import eapli.exemplo.aircraftmanagement.domain.EngineType;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CreateAircraftModelUI extends AbstractUI {

    private final CreateAircraftModelController controller = new CreateAircraftModelController();

    @Override
    protected boolean doShow() {
        System.out.println("+= Registar Novo Modelo de Avião ==============================================+");
        
        final String modelName = Console.readLine("Nome do Modelo (ex: 737 MAX 8): ");

        System.out.println("\nFabricantes disponíveis/conhecidos no sistema:");
        Set<String> manufacturers = controller.getAvailableManufacturers();
        if (manufacturers.isEmpty()) {
            System.out.println("(Nenhum fabricante registado ainda)");
        } else {
            System.out.println(String.join(", ", manufacturers));
        }
        final String manufacturer = Console.readLine("Fabricante (ex: Boeing): ");

        if (controller.aircraftModelExists(modelName, manufacturer)) {
            System.out.println("\nERRO: Já existe um modelo de avião com o nome '" + modelName + "' e fabricante '" + manufacturer + "' registado no sistema.");
            return false;
        }

        System.out.println("\nTipo de Avião: 1-Passageiros, 2-Carga, 3-Misto");
        int typeOption = Console.readInteger("Escolha o tipo: ");
        AircraftType type = (typeOption == 2) ? AircraftType.CARGO : (typeOption == 3) ? AircraftType.MIXED : AircraftType.PASSENGER;

        System.out.println("\nTipos de motorização (EngineType) disponíveis:");
        for (EngineType et : EngineType.values()) {
            System.out.print(et.name() + " ");
        }
        System.out.println();
        EngineType targetType = null;
        String motorization = "";
        while (targetType == null) {
            motorization = Console.readLine("Motorização (ex: TURBOFAN): ");
            try {
                targetType = EngineType.valueOf(motorization.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Tipo de motorização inválido. Escolha um dos seguintes: ");
                for (EngineType et : EngineType.values()) {
                    System.out.print(et.name() + " ");
                }
                System.out.println();
            }
        }

        final double emptyWeight = Console.readDouble("Peso Vazio (kg): ");
        final double mtow = Console.readDouble("Peso Máximo Descolagem - MTOW (kg): ");
        final double maxFuel = Console.readDouble("Capacidade Máxima de Combustível (Litros): ");
        final double ceiling = Console.readDouble("Teto de Serviço (metros): ");
        final double speed = Console.readDouble("Velocidade de Cruzeiro (km/h): ");
        final double wingArea = Console.readDouble("Área da Asa (m2): ");
        final double cd = Console.readDouble("Coeficiente de Arrasto (Cd): ");
        final double cl = Console.readDouble("Coeficiente de Sustentação (Cl): ");

        System.out.println("\nModelos de Motores Certificados Disponíveis do tipo " + targetType + ":");
        final List<AircraftEngineModel> engineModelsList = new ArrayList<>();
        int engineIndex = 1;
        for (AircraftEngineModel em : controller.getAvailableEngineModels()) {
            if (em.type() == targetType) {
                engineModelsList.add(em);
                System.out.println(engineIndex + ". " + em.modelName() + " (" + em.manufacturer() + ")");
                engineIndex++;
            }
        }

        if (engineModelsList.isEmpty()) {
            System.out.println("Não existem modelos de motores do tipo " + targetType + " registados no sistema. Por favor, registe um motor adequado primeiro.");
            return false;
        }

        final Set<String> selectedEngines = new HashSet<>();
        boolean finishedEngines = false;
        while (!finishedEngines) {
            int selectedIdx = Console.readInteger("Selecione um modelo de motor certificado pelo número (ou 0 para terminar): ");
            if (selectedIdx == 0) {
                if (selectedEngines.isEmpty()) {
                    System.out.println("Aviso: O modelo de avião deve ter pelo menos um motor certificado associado.");
                } else {
                    finishedEngines = true;
                }
            } else if (selectedIdx > 0 && selectedIdx <= engineModelsList.size()) {
                String engineModelName = engineModelsList.get(selectedIdx - 1).modelName().toString();
                if (selectedEngines.add(engineModelName)) {
                    System.out.println("Motor '" + engineModelName + "' adicionado com sucesso.");
                } else {
                    System.out.println("Esse motor já foi adicionado.");
                }
            } else {
                System.out.println("Opção inválida.");
            }
        }

        int maxCapacity;
        if (type == AircraftType.CARGO) {
            maxCapacity = Console.readInteger("\nCapacidade máxima de passageiros (0 para modelo apenas de carga): ");
        } else {
            do {
                maxCapacity = Console.readInteger("\nCapacidade máxima de passageiros (obrigatória, > 0): ");
                if (maxCapacity <= 0) {
                    System.out.println("Modelos de passageiros ou mistos devem ter capacidade máxima superior a zero (US070 AC2).");
                }
            } while (maxCapacity <= 0);
        }

        try {
            controller.createAircraftModel(modelName, manufacturer, type, motorization, emptyWeight, mtow, maxFuel, ceiling, speed, wingArea, cd, cl, selectedEngines, maxCapacity);
            System.out.println("\n>>> Modelo de Avião registado com sucesso! <<<");
        } catch (Exception e) {
            System.out.println("\n❌ ERRO: " + e.getMessage());
            Throwable cause = e.getCause();
            while (cause != null) {
                System.out.println("  Caused by: " + cause.getMessage());
                cause = cause.getCause();
            }
        }
        return false;
    }

    @Override
    public String headline() {
        return "Registar Novo Modelo de Avião";
    }
}