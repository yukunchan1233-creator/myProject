package com.blog.controller.admin;

import com.blog.service.BlogService;
import com.blog.service.JobPostService;
import com.blog.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminHomeController {

    private final UserService userService;
    private final JobPostService jobPostService;
    private final BlogService blogService;

    @GetMapping
    public String dashboard(Model model) {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("totalMembers", userService.count());
        stats.put("totalJobs", jobPostService.count());
        stats.put("totalComments", blogService.countComments());
        stats.put("todayMembers", 0);
        model.addAttribute("stats", stats);
        return "admin/dashboard";
    }
}
