package com.campus.launch.controller;

import com.campus.launch.common.*;
import com.campus.launch.mapper.PlatformMapper;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final PlatformMapper mapper;

    public PublicController(PlatformMapper mapper) {
        this.mapper = mapper;
    }

    @GetMapping("/home")
    public ApiResponse<Map<String,Object>> home() {
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("banners", mapper.banners());
        data.put("categories", mapper.categories());
        data.put("featuredProjects", mapper.featuredProjects(6));
        data.put("competitions", mapper.competitions().stream().limit(4).toList());
        data.put("announcements", mapper.announcements().stream().limit(4).toList());
        data.put("promotions", mapper.promotions().stream().limit(3).toList());
        data.put("stats", Map.of(
            "projects", mapper.countProjects(null, null, null),
            "questions", mapper.countQuestions(),
            "students", 6,
            "competitions", mapper.competitions().size()
        ));
        return ApiResponse.ok(data);
    }

    @GetMapping("/categories")
    public ApiResponse<List<Map<String,Object>>> categories() {
        return ApiResponse.ok(mapper.categories());
    }

    @GetMapping("/projects")
    public ApiResponse<PageResult<Map<String,Object>>> projects(
        @RequestParam(required=false) Long categoryId,
        @RequestParam(required=false) String keyword,
        @RequestParam(required=false) String stage,
        @RequestParam(defaultValue="1") int page,
        @RequestParam(defaultValue="9") int size
    ) {
        page = Math.max(1, page);
        size = Math.min(50, Math.max(1, size));
        List<Map<String,Object>> items = mapper.projects(categoryId, keyword, stage, (page - 1) * size, size);
        return ApiResponse.ok(new PageResult<>(items, mapper.countProjects(categoryId, keyword, stage), page, size));
    }

    @GetMapping("/projects/{id}")
    public ApiResponse<Map<String,Object>> project(@PathVariable Long id) {
        Map<String,Object> project = mapper.project(id);
        if (project == null) throw new AppException(404, "项目不存在或尚未公开");
        mapper.incrementProjectView(id);
        project.put("members", mapper.projectMembers(id));
        return ApiResponse.ok(project);
    }

    @GetMapping("/competitions")
    public ApiResponse<List<Map<String,Object>>> competitions() {
        return ApiResponse.ok(mapper.competitions());
    }

    @GetMapping("/announcements")
    public ApiResponse<List<Map<String,Object>>> announcements() {
        return ApiResponse.ok(mapper.announcements());
    }

    @GetMapping("/announcements/{id}")
    public ApiResponse<Map<String,Object>> announcement(@PathVariable Long id) {
        Map<String,Object> item = mapper.announcement(id);
        if (item == null) throw new AppException(404, "公告不存在");
        return ApiResponse.ok(item);
    }

    @GetMapping("/promotions")
    public ApiResponse<List<Map<String,Object>>> promotions() {
        return ApiResponse.ok(mapper.promotions());
    }

    @GetMapping("/promotions/{id}")
    public ApiResponse<Map<String,Object>> promotion(@PathVariable Long id) {
        Map<String,Object> item = mapper.promotion(id);
        if (item == null) throw new AppException(404, "宣传内容不存在");
        return ApiResponse.ok(item);
    }

    @GetMapping("/questions")
    public ApiResponse<PageResult<Map<String,Object>>> questions(
        @RequestParam(defaultValue="1") int page,
        @RequestParam(defaultValue="10") int size
    ) {
        page = Math.max(1, page);
        size = Math.min(50, Math.max(1, size));
        return ApiResponse.ok(new PageResult<>(mapper.questions((page - 1) * size, size), mapper.countQuestions(), page, size));
    }

    @GetMapping("/questions/{id}")
    public ApiResponse<Map<String,Object>> question(@PathVariable Long id) {
        Map<String,Object> question = mapper.question(id);
        if (question == null) throw new AppException(404, "问题不存在");
        mapper.incrementQuestionView(id);
        question.put("answers", mapper.answers(id));
        return ApiResponse.ok(question);
    }
}
