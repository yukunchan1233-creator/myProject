package com.blog.controller.admin;

import com.blog.domain.MemberDto;
import com.blog.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminMemberController {

    private final UserService userService;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @GetMapping("/members")
    public String list(Model model) {
        List<MemberDto> members = userService.findAll().stream()
                .map(u -> MemberDto.builder()
                        .id(u.getId())
                        .username(u.getUsername())
                        .name(u.getName())
                        .roleType(u.getRoleType())
                        .createdAtStr(u.getCreatedAt() != null ? u.getCreatedAt().format(FMT) : "")
                        .enabled(Boolean.TRUE.equals(u.getEnabled()))
                        .build())
                .collect(Collectors.toList());
        model.addAttribute("members", members);
        return "admin/members/list";
    }
}
