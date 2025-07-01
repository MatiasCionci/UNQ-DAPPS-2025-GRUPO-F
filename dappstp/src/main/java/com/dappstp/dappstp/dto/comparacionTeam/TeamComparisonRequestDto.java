package com.dappstp.dappstp.dto.comparacionTeam;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TeamComparisonRequestDto {
    @NotBlank(message = "La URL del equipo 1 no puede estar vacía.")
    private String team1Url;
    @NotBlank(message = "La URL del equipo 2 no puede estar vacía.")
    private String team2Url;
}