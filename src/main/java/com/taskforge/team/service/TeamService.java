package com.taskforge.team.service;

import com.taskforge.common.exception.NotFoundException;
import com.taskforge.team.dto.CreateTeamRequest;
import com.taskforge.team.dto.TeamMemberResponse;
import com.taskforge.team.dto.TeamResponse;
import com.taskforge.team.dto.UpdateTeamRequest;
import com.taskforge.team.entity.Team;
import com.taskforge.team.repository.TeamRepository;
import com.taskforge.user.entity.Role;
import com.taskforge.user.entity.User;
import com.taskforge.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Business logic for managing teams and their members.
 */
@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    public TeamService(
            TeamRepository teamRepository,
            UserRepository userRepository
    ) {
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    /**
     * Creates a new team.
     *
     * @param request team creation payload
     * @return created team response
     */
    @Transactional
    public TeamResponse create(CreateTeamRequest request) {
        String normalizedName = normalizeName(request.name());

        validateTeamNameIsAvailable(normalizedName, null);

        Team team = new Team();
        team.setName(normalizedName);
        team.setDescription(normalizeDescription(request.description()));

        Team savedTeam = teamRepository.save(team);
        return toResponse(savedTeam);
    }

    /**
     * Returns all teams ordered by creation date, newest first.
     *
     * @return list of teams
     */
    @Transactional(readOnly = true)
    public List<TeamResponse> list() {
        return teamRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns a single team by id.
     *
     * @param id team identifier
     * @return team response
     */
    @Transactional(readOnly = true)
    public TeamResponse getById(Long id) {
        Team team = findTeam(id);
        return toResponse(team);
    }

    /**
     * Updates an existing team.
     *
     * @param id team identifier
     * @param request team update payload
     * @return updated team response
     */
    @Transactional
    public TeamResponse update(Long id, UpdateTeamRequest request) {
        Team team = findTeam(id);
        String normalizedName = normalizeName(request.name());

        validateTeamNameIsAvailable(normalizedName, team.getId());

        team.setName(normalizedName);
        team.setDescription(normalizeDescription(request.description()));

        return toResponse(team);
    }

    /**
     * Adds a user as a member of a team.
     *
     * @param teamId team identifier
     * @param userId user identifier
     * @return updated team response
     */
    @Transactional
    public TeamResponse addMember(Long teamId, Long userId) {
        Team team = findTeam(teamId);
        User user = findUser(userId);

        team.addMember(user);

        return toResponse(team);
    }

    /**
     * Removes a user from a team.
     *
     * @param teamId team identifier
     * @param userId user identifier
     * @return updated team response
     */
    @Transactional
    public TeamResponse removeMember(Long teamId, Long userId) {
        Team team = findTeam(teamId);
        User user = findUser(userId);

        team.removeMember(user);

        return toResponse(team);
    }

    /**
     * Lists all members assigned to a team.
     *
     * @param teamId team identifier
     * @return list of team members
     */
    @Transactional(readOnly = true)
    public List<TeamMemberResponse> listMembers(Long teamId) {
        Team team = findTeam(teamId);

        return team.getMembers()
                .stream()
                .map(this::toMemberResponse)
                .toList();
    }

    /**
     * Deletes a team by id.
     *
     * @param id team identifier
     */
    @Transactional
    public void delete(Long id) {
        Team team = findTeam(id);
        teamRepository.delete(team);
    }

    /**
     * Loads a team by id or throws a standardized 404 error.
     *
     * @param id team identifier
     * @return team entity
     */
    private Team findTeam(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Team not found"));
    }

    /**
     * Loads a user by id or throws a standardized 404 error.
     *
     * @param id user identifier
     * @return user entity
     */
    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    /**
     * Normalizes required team names.
     *
     * @param name raw team name
     * @return trimmed team name
     */
    private String normalizeName(String name) {
        return name.trim();
    }

    /**
     * Normalizes optional description values.
     *
     * @param description raw description
     * @return trimmed description or null
     */
    private String normalizeDescription(String description) {
        return description == null || description.isBlank()
                ? null
                : description.trim();
    }

    /**
     * Ensures that the team name is unique.
     *
     * @param name team name to validate
     * @param currentTeamId current team id during update, or null during creation
     */
    private void validateTeamNameIsAvailable(String name, Long currentTeamId) {
        teamRepository.findByNameIgnoreCase(name)
                .filter(existingTeam -> !existingTeam.getId().equals(currentTeamId))
                .ifPresent(existingTeam -> {
                    throw new IllegalArgumentException("Team name is already in use");
                });
    }

    /**
     * Maps a team entity to the API response DTO.
     *
     * @param team team entity
     * @return team response DTO
     */
    private TeamResponse toResponse(Team team) {
        return new TeamResponse(
                team.getId(),
                team.getName(),
                team.getDescription(),
                team.getMembers().size(),
                team.getCreatedAt()
        );
    }

    /**
     * Maps a user entity to a safe team member response DTO.
     *
     * @param user user entity
     * @return team member response DTO
     */
    private TeamMemberResponse toMemberResponse(User user) {
        Set<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .map(Enum::name)
                .collect(Collectors.toSet());

        return new TeamMemberResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getProfileImageUrl(),
                roles
        );
    }
}