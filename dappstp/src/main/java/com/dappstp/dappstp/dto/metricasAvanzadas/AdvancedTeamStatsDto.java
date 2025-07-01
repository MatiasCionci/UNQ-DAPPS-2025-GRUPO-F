package com.dappstp.dappstp.dto.metricasAvanzadas;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para representar las métricas avanzadas calculadas para un equipo.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdvancedTeamStatsDto {
    private String teamName;
    private String teamUrl;
    private TeamDataDto rawData;

    // Nuevas métricas avanzadas calculadas
    private double goalsPerGame;
    private double goalConversionRate;
    private int disciplinePoints;
}