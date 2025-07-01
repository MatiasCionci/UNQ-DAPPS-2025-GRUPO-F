package com.dappstp.dappstp.service.advancedmetrics;

import com.dappstp.dappstp.aspect.scraping.annotation.EnableScrapingSession;
import com.dappstp.dappstp.dto.metricasAvanzadas.AdvancedTeamStatsDto;
import com.dappstp.dappstp.dto.metricasAvanzadas.TeamDataDto;
import com.dappstp.dappstp.dto.comparacionTeam.TeamComparisonDto;
import com.dappstp.dappstp.exception.ScrapingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class AdvancedMetricsService {

    private final TeamDataScraperService teamDataScraperService;

    /**
     * Scrapea los datos brutos de un equipo desde una URL y los devuelve.
     * Este método está anotado con @EnableScrapingSession para gestionar el WebDriver.
     *
     * @param teamUrl La URL de la página del equipo en WhoScored.
     * @return Un DTO con los datos brutos del equipo.
     * @throws ScrapingException Si ocurre un error durante el scraping.
     */
    @EnableScrapingSession
    public TeamDataDto scrapeTeamData(String teamUrl) {
        log.info("Iniciando scraping de datos de equipo para: {}", teamUrl);
        return teamDataScraperService.scrapeDataSummary(teamUrl);
    }

    /**
     * Orquesta el scraping de datos de un equipo y el cálculo de sus métricas avanzadas.
     *
     * @param teamUrl La URL de la página del equipo en WhoScored.
     * @return Un DTO con las métricas avanzadas del equipo.
     * @throws ScrapingException Si ocurre un error durante el scraping.
     */
    @EnableScrapingSession
    public AdvancedTeamStatsDto generateAdvancedTeamMetrics(String teamUrl) {
        log.info("Iniciando generación de métricas avanzadas para equipo desde: {}", teamUrl);
        // 1. Scrapear los datos brutos del equipo
        TeamDataDto rawTeamStats = teamDataScraperService.scrapeDataSummary(teamUrl);
        log.info("Datos brutos del equipo '{}' obtenidos: {}", rawTeamStats.getTeamName(), rawTeamStats);

        // 2. Calcular las métricas avanzadas
        AdvancedTeamStatsDto advancedStats = calculateAndBuildAdvancedStats(rawTeamStats, teamUrl);
        log.info("Métricas avanzadas del equipo '{}' calculadas: {}", advancedStats.getTeamName(), advancedStats);

        return advancedStats;
    }

    /**
     * Orquesta la comparación de dos equipos, haciendo scraping de sus datos y generando un resumen.
     *
     * @param team1Url URL del primer equipo.
     * @param team2Url URL del segundo equipo.
     * @return Un DTO con la comparación completa.
     */
    @EnableScrapingSession
    public TeamComparisonDto compareTeams(String team1Url, String team2Url) {
        log.info("Iniciando comparación entre {} y {}", team1Url, team2Url);

        // Scrape y cálculo para el equipo 1
        TeamDataDto rawData1 = teamDataScraperService.scrapeDataSummary(team1Url);
        AdvancedTeamStatsDto team1Stats = calculateAndBuildAdvancedStats(rawData1, team1Url);

        // Scrape y cálculo para el equipo 2
        TeamDataDto rawData2 = teamDataScraperService.scrapeDataSummary(team2Url);
        AdvancedTeamStatsDto team2Stats = calculateAndBuildAdvancedStats(rawData2, team2Url);

        // Generar el resumen de la comparación
        Map<String, String> summary = generateComparisonSummary(team1Stats, team2Stats);

        // Determinar un ganador general
        String winner = determineOverallWinner(summary, team1Stats.getTeamName(), team2Stats.getTeamName());

        return TeamComparisonDto.builder()
                .team1(team1Stats)
                .team2(team2Stats)
                .comparisonSummary(summary)
                .overallWinner(winner)
                .build();
    }

    private AdvancedTeamStatsDto calculateAndBuildAdvancedStats(TeamDataDto rawData, String url) {
        // Aquí es donde realmente calculamos las métricas "avanzadas"

        // 0. Goles por partido
        double goalsPerGame = 0.0;
        if (rawData.getApps() > 0) {
            goalsPerGame = (double) rawData.getGoals() / rawData.getApps();
        }

        // 1. Tasa de conversión de goles
        // Tiros totales aproximados = tiros por partido * partidos jugados
        double totalShots = rawData.getShotsPerGame() * rawData.getApps();
        double goalConversionRate = 0.0;
        if (totalShots > 0) {
            // (goles / tiros totales) * 100 para obtener un porcentaje
            goalConversionRate = ((double) rawData.getGoals() / totalShots) * 100;
        }

        // 2. Puntos de disciplina (un número más bajo es mejor)
        int disciplinePoints = rawData.getYellowCards() + (rawData.getRedCards() * 3); // Damos más peso a las rojas

        return AdvancedTeamStatsDto.builder()
                .teamName(rawData.getTeamName())
                .teamUrl(url)
                .rawData(rawData)
                // Añadimos las nuevas métricas calculadas
                .goalsPerGame(goalsPerGame)
                .goalConversionRate(goalConversionRate)
                .disciplinePoints(disciplinePoints)
                .build();
    }

    private Map<String, String> generateComparisonSummary(AdvancedTeamStatsDto team1, AdvancedTeamStatsDto team2) {
        Map<String, String> summary = new HashMap<>();
        // Comparaciones basadas en datos brutos
        summary.put("Rating", team1.getRawData().getRating() > team2.getRawData().getRating() ? team1.getTeamName() : team2.getTeamName());
        summary.put("Posesión (%)", team1.getRawData().getPossessionPercentage() > team2.getRawData().getPossessionPercentage() ? team1.getTeamName() : team2.getTeamName());
        summary.put("Tiros por partido", team1.getRawData().getShotsPerGame() > team2.getRawData().getShotsPerGame() ? team1.getTeamName() : team2.getTeamName());
        summary.put("Precisión de pases (%)", team1.getRawData().getPassSuccessPercentage() > team2.getRawData().getPassSuccessPercentage() ? team1.getTeamName() : team2.getTeamName());
        summary.put("Duelos aéreos ganados", team1.getRawData().getAerialsWonPerGame() > team2.getRawData().getAerialsWonPerGame() ? team1.getTeamName() : team2.getTeamName());

        // Comparaciones basadas en métricas avanzadas calculadas
        summary.put("Goles por partido", team1.getGoalsPerGame() > team2.getGoalsPerGame() ? team1.getTeamName() : team2.getTeamName());
        summary.put("Efectividad de Goles (%)", team1.getGoalConversionRate() > team2.getGoalConversionRate() ? team1.getTeamName() : team2.getTeamName());
        summary.put("Disciplina (menos puntos)", team1.getDisciplinePoints() < team2.getDisciplinePoints() ? team1.getTeamName() : team2.getTeamName());
        return summary;
    }

    private String determineOverallWinner(Map<String, String> summary, String team1Name, String team2Name) {
        long team1Wins = summary.values().stream().filter(winner -> winner.equals(team1Name)).count();
        long team2Wins = summary.values().stream().filter(winner -> winner.equals(team2Name)).count();

        if (team1Wins > team2Wins) {
            return "Análisis general: " + team1Name + " parece superior en " + team1Wins + " de " + summary.size() + " métricas clave.";
        } else if (team2Wins > team1Wins) {
            return "Análisis general: " + team2Name + " parece superior en " + team2Wins + " de " + summary.size() + " métricas clave.";
        } else {
            return "La comparación es muy pareja, ambos equipos tienen fortalezas similares.";
        }
    }
}
