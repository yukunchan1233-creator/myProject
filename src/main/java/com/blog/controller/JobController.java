package com.blog.controller;

import com.blog.domain.EmployerDto;
import com.blog.domain.JobDto;
import com.blog.domain.JobPostDto;
import com.blog.domain.UserDto;
import com.blog.domain.UserFileDto;
import com.blog.mapper.UserFileMapper;
import com.blog.service.JobPostService;
import com.blog.service.JobSearchAiService;
import com.blog.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.LocalTime;

// 공고 관련 컨트롤러
@Controller
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private static final Logger log = LoggerFactory.getLogger(JobController.class);

    private final JobPostService jobPostService;
    private final JobSearchAiService jobSearchAiService;
    private final UserService userService;
    private final UserFileMapper userFileMapper;
    private final MessageSource messageSource;

    @Value("${google.maps.api-key:}")
    private String googleMapsApiKey;

    @Value("${file.upload.path}")
    private String uploadPath;

    private String resolveAddress(String address, Locale locale) {
        if (address == null || address.isBlank()) return "";
        try {
            return messageSource.getMessage("ward." + address, null, address, locale);
        } catch (Exception e) {
            return address;
        }
    }

    @PostMapping("/ai-search")
    public String aiSearch(@RequestParam(value = "query", required = false) String query,
                           RedirectAttributes ra) {
        if (query == null || query.isBlank()) {
            ra.addFlashAttribute("message", "검색할 내용을 입력해 주세요.");
            return "redirect:/";
        }
        JobSearchAiService.AiSearchCondition cond = jobSearchAiService.extractCondition(query);
        boolean hasCondition = (cond.getRegion() != null && !cond.getRegion().isBlank())
                || (cond.getWorkStartDate() != null && !cond.getWorkStartDate().isBlank())
                || (cond.getWorkEndDate() != null && !cond.getWorkEndDate().isBlank())
                || (cond.getWorkDays() != null && !cond.getWorkDays().isBlank())
                || (cond.getKeywords() != null && !cond.getKeywords().isEmpty());
        if (!hasCondition) {
            ra.addFlashAttribute("message", "AI가 조건을 추출하지 못했습니다. OpenAI API 키를 설정했는지 확인하거나, 아래에서 지역·기간을 직접 선택해 보세요.");
        }
        StringBuilder redirect = new StringBuilder("redirect:/jobs?");
        boolean first = true;
        if (cond.getRegion() != null && !cond.getRegion().isBlank()) {
            redirect.append("region=").append(java.net.URLEncoder.encode(cond.getRegion(), java.nio.charset.StandardCharsets.UTF_8));
            first = false;
        }
        if (cond.getWorkStartDate() != null && !cond.getWorkStartDate().isBlank()) {
            if (!first) redirect.append("&");
            redirect.append("periodStart=").append(cond.getWorkStartDate());
            first = false;
        }
        if (cond.getWorkEndDate() != null && !cond.getWorkEndDate().isBlank()) {
            if (!first) redirect.append("&");
            redirect.append("periodEnd=").append(cond.getWorkEndDate());
            first = false;
        }
        if (cond.getWorkDays() != null && !cond.getWorkDays().isBlank()) {
            if (!first) redirect.append("&");
            redirect.append("workDays=").append(java.net.URLEncoder.encode(cond.getWorkDays(), java.nio.charset.StandardCharsets.UTF_8));
            first = false;
        }
        if (cond.getKeywords() != null && !cond.getKeywords().isEmpty()) {
            if (!first) redirect.append("&");
            String kw = String.join(",", cond.getKeywords());
            redirect.append("keywords=").append(java.net.URLEncoder.encode(kw, java.nio.charset.StandardCharsets.UTF_8));
        }
        return redirect.toString();
    }

    @GetMapping
    public String list(@RequestParam(value = "region", required = false) String region,
                       @RequestParam(value = "workDate", required = false) String workDate,
                       @RequestParam(value = "periodStart", required = false) String periodStart,
                       @RequestParam(value = "periodEnd", required = false) String periodEnd,
                       @RequestParam(value = "workDays", required = false) String workDaysParam,
                       @RequestParam(value = "timeStart", required = false) String timeStart,
                       @RequestParam(value = "timeEnd", required = false) String timeEnd,
                       @RequestParam(value = "keywords", required = false) String keywordsParam,
                       Model model, Locale locale) {
        model.addAttribute("menu", "jobs");
        model.addAttribute("region", region);
        model.addAttribute("workDate", workDate);
        model.addAttribute("periodStart", periodStart);
        model.addAttribute("periodEnd", periodEnd);
        model.addAttribute("workDays", workDaysParam);
        model.addAttribute("timeStart", timeStart != null ? timeStart : "09:00");
        model.addAttribute("timeEnd", timeEnd != null ? timeEnd : "18:00");
        model.addAttribute("keywords", keywordsParam);
        String ws = (periodStart != null && !periodStart.isBlank()) ? periodStart : workDate;
        String we = (periodEnd != null && !periodEnd.isBlank()) ? periodEnd : workDate;
        List<JobDto> jobs = jobPostService.getList(region, ws, we, workDaysParam, locale);
        if (keywordsParam != null && !keywordsParam.isBlank()) {
            List<String> kws = java.util.Arrays.stream(keywordsParam.split(","))
                    .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
            if (!kws.isEmpty()) {
                jobs = jobs.stream()
                        .filter(j -> matchesKeyword(j, kws))
                        .collect(Collectors.toList());
            }
        }
        model.addAttribute("jobs", jobs);
        return "job/list";
    }

    private static boolean matchesKeyword(JobDto job, List<String> keywords) {
        String content = (job.getWorkContent() != null ? job.getWorkContent() : "") + " " + (job.getTaskSummary() != null ? job.getTaskSummary() : "");
        if (content.isBlank()) return false;
        String lower = content.toLowerCase();
        for (String kw : keywords) {
            if (kw != null && !kw.isBlank() && lower.contains(kw.toLowerCase())) return true;
        }
        return false;
    }

    @GetMapping("/{id:\\d+}")
    public String detail(@PathVariable("id") Long id, Model model, Locale locale, Authentication auth) {
        model.addAttribute("menu", "jobs");
        JobDto job = jobPostService.getDetail(id, locale);
        if (job == null) return "redirect:/jobs";
        model.addAttribute("job", job);
        String addrDisp = resolveAddress(job != null ? job.getAddress() : null, locale);
        String detail = job != null ? job.getAddressDetail() : null;
        model.addAttribute("jobAddressDisplay", addrDisp);
        model.addAttribute("jobAddressForCopy", (addrDisp != null ? addrDisp : "") + (detail != null && !detail.isBlank() ? " " + detail : ""));
        boolean isWorker = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_WORKER".equals(a.getAuthority()));
        boolean isEmployer = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_EMPLOYER".equals(a.getAuthority()));
        UserDto currentUser = auth != null ? userService.findByUsername(auth.getName()) : null;
        Long userId = currentUser != null ? currentUser.getId() : null;
        boolean hasApplied = job != null && userId != null && jobPostService.hasApplied(id, userId);
        model.addAttribute("canApply", isWorker && job != null && !hasApplied);
        model.addAttribute("hasApplied", hasApplied);
        model.addAttribute("googleMapsApiKey", googleMapsApiKey != null ? googleMapsApiKey : "");
        return "job/detail";
    }

    @PostMapping("/{id:\\d+}/apply")
    public String apply(@PathVariable("id") Long id, Authentication auth, RedirectAttributes ra) {
        if (auth == null) return "redirect:/login";
        UserDto user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login";
        boolean isWorker = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_WORKER".equals(a.getAuthority()) || "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isWorker) {
            ra.addFlashAttribute("message", "구직자만 지원할 수 있습니다.");
            return "redirect:/jobs/" + id;
        }
        if (jobPostService.apply(id, user.getId())) {
            log.info("공고 지원 성공 jobPostId={} userId={} username={}", id, user.getId(), user.getUsername());
            ra.addFlashAttribute("message", "지원이 완료되었습니다.");
        } else {
            log.info("공고 지원 불가(이미 지원 또는 기타) jobPostId={} userId={}", id, user.getId());
            ra.addFlashAttribute("message", "이미 지원한 공고이거나 지원할 수 없습니다.");
        }
        return "redirect:/jobs/" + id;
    }

    @GetMapping("/register")
    public String registerForm(Authentication auth, Model model, Locale locale) {
        model.addAttribute("menu", "register");
        boolean isEmployer = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_EMPLOYER".equals(a.getAuthority()));
        EmployerDto employer;
        if (isEmployer && auth != null) {
            UserDto user = userService.findByUsername(auth.getName());
            employer = user != null
                    ? EmployerDto.builder()
                    .name(user.getName())
                    .phone(user.getPhone())
                    .workplaceName(user.getWorkplaceName() != null ? user.getWorkplaceName() : "")
                    .address(user.getAddress() != null ? user.getAddress() : "")
                    .build()
                    : EmployerDto.builder().name("").phone("").workplaceName("").address("").build();
        } else {
            employer = EmployerDto.builder().name("").phone("").workplaceName("").address("").build();
        }
        model.addAttribute("employer", employer);
        model.addAttribute("employerAddressDisplay", employer != null ? resolveAddress(employer.getAddress(), locale) : "");
        model.addAttribute("isEmployer", isEmployer);
        String storeLogoUrl = null;
        if (isEmployer && auth != null) {
            UserDto u = userService.findByUsername(auth.getName());
            if (u != null) {
                UserFileDto logo = userFileMapper.findByUserIdAndFileType(u.getId(), "STORE_LOGO");
                if (logo != null && logo.getStoredName() != null) {
                    storeLogoUrl = "/files/" + logo.getStoredName();
                }
            }
        }
        model.addAttribute("storeLogoUrl", storeLogoUrl);
        model.addAttribute("job", new Object());
        return "job/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam("title") String title,
                           @RequestParam(value = "address", required = false) String address,
                           @RequestParam(value = "postingStartDate", required = false) String postingStartDate,
                           @RequestParam(value = "postingEndDate", required = false) String postingEndDate,
                           @RequestParam(value = "recruitCount", defaultValue = "1") int recruitCount,
                           @RequestParam("wageType") String wageType,
                           @RequestParam("wageAmount") int wageAmount,
                           @RequestParam("workStartDate") String workStartDate,
                           @RequestParam("workEndDate") String workEndDate,
                           @RequestParam("workStartTime") String workStartTime,
                           @RequestParam("workEndTime") String workEndTime,
                           @RequestParam(value = "breakStartTime", required = false) String breakStartTime,
                           @RequestParam(value = "breakEndTime", required = false) String breakEndTime,
                           @RequestParam(value = "workContent", required = false) String workContent,
                           @RequestParam(value = "qualification", required = false) String qualification,
                           @RequestParam(value = "precautions", required = false) String precautions,
                           @RequestParam(value = "workDays", required = false) List<String> workDays,
                           @RequestParam(value = "storeLogo", required = false) MultipartFile storeLogo,
                           Authentication auth,
                           RedirectAttributes ra) {
        UserDto user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login";

        if (storeLogo != null && !storeLogo.isEmpty()) {
            try {
                saveStoreLogo(user.getId(), storeLogo);
            } catch (IOException e) {
                log.error("공고등록 시 매장 로고 저장 실패 userId={}", user.getId(), e);
                ra.addFlashAttribute("error", "매장 사진 저장에 실패했습니다.");
            }
        }

        String workDaysStr = (workDays != null && !workDays.isEmpty())
                ? String.join(",", workDays) : null;

        String jobAddress = (address != null && !address.isBlank()) ? address : (user.getAddress() != null ? user.getAddress() : "");
        JobPostDto dto = JobPostDto.builder()
                .userId(user.getId())
                .title(title)
                .workplaceName(user.getWorkplaceName() != null ? user.getWorkplaceName() : "")
                .address(jobAddress)
                .addressDetail(user.getAddressDetail())
                .recruitCount(recruitCount)
                .workStartDate(parseDate(workStartDate))
                .workEndDate(parseDate(workEndDate))
                .workDays(workDaysStr)
                .workStartTime(parseTime(workStartTime))
                .workEndTime(parseTime(workEndTime))
                .breakStartTime(parseTime(breakStartTime))
                .breakEndTime(parseTime(breakEndTime))
                .wageType(wageType)
                .wageAmount(wageAmount)
                .postingStartDate(parseDate(postingStartDate))
                .postingEndDate(parseDate(postingEndDate))
                .workContent(workContent)
                .qualification(qualification)
                .precautions(precautions)
                .build();
        jobPostService.register(dto, null);
        return "redirect:/jobs";
    }

    private void saveStoreLogo(Long userId, MultipartFile file) throws IOException {
        userFileMapper.deleteByUserIdAndFileType(userId, "STORE_LOGO");
        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf('.'))
                : "";
        String storedName = UUID.randomUUID().toString() + ext;
        Path dir = Paths.get(uploadPath);
        Files.createDirectories(dir);
        Path target = dir.resolve(storedName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        UserFileDto fileDto = UserFileDto.builder()
                .userId(userId)
                .fileType("STORE_LOGO")
                .originalName(originalFilename != null ? originalFilename : storedName)
                .storedName(storedName)
                .filePath(target.toAbsolutePath().toString())
                .build();
        userFileMapper.insert(fileDto);
    }

    private static LocalDate parseDate(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static LocalTime parseTime(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalTime.parse(s);
        } catch (Exception e) {
            return null;
        }
    }
}
