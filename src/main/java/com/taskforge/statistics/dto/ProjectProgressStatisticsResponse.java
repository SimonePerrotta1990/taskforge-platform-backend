package com.taskforge.statistics.dto;

import java.util.Map;

/**
 * Response containing aggregated progress statistics for a single project.
 */
public record ProjectProgressStatisticsResponse (
                Long projectId,
                String projectsName,
                long totalTasks,
                long completedTasks,
                Map<String, Long> taskByStatus,
                Map<String, Long> taskByPriority,
                double completionRate
        )    {
}