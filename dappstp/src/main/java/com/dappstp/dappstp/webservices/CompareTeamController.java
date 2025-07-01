package com.dappstp.dappstp.webservices;
import com.dappstp.dappstp.dto.comparacionTeam.TeamComparisonDto;
import com.dappstp.dappstp.dto.comparacionTeam.TeamComparisonRequestDto;
import com.dappstp.dappstp.dto.metricasAvanzadas.AdvancedTeamStatsDto;
import com.dappstp.dappstp.exception.ScrapingException;
import com.dappstp.dappstp.service.advancedmetrics.AdvancedMetricsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/advanced-metrics")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Advanced Metrics", description = "Endpoints para obtener y comparar métricas avanzadas de equipos.")
public class CompareTeamController {

    private final AdvancedMetricsService advancedMetricsService;

    @PostMapping("/compare")
    @Operation(summary = "Compara dos equipos", description = "Realiza scraping de las estadísticas de dos equipos a partir de sus URLs de WhoScored, las compara y devuelve un resumen en formato JSON.")
    public ResponseEntity<?> compareTeams(@Valid @RequestBody TeamComparisonRequestDto request) {
        try {
            log.info("Recibida solicitud para comparar equipos: {} y {}", request.getTeam1Url(), request.getTeam2Url());
            TeamComparisonDto comparisonResult = advancedMetricsService.compareTeams(request.getTeam1Url(), request.getTeam2Url());
            log.info("Comparación completada exitosamente.");
            return ResponseEntity.ok(comparisonResult);
        } catch (ScrapingException e) {
            log.error("Error de scraping al comparar equipos: {}", e.getMessage());
            return ResponseEntity.status(500).body("Error al obtener los datos de uno de los equipos: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error inesperado al comparar equipos: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("Ocurrió un error inesperado en el servidor.");
        }
    }
    @GetMapping("/compare2")
    public ResponseEntity<TeamComparisonDto> getTeamAdvancedMetrics(@RequestParam String url,
                                                                    @RequestParam String url2) {
        try {
            TeamComparisonDto comparisonResult = advancedMetricsService.compareTeams(url, url2);
            log.info("Comparación completada exitosamente.");
            return ResponseEntity.ok(comparisonResult);
        } catch (ScrapingException e) {
            log.error("Error de scraping al comparar equipos: {}", e.getMessage());
            return ResponseEntity.status(500).body(null);
        } catch (Exception e) {
            log.error("Error inesperado al comparar equipos: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(null);
        }
    }
}

