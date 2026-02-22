package com.blog.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// 사용자 자연어를 조건(지역, 기간, 키워드)으로 추출 (OpenAI)
@Service
@RequiredArgsConstructor
public class JobSearchAiService {

    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";
    private static final String SYSTEM_PROMPT =
            "당신은 파서입니다. 도쿄 당일 알바를 찾는 사용자의 한국어 또는 일본어 입력에서 다음만 추출하세요.\n"
            + "- region: 다음 중 하나만 사용. 없으면 빈 문자열. 신주쿠,시부야,미나토,주오,지요다,다이토,시나가와,메구로,오타,세타가야,나카노,스기나미,도시마,분쿄,이타바시,네리마,기타,아라카와,스미다,고토,아다치,가쓰시카,에도가와 (일본어 新宿→신주쿠 등으로 변환)\n"
            + "- workStartDate: 희망 근무 시작일 YYYY-MM-DD. 없으면 빈 문자열.\n"
            + "- workEndDate: 희망 근무 종료일 YYYY-MM-DD. 없으면 빈 문자열. **요일만 말한 경우(예: 월요일, 月曜日) 그 요일의 날짜 하나만 workStartDate와 workEndDate에 같은 값으로 넣으세요.**\n"
            + "- workDays: 희망 요일이 하나만 명시된 경우에만. 월요일/月曜→\"월\", 화요일/火曜→\"화\", 수요일/水曜→\"수\", 목요일/木曜→\"목\", 금요일/金曜→\"금\", 토요일/土曜→\"토\", 일요일/日曜→\"일\". 여러 요일이면 쉼표로 이어서(예: \"월,화\"). 없으면 빈 문자열.\n"
            + "- keywords: 업무/경력 키워드 문자열 배열 (예: 물류, 재고, 경비). 최대 5개. 없으면 빈 배열.\n"
            + "오늘 날짜는 2025-02-19입니다. '다음 주', '이번 주', '来週' 등은 이에 맞춰 YYYY-MM-DD로 변환하세요.\n"
            + "다른 설명 없이 JSON만 출력하세요. 예: {\"region\":\"\",\"workStartDate\":\"2025-02-24\",\"workEndDate\":\"2025-02-24\",\"workDays\":\"월\",\"keywords\":[]}";

    @Value("${openai.api-key:}")
    private String apiKey;

    @Value("${openai.model:gpt-4o-mini}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AiSearchCondition extractCondition(String userQuery) {
        if (apiKey == null || apiKey.isBlank()) {
            return AiSearchCondition.empty();
        }
        if (userQuery == null || userQuery.isBlank()) {
            return AiSearchCondition.empty();
        }
        try {
            String jsonBody = buildRequestBody(userQuery);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    OPENAI_URL,
                    HttpMethod.POST,
                    entity,
                    String.class
            );
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return parseContent(response.getBody());
            }
        } catch (Exception e) {
            // 로그 후 빈 조건 반환
        }
        return AiSearchCondition.empty();
    }

    private String buildRequestBody(String userQuery) throws Exception {
        return objectMapper.writeValueAsString(java.util.Map.of(
                "model", model,
                "messages", java.util.List.of(
                        java.util.Map.of("role", "system", "content", SYSTEM_PROMPT),
                        java.util.Map.of("role", "user", "content", userQuery)
                )
        ));
    }

    private AiSearchCondition parseContent(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode choices = root.path("choices");
            if (choices.isEmpty()) return AiSearchCondition.empty();
            String content = choices.get(0).path("message").path("content").asText("").trim();
            if (content.isEmpty()) return AiSearchCondition.empty();
            JsonNode node = objectMapper.readTree(content);
            String region = node.path("region").asText("");
            String workStartDate = node.path("workStartDate").asText("");
            String workEndDate = node.path("workEndDate").asText("");
            String workDays = node.path("workDays").asText("");
            List<String> keywords = new ArrayList<>();
            node.path("keywords").forEach(k -> keywords.add(k.asText()));
            return new AiSearchCondition(region, workStartDate, workEndDate, workDays, keywords);
        } catch (Exception e) {
            return AiSearchCondition.empty();
        }
    }

    public static class AiSearchCondition {
        private final String region;
        private final String workStartDate;
        private final String workEndDate;
        private final String workDays;
        private final List<String> keywords;

        public AiSearchCondition(String region, String workStartDate, String workEndDate, String workDays, List<String> keywords) {
            this.region = region != null ? region.trim() : "";
            this.workStartDate = workStartDate != null ? workStartDate.trim() : "";
            this.workEndDate = workEndDate != null ? workEndDate.trim() : "";
            this.workDays = workDays != null ? workDays.trim() : "";
            this.keywords = keywords != null ? keywords : Collections.emptyList();
        }

        public static AiSearchCondition empty() {
            return new AiSearchCondition("", "", "", "", Collections.emptyList());
        }

        public String getRegion() { return region; }
        public String getWorkStartDate() { return workStartDate; }
        public String getWorkEndDate() { return workEndDate; }
        public String getWorkDays() { return workDays; }
        public List<String> getKeywords() { return keywords; }
    }
}
