package com.blog.service;

import com.blog.domain.ApplicantDto;
import com.blog.domain.JobApplicationDto;
import com.blog.domain.JobDto;
import com.blog.domain.JobPostDto;
import com.blog.domain.JobTaskDto;
import com.blog.domain.MyApplicationDto;
import com.blog.domain.MyJobPostDto;
import com.blog.mapper.JobApplicationMapper;
import com.blog.mapper.JobPostMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobPostService {

    private final JobPostMapper jobPostMapper;
    private final JobApplicationMapper jobApplicationMapper;
    private final MessageSource messageSource;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    // 공고 등록
    @Transactional
    public Long register(JobPostDto dto, List<String> taskContents) {
        jobPostMapper.insert(dto);
        if (taskContents != null) {
            for (int i = 0; i < taskContents.size(); i++) {
                if (taskContents.get(i) != null && !taskContents.get(i).isBlank()) {
                    jobPostMapper.insertTask(JobTaskDto.builder()
                            .jobPostId(dto.getId())
                            .taskOrder(i + 1)
                            .taskContent(taskContents.get(i).trim())
                            .build());
                }
            }
        }
        return dto.getId();
    }

    // 공고 상세
    public JobDto getDetail(Long id, Locale locale) {
        JobPostDto p = jobPostMapper.findByIdWithEmployer(id);
        if (p == null) return null;
        return toJobDto(p, locale != null ? locale : Locale.KOREAN);
    }

    // 공고 목록 (검색). workDays: 요일 필터(예: "월" 또는 "월,화"), null/빈값이면 미적용
    public List<JobDto> getList(String region, String workStartDate, String workEndDate, String workDays, Locale locale) {
        List<String> workDaysList = null;
        if (workDays != null && !workDays.isBlank()) {
            workDaysList = java.util.Arrays.stream(workDays.split(","))
                    .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
        }
        List<JobPostDto> list = jobPostMapper.findByCondition(region, workStartDate, workEndDate, workDaysList);
        Locale loc = locale != null ? locale : Locale.KOREAN;
        return list.stream().map(p -> toJobDto(p, loc)).collect(Collectors.toList());
    }

    // 공고 수
    public int count() {
        return jobPostMapper.count();
    }

    // 공고 지원
    @Transactional
    public boolean apply(Long jobPostId, Long userId) {
        if (jobApplicationMapper.findByJobAndUser(jobPostId, userId) != null) {
            return false; // 이미 지원함
        }
        JobApplicationDto dto = JobApplicationDto.builder()
                .jobPostId(jobPostId)
                .userId(userId)
                .status("PENDING")
                .build();
        return jobApplicationMapper.insert(dto) > 0;
    }

    // 해당 공고에 지원했는지 여부
    public boolean hasApplied(Long jobPostId, Long userId) {
        if (jobPostId == null || userId == null) return false;
        return jobApplicationMapper.findByJobAndUser(jobPostId, userId) != null;
    }

    // 내 지원 목록 (전체)
    public List<MyApplicationDto> getMyApplications(Long userId) {
        if (userId == null) return List.of();
        return jobApplicationMapper.findApplicationsByUserId(userId);
    }

    // 근무이력 (근무 종료일이 오늘 이전인 지원)
    public List<MyApplicationDto> getMyWorkHistory(Long userId) {
        if (userId == null) return List.of();
        LocalDate today = LocalDate.now();
        return jobApplicationMapper.findApplicationsByUserId(userId).stream()
                .filter(a -> a.getWorkEndDate() != null && !a.getWorkEndDate().isAfter(today))
                .collect(Collectors.toList());
    }

    // 채용자: 내 공고 목록 (지원자 수 포함)
    public List<MyJobPostDto> getMyJobPosts(Long userId) {
        if (userId == null) return List.of();
        return jobPostMapper.findByUserIdWithApplicantCount(userId);
    }

    // 채용자: 해당 공고의 지원자 목록 (본인 공고일 때만)
    public List<ApplicantDto> getApplicantsForJob(Long jobPostId, Long ownerUserId) {
        if (jobPostId == null || ownerUserId == null) return List.of();
        if (jobPostMapper.findByIdAndUserId(jobPostId, ownerUserId) == null) return List.of();
        return jobApplicationMapper.findApplicantsByJobPostId(jobPostId);
    }

    // 공고 소유자 여부
    public boolean isOwnerOfJob(Long jobPostId, Long userId) {
        if (jobPostId == null || userId == null) return false;
        return jobPostMapper.findByIdAndUserId(jobPostId, userId) != null;
    }

    // 채용자: 지원자 1명 상세 (본인 공고의 지원만)
    public ApplicantDto getApplicantDetail(Long applicationId, Long jobId, Long ownerUserId) {
        if (applicationId == null || jobId == null || ownerUserId == null) return null;
        if (!isOwnerOfJob(jobId, ownerUserId)) return null;
        JobApplicationDto app = jobApplicationMapper.findById(applicationId);
        if (app == null || !jobId.equals(app.getJobPostId())) return null;
        return jobApplicationMapper.findApplicantByApplicationId(applicationId);
    }

    // 채용자: 지원자 선택(근무확정) — 해당 지원 APPROVED, 같은 공고 나머지 REJECTED
    @Transactional
    public boolean selectApplicant(Long jobId, Long applicationId, Long ownerUserId) {
        if (jobId == null || applicationId == null || ownerUserId == null) return false;
        if (!isOwnerOfJob(jobId, ownerUserId)) return false;
        JobApplicationDto app = jobApplicationMapper.findById(applicationId);
        if (app == null || !jobId.equals(app.getJobPostId())) return false;
        jobApplicationMapper.updateStatus(applicationId, "APPROVED");
        jobApplicationMapper.rejectOthersByJobPostId(jobId, applicationId);
        return true;
    }

    private JobDto toJobDto(JobPostDto p, Locale locale) {
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("M/d (E)", locale);
        String workDateStr = p.getWorkStartDate() != null && p.getWorkEndDate() != null
                ? p.getWorkStartDate().format(dateFmt) + " ~ " + p.getWorkEndDate().format(dateFmt)
                : "";
        String workTimeStr = p.getWorkStartTime() != null && p.getWorkEndTime() != null
                ? p.getWorkStartTime().format(TIME_FMT) + " ~ " + p.getWorkEndTime().format(TIME_FMT)
                : "";
        String wageLabel = "DAILY".equals(p.getWageType())
                ? messageSource.getMessage("job.wageDaily", null, locale)
                : messageSource.getMessage("job.wageHourly", null, locale);
        String yenLabel = messageSource.getMessage("job.wageYen", null, locale);
        String wageStr = wageLabel + " " + String.format("%,d", p.getWageAmount() != null ? p.getWageAmount() : 0) + yenLabel;
        String timeAgo = formatTimeAgo(p.getCreatedAt(), locale);

        String logoUrl = (p.getEmployerLogoStoredName() != null && !p.getEmployerLogoStoredName().isBlank())
                ? "/files/" + p.getEmployerLogoStoredName() : null;
        return JobDto.builder()
                .id(p.getId())
                .workplaceName(p.getWorkplaceName())
                .title(p.getTitle())
                .address(p.getAddress())
                .addressDetail(p.getAddressDetail())
                .workDateStr(workDateStr)
                .workTimeStr(workTimeStr)
                .wageStr(wageStr)
                .timeAgo(timeAgo)
                .workContent(p.getWorkContent())
                .qualification(p.getQualification())
                .requirements(p.getRequirements())
                .precautions(p.getPrecautions())
                .employerName(p.getEmployerName())
                .employerPhone(p.getEmployerPhone())
                .logoUrl(logoUrl)
                .build();
    }

    private String formatTimeAgo(LocalDateTime createdAt, Locale locale) {
        if (createdAt == null) return "";
        long minutes = java.time.Duration.between(createdAt, LocalDateTime.now()).toMinutes();
        if (minutes < 60) return minutes + messageSource.getMessage("timeAgo.minutes", null, locale);
        long hours = minutes / 60;
        if (hours < 24) return hours + messageSource.getMessage("timeAgo.hours", null, locale);
        long days = hours / 24;
        return days + messageSource.getMessage("timeAgo.days", null, locale);
    }
}
