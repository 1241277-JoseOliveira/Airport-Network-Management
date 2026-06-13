package eapli.exemplo.reporting.application;

import eapli.exemplo.reporting.application.template.MonthlyStatisticsReportTemplate;
import eapli.exemplo.reporting.dto.MonthlyStatsDTO;
import eapli.exemplo.reporting.repositories.ReportDataStrategy;

public class ReportingService {

    private final ReportDataStrategy<MonthlyStatsDTO> dataStrategy;

    public ReportingService(ReportDataStrategy<MonthlyStatsDTO> dataStrategy) {
        this.dataStrategy = dataStrategy;
    }

    public String generateMonthlyReport(int year, int month, String areaCode) {
        MonthlyStatsDTO data = dataStrategy.collectData(year, month, areaCode);
        MonthlyStatisticsReportTemplate template = new MonthlyStatisticsReportTemplate();
        String report = template.generate(data);

        // Fetch simulation data
        String yearMonthStr = String.format("%04d-%02d", year, month);
        String prefix = "simulation_report_" + yearMonthStr + "_" + areaCode + "_";
        
        int simCount = 0;
        int totalViolations = 0;

        java.nio.file.Path currentDir = java.nio.file.Paths.get(System.getProperty("user.dir"));
        java.util.List<java.nio.file.Path> dirsToSearch = java.util.Arrays.asList(
            currentDir,
            currentDir.getParent(),
            currentDir.getParent() != null ? currentDir.getParent().getParent() : null
        );

        for (java.nio.file.Path dir : dirsToSearch) {
            if (dir == null || !java.nio.file.Files.exists(dir)) continue;
            try (java.nio.file.DirectoryStream<java.nio.file.Path> stream = java.nio.file.Files.newDirectoryStream(dir, prefix + "*.txt")) {
                for (java.nio.file.Path path : stream) {
                    simCount++;
                    String content = java.nio.file.Files.readString(path);
                    // Extract violations count
                    java.util.regex.Matcher m = java.util.regex.Pattern.compile("Viola\\u00e7\\u00f5es\\s*:\\s*(\\d+)").matcher(content);
                    if (m.find()) {
                        totalViolations += Integer.parseInt(m.group(1));
                    }
                }
            } catch (java.io.IOException e) {
                // Ignore if we can't read files in this directory
            }
        }
        StringBuilder sb = new StringBuilder(report);
        sb.append("\n==========================================================\n");
        sb.append("=== DADOS DE SIMULAÇÃO (C) ===\n");
        sb.append("==========================================================\n");
        sb.append(String.format(" Relatórios locais lidos: %d\n", simCount));
        sb.append(String.format(" Incidentes/Violações registadas nas simulações: %d\n", totalViolations));
        sb.append("==========================================================\n");

        return sb.toString();
    }
}
