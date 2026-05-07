package com.taskforge.statistics.service;

import com.taskforge.common.exception.NotFoundException;
import com.taskforge.project.entity.Project;
import com.taskforge.project.repository.ProjectRepository;
import com.taskforge.statistics.dto.ProjectProgressStatisticsResponse;
import com.taskforge.task.entity.TaskStatus;
import com.taskforge.task.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Business logic for generating aggregated statistics.
 */
@Service
public class StatisticsService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    public StatisticsService(
            ProjectRepository projectRepository,
            TaskRepository taskRepository
    ) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
    }

    /**
     * Builds progress statistics for a single project.
     */
    @Transactional(readOnly = true)
    public ProjectProgressStatisticsResponse getProjectProgressStatistics(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found"));

        long totalTasks = taskRepository.countByProjectId(projectId);
        long completedTasks = taskRepository.countByProjectIdAndStatus(projectId, TaskStatus.DONE);

        Map<String, Long> tasksByStatus = taskRepository.countTasksByStatusForProject(projectId)
                .stream()
                .collect(Collectors.toMap(
                        item -> item.getStatus().name(),
                        TaskRepository.TaskStatusCount::getTotal
                ));

        Map<String, Long> tasksByPriority = taskRepository.countTasksByPriorityForProject(projectId)
                .stream()
                .collect(Collectors.toMap(
                        item -> item.getPriority().name(),
                        TaskRepository.TaskPriorityCount::getTotal
                ));

        double completionRate = totalTasks == 0
                ? 0.0
                : (completedTasks * 100.0) / totalTasks;

        return new ProjectProgressStatisticsResponse(
                project.getId(),
                project.getName(),
                totalTasks,
                completedTasks,
                tasksByStatus,
                tasksByPriority,
                completionRate
        );
    }
}