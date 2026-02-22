package com.blog.controller;

import com.blog.domain.UserDto;
import com.blog.domain.UserFileDto;
import com.blog.mapper.UserFileMapper;
import com.blog.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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
import java.util.UUID;

// 인증 관련 컨트롤러: /login 로그인 페이지, /register 회원가입 폼, POST /register 회원가입 처리 (근로자 이력서 저장)
@Controller
@RequiredArgsConstructor
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;
    private final UserFileMapper userFileMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            @RequestParam(value = "registered", required = false) String registered,
                            Model model) {
        if (error != null) {
            model.addAttribute("errorMsg", "아이디 또는 비밀번호가 올바르지 않습니다.");
        }
        if (logout != null) {
            model.addAttribute("logoutMsg", "로그아웃되었습니다.");
        }
        if (registered != null) {
            model.addAttribute("registeredMsg", "회원가입이 완료되었습니다. 로그인해 주세요.");
        }
        model.addAttribute("oauthGoogleEnabled", false);
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam("username") String username,
                           @RequestParam("password") String password,
                           @RequestParam("name") String name,
                           @RequestParam("email") String email,
                           @RequestParam("phone") String phone,
                           @RequestParam("roleType") String roleType,
                           @RequestParam(value = "workplaceName", required = false) String workplaceName,
                           @RequestParam(value = "businessNumber", required = false) String businessNumber,
                           @RequestParam(value = "address", required = false) String address,
                           @RequestParam(value = "addressDetail", required = false) String addressDetail,
                           @RequestParam(value = "bankName", required = false) String bankName,
                           @RequestParam(value = "accountNumber", required = false) String accountNumber,
                           @RequestParam(value = "accountHolder", required = false) String accountHolder,
                           @RequestParam(value = "resumeFile", required = false) MultipartFile resumeFile,
                           @RequestParam(value = "storeLogo", required = false) MultipartFile storeLogo,
                           RedirectAttributes ra) {
        try {
            UserDto dto = UserDto.builder()
                    .username(username)
                    .password(password)
                    .name(name)
                    .email(email)
                    .phone(phone)
                    .roleType(roleType)
                    .workplaceName(workplaceName)
                    .businessNumber(businessNumber)
                    .address(address)
                    .addressDetail(addressDetail)
                    .bankName(bankName)
                    .accountNumber(accountNumber)
                    .accountHolder(accountHolder)
                    .build();
            Long userId = userService.register(dto);

            if ("WORKER".equals(roleType) && resumeFile != null && !resumeFile.isEmpty()) {
                saveResumeFile(userId, resumeFile);
            }
            if ("EMPLOYER".equals(roleType) && storeLogo != null && !storeLogo.isEmpty()) {
                saveStoreLogo(userId, storeLogo);
            }

            log.info("회원가입 성공 username={} roleType={} userId={}", username, roleType, userId);
            ra.addFlashAttribute("message", "가입이 완료되었습니다. 로그인해 주세요.");
            return "redirect:/login?registered=true";
        } catch (IllegalArgumentException e) {
            log.warn("회원가입 실패 username={} error={}", username, e.getMessage());
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        } catch (IOException e) {
            log.error("회원가입 이력서 저장 실패 username={}", username, e);
            ra.addFlashAttribute("error", "이력서 파일 저장에 실패했습니다.");
            return "redirect:/register";
        }
    }

    private void saveResumeFile(Long userId, MultipartFile file) throws IOException {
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
                .fileType("RESUME")
                .originalName(originalFilename != null ? originalFilename : storedName)
                .storedName(storedName)
                .filePath(target.toAbsolutePath().toString())
                .build();
        userFileMapper.insert(fileDto);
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
}
