package com.dappstp.dappstp.dto.comparacionTeam;
import com.dappstp.dappstp.dto.metricasAvanzadas.AdvancedTeamStatsDto;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class TeamComparisonDto {
    private AdvancedTeamStatsDto team1;
    private AdvancedTeamStatsDto team2;
    private Map<String, String> comparisonSummary;
    private String overallWinner;
}