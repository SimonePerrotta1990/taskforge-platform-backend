package com.taskforge.statistics.controller;

import com.taskforge.statistics.dto.ProjectProgressStatisticsResponse;
import com.taskforge.statistics.service.StatisticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing aggregated statistics endpoints.
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * Returns progress statistics for a single project.
     */
    @GetMapping("/projects/{projectId}/progress")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ProjectProgressStatisticsResponse> getProjectProgressStatistics(
            @PathVariable Long projectId
    ) {
        return ResponseEntity.ok(statisticsService.getProjectProgressStatistics(projectId));
    }
}