package com.blog.controller;

import com.blog.domain.JobDto;
import com.blog.service.JobPostService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

// 메인 페이지
@Controller
@RequiredArgsConstructor
public class HomeController {

    private final JobPostService jobPostService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping("/")
    public String index(Model model, Locale locale) throws JsonProcessingException {
        model.addAttribute("menu", "home");
        model.addAttribute("title", "급구 - 당일알바");
        List<JobDto> recentJobs = jobPostService.getList(null, null, null, null, locale);
        model.addAttribute("recentJobs", recentJobs);
        // 지도용: 구별 공고 - address 또는 workplaceName(일본어)로 매칭
        // 매칭 실패한 공고는 신주쿠에 표시 (사용자 경험 개선)
        Map<String, List<JobDto>> jobsByRegion = new HashMap<>();
        String[] wards = {"신주쿠","시부야","미나토","주오","지요다","다이토","시나가와","메구로","오타","세타가야","나카노","스기나미","도시마","분쿄","이타바시","네리마","기타","아라카와","스미다","고토","아다치","가쓰시카","에도가와"};
        Map<String, String> wardToJa = wardToJapaneseMap();
        for (String w : wards) {
            String ja = wardToJa.get(w);
            List<JobDto> jobsInWard = recentJobs.stream()
                    .filter(j -> isJobInWard(j, w, ja))
                    .collect(Collectors.toList());
            jobsByRegion.put(w, jobsInWard);
        }
        // 매칭 안된 공고가 있으면 신주쿠에 추가 (workplaceName에 新宿 있음 등)
        List<JobDto> unmatched = recentJobs.stream()
                .filter(j -> !anyWardMatches(j, wards, wardToJa))
                .collect(Collectors.toList());
        if (!unmatched.isEmpty()) {
            List<JobDto> shinjuku = new java.util.ArrayList<>(jobsByRegion.getOrDefault("신주쿠", java.util.Collections.emptyList()));
            shinjuku.addAll(unmatched);
            jobsByRegion.put("신주쿠", shinjuku);
        }
        model.addAttribute("jobsByRegion", jobsByRegion);
        Map<String, List<Map<String, Object>>> simpleMap = new HashMap<>();
        jobsByRegion.forEach((k, v) -> simpleMap.put(k, v.stream().map(j -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", j.getId());
            m.put("workplaceName", j.getWorkplaceName());
            m.put("workDateStr", j.getWorkDateStr());
            m.put("workTimeStr", j.getWorkTimeStr());
            m.put("wageStr", j.getWageStr());
            return m;
        }).collect(Collectors.toList())));
        model.addAttribute("jobsByRegionJson", objectMapper.writeValueAsString(simpleMap));
        return "index";
    }

    // 구명 한글 -> 일본어(한자) 매핑 (workplaceName 매칭용)
    private static Map<String, String> wardToJapaneseMap() {
        Map<String, String> m = new HashMap<>();
        m.put("신주쿠", "新宿"); m.put("시부야", "渋谷"); m.put("미나토", "港"); m.put("주오", "中央");
        m.put("지요다", "千代田"); m.put("다이토", "台東"); m.put("시나가와", "品川"); m.put("메구로", "目黒");
        m.put("오타", "大田"); m.put("세타가야", "世田谷"); m.put("나카노", "中野"); m.put("스기나미", "杉並");
        m.put("도시마", "豊島"); m.put("분쿄", "文京"); m.put("이타바시", "板橋"); m.put("네리마", "練馬");
        m.put("기타", "北"); m.put("아라카와", "荒川"); m.put("스미다", "墨田"); m.put("고토", "江東");
        m.put("아다치", "足立"); m.put("가쓰시카", "葛飾"); m.put("에도가와", "江戸川");
        return m;
    }

    private static boolean isJobInWard(JobDto j, String wardKr, String wardJa) {
        String addr = j.getAddress() != null ? j.getAddress() : "";
        String workplace = j.getWorkplaceName() != null ? j.getWorkplaceName() : "";
        return (addr.equals(wardKr) || addr.contains(wardKr))
                || (wardJa != null && (addr.contains(wardJa) || workplace.contains(wardJa)));
    }

    private static boolean anyWardMatches(JobDto j, String[] wards, Map<String, String> wardToJa) {
        for (String w : wards) {
            if (isJobInWard(j, w, wardToJa.get(w))) return true;
        }
        return false;
    }
}
