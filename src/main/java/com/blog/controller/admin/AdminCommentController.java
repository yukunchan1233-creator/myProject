package com.blog.controller.admin;

import com.blog.domain.CommentDto;
import com.blog.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminCommentController {

    private static final Logger log = LoggerFactory.getLogger(AdminCommentController.class);

    private final BlogService blogService;

    @GetMapping("/comments")
    public String list(Model model) {
        List<CommentDto> comments = blogService.getCommentsForAdmin();
        model.addAttribute("comments", comments);
        return "admin/comments/list";
    }

    @PostMapping("/comments/{id}/delete")
    public String delete(@PathVariable("id") Long id, Authentication auth, RedirectAttributes ra) {
        blogService.deleteComment(id);
        log.info("관리자 댓글 삭제 commentId={} admin={}", id, auth != null ? auth.getName() : "anonymous");
        ra.addFlashAttribute("msg", "삭제되었습니다.");
        return "redirect:/admin/comments";
    }
}
