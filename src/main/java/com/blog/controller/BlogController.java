package com.blog.controller;

import com.blog.domain.BlogDto;
import com.blog.domain.CommentDto;
import com.blog.domain.CommentPostDto;
import com.blog.domain.BlogPostDto;
import com.blog.service.BlogService;
import com.blog.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 블로그 컨트롤러
@Controller
@RequestMapping("/blog")
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;
    private final UserService userService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("menu", "blog");
        List<BlogDto> posts = blogService.getList();
        model.addAttribute("posts", posts);
        return "blog/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("menu", "blog");
        BlogDto post = blogService.getDetail(id);
        model.addAttribute("post", post);
        List<CommentDto> comments = blogService.getComments(id);
        model.addAttribute("comments", comments);
        return "blog/detail";
    }

    @PostMapping("/{id}/comment")
    public String addComment(@PathVariable("id") Long id, @RequestParam("content") String content, Authentication auth) {
        if (auth == null) return "redirect:/login";
        var user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login";
        blogService.addComment(CommentPostDto.builder()
                .blogId(id)
                .userId(user.getId())
                .content(content)
                .build());
        return "redirect:/blog/" + id;
    }

    @GetMapping("/write")
    public String writeForm(Model model) {
        model.addAttribute("menu", "blog");
        return "blog/write";
    }

    @PostMapping("/write")
    public String write(@RequestParam("title") String title, @RequestParam("content") String content, Authentication auth) {
        if (auth == null) return "redirect:/login";
        var user = userService.findByUsername(auth.getName());
        if (user == null) return "redirect:/login";
        blogService.write(BlogPostDto.builder()
                .userId(user.getId())
                .title(title)
                .content(content)
                .build());
        return "redirect:/blog";
    }
}
