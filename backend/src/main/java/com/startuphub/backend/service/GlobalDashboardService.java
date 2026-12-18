package com.startuphub.backend.service;

import com.startuphub.backend.dto.response.FounderDashboardAnalyticsResponse;
import com.startuphub.backend.dto.response.TalentDashboardAnalyticsResponse;
import com.startuphub.backend.dto.response.TaskResponse;
import com.startuphub.backend.entity.User;
import com.startuphub.backend.entity.Startup;
import com.startuphub.backend.entity.WorkspaceTask;
import com.startuphub.backend.entity.enums.MeetingStatus;
import com.startuphub.backend.entity.enums.StartupStatus;
import com.startuphub.backend.entity.enums.ApplicationStatus;
import com.startuphub.backend.entity.enums.WorkspaceMemberStatus;
import com.startuphub.backend.repository.MeetingRepository;
import com.startuphub.backend.repository.StartupRepository;
import com.startuphub.backend.repository.UserRepository;
import com.startuphub.backend.repository.StartupApplicationRepository;
import com.startuphub.backend.repository.WorkspaceMemberRepository;
import com.startuphub.backend.repository.WorkspaceTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GlobalDashboardService {

    private final StartupRepository startupRepository;
    private final UserRepository userRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final StartupApplicationRepository startupApplicationRepository;
    private final WorkspaceTaskRepository workspaceTaskRepository;
    private final MeetingRepository meetingRepository;

    @Transactional(readOnly = true)
    public FounderDashboardAnalyticsResponse getFounderAnalytics(String clerkId) {
        User founder = userRepository.findByClerkId(clerkId).orElseThrow();
        
        List<Startup> founderStartups = startupRepository.findByFounderOrderByCreatedAtDesc(founder);
        long totalStartups = founderStartups.size();
        long publishedStartups = founderStartups.stream()
            .filter(s -> s.getStatus() == StartupStatus.PUBLISHED).count();
            
        long activeTeamMembers = 0;
        long pendingApplications = 0;
        long acceptedApplications = 0;
        List<TaskResponse> recentTasks = Collections.emptyList();
        
        if (!founderStartups.isEmpty()) {
            activeTeamMembers = workspaceMemberRepository.countByStartupInAndStatus(founderStartups, WorkspaceMemberStatus.ACTIVE);
            pendingApplications = startupApplicationRepository.countByStartupInAndStatus(founderStartups, ApplicationStatus.PENDING);
            acceptedApplications = startupApplicationRepository.countByStartupInAndStatus(founderStartups, ApplicationStatus.ACCEPTED);
            recentTasks = workspaceTaskRepository.findTop5ByStartupInOrderByUpdatedAtDesc(founderStartups)
                    .stream().map(this::mapTask).collect(Collectors.toList());
        }
            
        return FounderDashboardAnalyticsResponse.builder()
                .totalStartups((int) totalStartups)
                .publishedStartups((int) publishedStartups)
                .activeTeamMembers((int) activeTeamMembers)
                .pendingApplications((int) pendingApplications)
                .acceptedApplications((int) acceptedApplications)
                .recentTasks(recentTasks)
                .build();
    }

    @Transactional(readOnly = true)
    public TalentDashboardAnalyticsResponse getTalentAnalytics(String clerkId) {
        User talent = userRepository.findByClerkId(clerkId).orElseThrow();
        
        long applicationsSubmitted = startupApplicationRepository.countByTalent(talent);
        long acceptedStartups = startupApplicationRepository.countByTalentAndStatus(talent, ApplicationStatus.ACCEPTED);
        long assignedTasks = workspaceTaskRepository.countByAssignee(talent);

        List<Startup> activeStartups = workspaceMemberRepository.findByUserAndStatus(talent, WorkspaceMemberStatus.ACTIVE)
                .stream().map(m -> m.getStartup()).collect(Collectors.toList());
        int upcomingMeetings = activeStartups.isEmpty() ? 0 :
                meetingRepository.countByStartupInAndStatusIn(activeStartups, List.of(MeetingStatus.SCHEDULED, MeetingStatus.ONGOING));

        List<TaskResponse> recentTasks = workspaceTaskRepository.findTop5ByAssigneeOrderByUpdatedAtDesc(talent)
                .stream().map(this::mapTask).collect(Collectors.toList());
        
        return TalentDashboardAnalyticsResponse.builder()
                .applicationsSubmitted((int) applicationsSubmitted)
                .acceptedStartups((int) acceptedStartups)
                .assignedTasks((int) assignedTasks)
                .upcomingMeetings(upcomingMeetings)
                .recentTasks(recentTasks)
                .build();
    }

    private TaskResponse mapTask(WorkspaceTask task) {
        return TaskResponse.builder()
                .uuid(task.getUuid().toString())
                .startupUuid(task.getStartup().getUuid().toString())
                .title(task.getTitle())
                .description(task.getDescription())
                .assigneeUuid(task.getAssignee() != null ? task.getAssignee().getUuid().toString() : null)
                .assigneeName(task.getAssignee() != null ? task.getAssignee().getFullName() : null)
                .reporterUuid(task.getReporter().getUuid().toString())
                .reporterName(task.getReporter().getFullName())
                .priority(task.getPriority())
                .status(task.getStatus())
                .dueDate(task.getDueDate())
                .createdAt(task.getCreatedAt())
                .build();
    }
}
