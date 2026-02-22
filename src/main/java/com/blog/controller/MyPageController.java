package com.blog.controller;

import com.blog.domain.ApplicantDto;
import com.blog.domain.MyApplicationDto;
import com.blog.domain.MyJobPostDto;
import com.blog.domain.UserDto;
import com.blog.domain.UserFileDto;
import com.blog.mapper.UserFileMapper;
import com.blog.service.JobPostService;
import com.blog.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

@RequestMapping("/mypage")
@Controller
@RequiredArgsConstructor
public class MyPageController {

    private static final Logger log = LoggerFactory.getLogger(MyPageController.class);

    private final UserService userService;
    private final JobPostService jobPostService;
    private final UserFileMapper userFileMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("M/d (E)", Locale.KOREAN);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    // 마이페이지 메인 (메뉴)
    @GetMapping
    public String index(Authentication auth, Model model) {
        if (auth == null) return "redirect:/login";
        model.addAttribute("menu", "mypage");
        return "mypage/index";
    }

    // 개인정보 수정 폼
    @GetMapping("/edit")
    public String editForm(Authentication auth, Model model) {
        if (auth == null) return "redirect:/login";
        UserDto user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login";
        String storeLogoUrl = null;
        if ("EMPLOYER".equals(user.getRoleType())) {
            UserFileDto logo = userFileMapper.findByUserIdAndFileType(user.getId(), "STORE_LOGO");
            if (logo != null && logo.getStoredName() != null) {
                storeLogoUrl = "/files/" + logo.getStoredName();
            }
        }
        model.addAttribute("menu", "mypage");
        model.addAttribute("user", user);
        model.addAttribute("storeLogoUrl", storeLogoUrl);
        return "mypage/edit";
    }

    @PostMapping
    public String update(@RequestParam("name") String name,
                         @RequestParam("email") String email,
                         @RequestParam("phone") String phone,
                         @RequestParam(value = "password", required = false) String password,
                         @RequestParam(value = "workplaceName", required = false) String workplaceName,
                         @RequestParam(value = "businessNumber", required = false) String businessNumber,
                         @RequestParam(value = "address", required = false) String address,
                         @RequestParam(value = "addressDetail", required = false) String addressDetail,
                         @RequestParam(value = "bankName", required = false) String bankName,
                         @RequestParam(value = "accountNumber", required = false) String accountNumber,
                         @RequestParam(value = "accountHolder", required = false) String accountHolder,
                         @RequestParam(value = "storeLogo", required = false) MultipartFile storeLogo,
                         Authentication auth,
                         RedirectAttributes ra) {
        if (auth == null) return "redirect:/login";
        UserDto user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login";

        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(password);
        user.setWorkplaceName(workplaceName);
        user.setBusinessNumber(businessNumber);
        user.setAddress(address);
        user.setAddressDetail(addressDetail);
        user.setBankName(bankName);
        user.setAccountNumber(accountNumber);
        user.setAccountHolder(accountHolder);

        userService.update(user);

        if ("EMPLOYER".equals(user.getRoleType()) && storeLogo != null && !storeLogo.isEmpty()) {
            try {
                saveStoreLogo(user.getId(), storeLogo);
            } catch (IOException e) {
                log.error("매장 로고 저장 실패 userId={}", user.getId(), e);
                ra.addFlashAttribute("error", "매장 사진 저장에 실패했습니다.");
            }
        }

        log.info("마이페이지 개인정보 수정 username={}", auth.getName());
        ra.addFlashAttribute("message", "mypage.updated");
        return "redirect:/mypage/edit";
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

    // 지원 목록
    @GetMapping("/applications")
    public String applications(Authentication auth, Model model) {
        if (auth == null) return "redirect:/login";
        UserDto user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login";
        List<MyApplicationDto> list = jobPostService.getMyApplications(user.getId());
        List<ApplicationView> views = list.stream().map(this::toApplicationView).collect(Collectors.toList());
        model.addAttribute("menu", "mypage");
        model.addAttribute("applications", views);
        return "mypage/applications";
    }

    // 근무이력 목록
    @GetMapping("/work-history")
    public String workHistory(Authentication auth, Model model) {
        if (auth == null) return "redirect:/login";
        UserDto user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login";
        List<MyApplicationDto> list = jobPostService.getMyWorkHistory(user.getId());
        List<ApplicationView> views = list.stream().map(this::toApplicationView).collect(Collectors.toList());
        model.addAttribute("menu", "mypage");
        model.addAttribute("workHistory", views);
        return "mypage/work-history";
    }

    // 채용자: 지원자 목록 (내 공고 목록)
    @GetMapping("/applicants")
    public String applicantsList(Authentication auth, Model model, RedirectAttributes ra) {
        if (auth == null) return "redirect:/login";
        UserDto user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login";
        boolean isEmployer = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_EMPLOYER".equals(a.getAuthority()) || "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isEmployer) {
            ra.addFlashAttribute("message", "채용자만 이용할 수 있습니다.");
            return "redirect:/mypage";
        }
        List<MyJobPostDto> myPosts = jobPostService.getMyJobPosts(user.getId());
        model.addAttribute("menu", "mypage");
        model.addAttribute("myJobPosts", myPosts);
        return "mypage/applicants";
    }

    // 채용자: 특정 공고의 지원자 상세
    @GetMapping("/applicants/{jobId}")
    public String applicantsDetail(@PathVariable("jobId") Long jobId, Authentication auth, Model model, RedirectAttributes ra) {
        if (auth == null) return "redirect:/login";
        UserDto user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login";
        if (!jobPostService.isOwnerOfJob(jobId, user.getId())) {
            ra.addFlashAttribute("message", "해당 공고에 대한 권한이 없습니다.");
            return "redirect:/mypage/applicants";
        }
        List<ApplicantDto> applicants = jobPostService.getApplicantsForJob(jobId, user.getId());
        MyJobPostDto job = jobPostService.getMyJobPosts(user.getId()).stream()
                .filter(j -> j.getId().equals(jobId))
                .findFirst()
                .orElse(null);
        model.addAttribute("menu", "mypage");
        model.addAttribute("jobId", jobId);
        model.addAttribute("jobTitle", job != null ? job.getTitle() : "");
        model.addAttribute("applicants", applicants);
        return "mypage/applicants-detail";
    }

    // 채용자: 지원자 1명 상세 (지원자 정보 + 선택하기)
    @GetMapping("/applicants/{jobId}/applicant/{applicationId}")
    public String applicantDetail(@PathVariable("jobId") Long jobId, @PathVariable("applicationId") Long applicationId,
                                  Authentication auth, Model model, RedirectAttributes ra) {
        if (auth == null) return "redirect:/login";
        UserDto user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login";
        if (!jobPostService.isOwnerOfJob(jobId, user.getId())) {
            ra.addFlashAttribute("message", "해당 공고에 대한 권한이 없습니다.");
            return "redirect:/mypage/applicants";
        }
        ApplicantDto applicant = jobPostService.getApplicantDetail(applicationId, jobId, user.getId());
        if (applicant == null) {
            ra.addFlashAttribute("message", "지원자를 찾을 수 없습니다.");
            return "redirect:/mypage/applicants/" + jobId;
        }
        MyJobPostDto job = jobPostService.getMyJobPosts(user.getId()).stream()
                .filter(j -> j.getId().equals(jobId))
                .findFirst()
                .orElse(null);
        model.addAttribute("menu", "mypage");
        model.addAttribute("jobId", jobId);
        model.addAttribute("jobTitle", job != null ? job.getTitle() : "");
        model.addAttribute("applicant", applicant);
        return "mypage/applicant-detail";
    }

    // 채용자: 지원자 선택(근무확정) — 선택한 사람 APPROVED, 나머지 REJECTED
    @PostMapping("/applicants/{jobId}/select/{applicationId}")
    public String selectApplicant(@PathVariable("jobId") Long jobId, @PathVariable("applicationId") Long applicationId,
                                  Authentication auth, RedirectAttributes ra) {
        if (auth == null) return "redirect:/login";
        UserDto user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login";
        if (!jobPostService.selectApplicant(jobId, applicationId, user.getId())) {
            ra.addFlashAttribute("message", "선택 처리에 실패했습니다.");
            return "redirect:/mypage/applicants/" + jobId;
        }
        ra.addFlashAttribute("message", "mypage.applicants.selected"); // 근무확정 메시지가 지원자에게 전달됩니다
        return "redirect:/mypage/applicants/" + jobId;
    }

    private ApplicationView toApplicationView(MyApplicationDto a) {
        String workDateStr = a.getWorkStartDate() != null && a.getWorkEndDate() != null
                ? a.getWorkStartDate().format(DATE_FMT) + " ~ " + a.getWorkEndDate().format(DATE_FMT)
                : "";
        String workTimeStr = a.getWorkStartTime() != null && a.getWorkEndTime() != null
                ? a.getWorkStartTime().format(TIME_FMT) + " ~ " + a.getWorkEndTime().format(TIME_FMT)
                : "";
        String wageStr = "DAILY".equals(a.getWageType())
                ? "일급 " + (a.getWageAmount() != null ? String.format("%,d", a.getWageAmount()) : "") + "엔"
                : "시급 " + (a.getWageAmount() != null ? String.format("%,d", a.getWageAmount()) : "") + "엔";
        return new ApplicationView(
                a.getApplicationId(),
                a.getJobPostId(),
                a.getWorkplaceName(),
                a.getTitle(),
                workDateStr,
                workTimeStr,
                wageStr,
                a.getStatus(),
                a.getAppliedAt() != null ? a.getAppliedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : ""
        );
    }

    // 뷰용 간단 DTO
    public record ApplicationView(
            Long applicationId,
            Long jobPostId,
            String workplaceName,
            String title,
            String workDateStr,
            String workTimeStr,
            String wageStr,
            String status,
            String appliedAt
    ) {}
}
