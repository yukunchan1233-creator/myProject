package com.blog.controller;

import com.blog.domain.CommunityCommentDto;
import com.blog.domain.CommunityPostDto;
import com.blog.domain.UserDto;
import com.blog.service.CommunityService;
import com.blog.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// 커뮤니티 컨트롤러 (디시 스타일): 채용자갤 EMPLOYER, 구직자갤 WORKER, 익명 게시/댓글
@Controller
@RequestMapping("/community")
@RequiredArgsConstructor
public class CommunityController {

    private final CommunityService communityService;
    private final UserService userService;

    private static boolean isEmployer(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_EMPLOYER".equals(a.getAuthority()));
    }

    private static boolean isWorker(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_WORKER".equals(a.getAuthority()) || "ROLE_USER".equals(a.getAuthority()));
    }

    private static boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    // 커뮤니티 메인 - 역할별 갤러리 선택 (로그인 필수)
    @GetMapping
    public String index(Authentication auth, Model model, RedirectAttributes ra) {
        model.addAttribute("menu", "community");
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }
        boolean employer = isEmployer(auth);
        boolean worker = isWorker(auth);
        boolean admin = isAdmin(auth);
        if (!employer && !worker && !admin) {
            ra.addFlashAttribute("message", "커뮤니티 이용을 위해서는 구직자 또는 채용자로 로그인해 주세요.");
            return "redirect:/";
        }
        model.addAttribute("canAccessEmployer", employer || admin);
        model.addAttribute("canAccessWorker", worker || admin);
        return "community/index";
    }

    // 채용자 갤러리 목록
    @GetMapping("/employer")
    public String employerList(Authentication auth, Model model, RedirectAttributes ra) {
        model.addAttribute("menu", "community");
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login?from=community";
        }
        if (!isEmployer(auth) && !isAdmin(auth)) {
            ra.addFlashAttribute("message", "채용자 커뮤니티는 채용자 회원만 이용할 수 있습니다.");
            return "redirect:/community";
        }
        model.addAttribute("galleryName", "채용자 커뮤니티");
        model.addAttribute("galleryCode", "employer");
        List<CommunityPostDto> posts = communityService.getPostList("EMPLOYER");
        model.addAttribute("posts", posts);
        return "community/list";
    }

    // 구직자 갤러리 목록
    @GetMapping("/worker")
    public String workerList(Authentication auth, Model model, RedirectAttributes ra) {
        model.addAttribute("menu", "community");
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login?from=community";
        }
        if (!isWorker(auth) && !isAdmin(auth)) {
            ra.addFlashAttribute("message", "구직자 커뮤니티는 구직자 회원만 이용할 수 있습니다.");
            return "redirect:/community";
        }
        model.addAttribute("galleryName", "구직자 커뮤니티");
        model.addAttribute("galleryCode", "worker");
        List<CommunityPostDto> posts = communityService.getPostList("WORKER");
        model.addAttribute("posts", posts);
        return "community/list";
    }

    // 글쓰기 폼 (상세 매핑보다 위에 두어 /write 가 id로 잡히지 않도록)
    @GetMapping("/{galleryCode}/write")
    public String writeForm(@PathVariable("galleryCode") String galleryCode, Authentication auth,
                            Model model, RedirectAttributes ra) {
        model.addAttribute("menu", "community");
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login?from=community";
        }
        if ("employer".equals(galleryCode) && !isEmployer(auth) && !isAdmin(auth)) {
            ra.addFlashAttribute("message", "채용자 커뮤니티는 채용자 회원만 이용할 수 있습니다.");
            return "redirect:/community";
        }
        if ("worker".equals(galleryCode) && !isWorker(auth) && !isAdmin(auth)) {
            ra.addFlashAttribute("message", "구직자 커뮤니티는 구직자 회원만 이용할 수 있습니다.");
            return "redirect:/community";
        }
        model.addAttribute("galleryCode", galleryCode);
        model.addAttribute("galleryName", "employer".equals(galleryCode) ? "채용자 커뮤니티" : "구직자 커뮤니티");
        return "community/write";
    }

    // 글쓰기 등록
    @PostMapping("/{galleryCode}/write")
    public String write(@PathVariable("galleryCode") String galleryCode,
                        @RequestParam("title") String title, @RequestParam("content") String content,
                        Authentication auth, RedirectAttributes ra) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login?from=community";
        }
        if ("employer".equals(galleryCode) && !isEmployer(auth) && !isAdmin(auth)) {
            ra.addFlashAttribute("message", "채용자 커뮤니티는 채용자 회원만 이용할 수 있습니다.");
            return "redirect:/community";
        }
        if ("worker".equals(galleryCode) && !isWorker(auth) && !isAdmin(auth)) {
            ra.addFlashAttribute("message", "구직자 커뮤니티는 구직자 회원만 이용할 수 있습니다.");
            return "redirect:/community";
        }
        UserDto user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login?from=community";
        String type = "employer".equals(galleryCode) ? "EMPLOYER" : "WORKER";
        Long postId = communityService.writePost(type, title, content, user.getId());
        ra.addFlashAttribute("message", "글이 등록되었습니다.");
        return "redirect:/community/" + galleryCode + "/" + postId;
    }

    // 게시글 상세 (숫자 id만 매칭되도록 글쓰기 매핑 아래에 둠)
    @GetMapping("/{galleryCode}/{id}")
    public String detail(@PathVariable("galleryCode") String galleryCode, @PathVariable("id") Long id,
                         Authentication auth, Model model, RedirectAttributes ra) {
        model.addAttribute("menu", "community");
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login?from=community";
        }
        String type = "employer".equals(galleryCode) ? "EMPLOYER" : "WORKER";
        if ("employer".equals(galleryCode) && !isEmployer(auth) && !isAdmin(auth)) {
            ra.addFlashAttribute("message", "채용자 커뮤니티는 채용자 회원만 이용할 수 있습니다.");
            return "redirect:/community";
        }
        if ("worker".equals(galleryCode) && !isWorker(auth) && !isAdmin(auth)) {
            ra.addFlashAttribute("message", "구직자 커뮤니티는 구직자 회원만 이용할 수 있습니다.");
            return "redirect:/community";
        }
        CommunityPostDto post = communityService.getPostDetail(id, type);
        if (post == null) return "redirect:/community/" + galleryCode;
        List<CommunityCommentDto> comments = communityService.getComments(id);
        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("galleryCode", galleryCode);
        model.addAttribute("galleryName", "employer".equals(galleryCode) ? "채용자 커뮤니티" : "구직자 커뮤니티");
        return "community/detail";
    }

    // 댓글 등록
    @PostMapping("/{galleryCode}/{id}/comment")
    public String addComment(@PathVariable("galleryCode") String galleryCode, @PathVariable("id") Long id,
                             @RequestParam("content") String content, Authentication auth, RedirectAttributes ra) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login?from=community";
        }
        if ("employer".equals(galleryCode) && !isEmployer(auth) && !isAdmin(auth)) {
            ra.addFlashAttribute("message", "채용자 커뮤니티는 채용자 회원만 이용할 수 있습니다.");
            return "redirect:/community";
        }
        if ("worker".equals(galleryCode) && !isWorker(auth) && !isAdmin(auth)) {
            ra.addFlashAttribute("message", "구직자 커뮤니티는 구직자 회원만 이용할 수 있습니다.");
            return "redirect:/community";
        }
        UserDto user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login?from=community";
        communityService.addComment(id, content, user.getId());
        ra.addFlashAttribute("message", "댓글이 등록되었습니다.");
        return "redirect:/community/" + galleryCode + "/" + id;
    }
}
