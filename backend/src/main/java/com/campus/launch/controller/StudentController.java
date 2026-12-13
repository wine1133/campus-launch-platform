package com.campus.launch.controller;

import com.campus.launch.common.*;
import com.campus.launch.mapper.PlatformMapper;
import com.campus.launch.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class StudentController {
    private final PlatformMapper mapper;
    private final UserMapper userMapper;

    public StudentController(PlatformMapper mapper, UserMapper userMapper) {
        this.mapper = mapper;
        this.userMapper = userMapper;
    }

    private RequestUser student(HttpServletRequest request) {
        return RequestUser.from(request).requireRole("STUDENT");
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String,Object>> dashboard(HttpServletRequest request) {
        RequestUser user = student(request);
        List<Map<String,Object>> registrations = mapper.myRegistrations(user.id());
        List<Map<String,Object>> tasks = mapper.studentTasks(user.id());
        List<Map<String,Object>> submissions = mapper.mySubmissions(user.id());
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("user", userMapper.findById(user.id()));
        result.put("favorites", mapper.favorites(user.id()));
        result.put("registrations", registrations);
        result.put("tasks", tasks);
        result.put("submissions", submissions);
        result.put("myQuestions", mapper.myQuestions(user.id()));
        result.put("stats", Map.of(
            "favorites", mapper.favorites(user.id()).size(),
            "registrations", registrations.size(),
            "openTasks", tasks.stream().filter(t -> "OPEN".equals(t.get("status"))).count(),
            "questions", mapper.myQuestions(user.id()).size()
        ));
        return ApiResponse.ok(result);
    }

    @GetMapping("/favorites")
    public ApiResponse<List<Map<String,Object>>> favorites(HttpServletRequest request) {
        return ApiResponse.ok(mapper.favorites(student(request).id()));
    }

    @PostMapping("/favorites/{projectId}")
    public ApiResponse<Map<String,Object>> toggleFavorite(HttpServletRequest request, @PathVariable Long projectId) {
        RequestUser user = student(request);
        if (mapper.project(projectId) == null) throw new AppException(404, "项目不存在");
        Long favoriteId = mapper.favoriteId(user.id(), projectId);
        if (favoriteId == null) mapper.addFavorite(user.id(), projectId);
        else mapper.removeFavorite(user.id(), projectId);
        return ApiResponse.ok(Map.of("favorited", favoriteId == null));
    }

    @PostMapping("/registrations")
    public ApiResponse<Void> registerProject(HttpServletRequest request, @RequestBody Map<String,Object> body) {
        RequestUser user = student(request);
        Long projectId = MapUtils.longValue(body.get("projectId"));
        Long competitionId = MapUtils.longValue(body.get("competitionId"));
        if (projectId == null) throw new AppException(400, "请选择项目");
        if (mapper.project(projectId) == null) throw new AppException(404, "项目不存在");
        if (mapper.registrationId(user.id(), projectId, competitionId) != null) {
            throw new AppException(400, "你已经报名过这个项目");
        }
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("projectId", projectId);
        data.put("userId", user.id());
        data.put("competitionId", competitionId);
        data.put("reason", MapUtils.string(body, "reason"));
        data.put("contact", MapUtils.string(body, "contact"));
        mapper.insertRegistration(data);
        return ApiResponse.ok();
    }

    @GetMapping("/registrations")
    public ApiResponse<List<Map<String,Object>>> registrations(HttpServletRequest request) {
        return ApiResponse.ok(mapper.myRegistrations(student(request).id()));
    }

    @DeleteMapping("/registrations/{id}")
    public ApiResponse<Void> deleteRegistration(HttpServletRequest request, @PathVariable Long id) {
        mapper.deleteRegistration(id, student(request).id());
        return ApiResponse.ok();
    }

    @GetMapping("/questions")
    public ApiResponse<List<Map<String,Object>>> questions(HttpServletRequest request) {
        return ApiResponse.ok(mapper.myQuestions(student(request).id()));
    }

    @PostMapping("/questions")
    public ApiResponse<Void> createQuestion(HttpServletRequest request, @RequestBody Map<String,Object> body) {
        RequestUser user = student(request);
        String title = MapUtils.string(body, "title");
        String content = MapUtils.string(body, "content");
        if (title == null || title.isBlank() || content == null || content.isBlank()) {
            throw new AppException(400, "请填写问题标题和内容");
        }
        Map<String,Object> question = new LinkedHashMap<>();
        question.put("userId", user.id());
        question.put("categoryId", MapUtils.longValue(body.get("categoryId")));
        question.put("title", title);
        question.put("content", content);
        mapper.insertQuestion(question);
        return ApiResponse.ok();
    }

    @PostMapping("/questions/{questionId}/answers")
    public ApiResponse<Void> answer(HttpServletRequest request, @PathVariable Long questionId, @RequestBody Map<String,Object> body) {
        RequestUser user = student(request);
        if (mapper.question(questionId) == null) throw new AppException(404, "问题不存在");
        String content = MapUtils.string(body, "content");
        if (content == null || content.isBlank()) throw new AppException(400, "请填写回答内容");
        Map<String,Object> answer = new LinkedHashMap<>();
        answer.put("questionId", questionId);
        answer.put("userId", user.id());
        answer.put("content", content);
        mapper.insertAnswer(answer);
        return ApiResponse.ok();
    }

    @GetMapping("/tasks")
    public ApiResponse<List<Map<String,Object>>> tasks(HttpServletRequest request) {
        return ApiResponse.ok(mapper.studentTasks(student(request).id()));
    }

    @GetMapping("/tasks/{id}")
    public ApiResponse<Map<String,Object>> task(HttpServletRequest request, @PathVariable Long id) {
        RequestUser user = student(request);
        Map<String,Object> task = mapper.studentTask(id, user.id());
        if (task == null) throw new AppException(404, "任务不存在或你还未加入对应项目");
        return ApiResponse.ok(task);
    }

    @PostMapping("/tasks/{id}/submissions")
    public ApiResponse<Void> submitTask(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String,Object> body) {
        RequestUser user = student(request);
        if (mapper.studentTask(id, user.id()) == null) throw new AppException(403, "你还未加入这个项目");
        String title = MapUtils.string(body, "title");
        if (title == null || title.isBlank()) throw new AppException(400, "请填写成果标题");
        Map<String,Object> submission = new LinkedHashMap<>();
        submission.put("taskId", id);
        submission.put("userId", user.id());
        submission.put("title", title);
        submission.put("summary", MapUtils.string(body, "summary"));
        submission.put("fileUrl", MapUtils.string(body, "fileUrl"));
        submission.put("fileName", MapUtils.string(body, "fileName"));
        mapper.insertSubmission(submission);
        return ApiResponse.ok();
    }

    @GetMapping("/submissions")
    public ApiResponse<List<Map<String,Object>>> submissions(HttpServletRequest request) {
        return ApiResponse.ok(mapper.mySubmissions(student(request).id()));
    }
}
