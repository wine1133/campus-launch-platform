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
@RequestMapping("/api/teacher")
public class TeacherController {
    private final PlatformMapper mapper;
    private final UserMapper userMapper;

    public TeacherController(PlatformMapper mapper, UserMapper userMapper) {
        this.mapper = mapper;
        this.userMapper = userMapper;
    }

    private RequestUser teacher(HttpServletRequest request) {
        return RequestUser.from(request).requireRole("TEACHER");
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String,Object>> dashboard(HttpServletRequest request) {
        RequestUser user = teacher(request);
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("user", userMapper.findById(user.id()));
        result.put("stats", mapper.teacherStats(user.id()));
        result.put("projects", mapper.teacherProjects(user.id(), null));
        result.put("registrations", mapper.teacherRegistrations(user.id(), "PENDING"));
        result.put("tasks", mapper.teacherTasks(user.id()));
        result.put("submissions", mapper.teacherSubmissions(user.id(), "SUBMITTED"));
        result.put("certification", mapper.latestCertification(user.id()));
        return ApiResponse.ok(result);
    }

    @GetMapping("/projects")
    public ApiResponse<List<Map<String,Object>>> projects(HttpServletRequest request, @RequestParam(required=false) String status) {
        return ApiResponse.ok(mapper.teacherProjects(teacher(request).id(), status));
    }

    @PostMapping("/projects")
    public ApiResponse<Void> createProject(HttpServletRequest request, @RequestBody Map<String,Object> body) {
        RequestUser user = teacher(request);
        Map<String,Object> project = projectData(body, user);
        project.put("status", "PENDING");
        project.put("featured", 0);
        project.put("teacherId", user.id());
        project.put("createdBy", user.id());
        mapper.insertProject(project);
        return ApiResponse.ok();
    }

    @PutMapping("/projects/{id}")
    public ApiResponse<Void> updateProject(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String,Object> body) {
        RequestUser user = teacher(request);
        Map<String,Object> existing = mapper.projectAny(id);
        if (existing == null || MapUtils.longValue(existing.get("teacher_id")) != user.id()) {
            throw new AppException(403, "只能管理自己的项目");
        }
        Map<String,Object> project = projectData(body, user);
        project.put("id", id);
        project.put("status", body.getOrDefault("status", existing.get("status")));
        project.put("featured", body.getOrDefault("featured", existing.get("featured")));
        mapper.updateProject(project);
        return ApiResponse.ok();
    }

    @DeleteMapping("/projects/{id}")
    public ApiResponse<Void> deleteProject(HttpServletRequest request, @PathVariable Long id) {
        RequestUser user = teacher(request);
        Map<String,Object> existing = mapper.projectAny(id);
        if (existing == null || MapUtils.longValue(existing.get("teacher_id")) != user.id()) {
            throw new AppException(403, "只能管理自己的项目");
        }
        mapper.deleteProject(id);
        return ApiResponse.ok();
    }

    private Map<String,Object> projectData(Map<String,Object> body, RequestUser user) {
        Map<String,Object> project = new LinkedHashMap<>();
        project.put("categoryId", MapUtils.longValue(body.get("categoryId")));
        project.put("title", MapUtils.string(body, "title"));
        project.put("summary", MapUtils.string(body, "summary"));
        project.put("coverUrl", MapUtils.string(body, "coverUrl"));
        project.put("description", MapUtils.string(body, "description"));
        project.put("innovation", MapUtils.string(body, "innovation"));
        project.put("stage", body.getOrDefault("stage", "IDEA"));
        project.put("teamSize", MapUtils.intValue(body.get("teamSize"), 1));
        return project;
    }

    @GetMapping("/registrations")
    public ApiResponse<List<Map<String,Object>>> registrations(HttpServletRequest request, @RequestParam(required=false) String status) {
        return ApiResponse.ok(mapper.teacherRegistrations(teacher(request).id(), status));
    }

    @PutMapping("/registrations/{id}/review")
    public ApiResponse<Void> reviewRegistration(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String,Object> body) {
        RequestUser user = teacher(request);
        Map<String,Object> owner = mapper.registrationOwner(id);
        if (owner == null || MapUtils.longValue(owner.get("teacherId")) != user.id()) {
            throw new AppException(403, "只能审核自己项目的报名");
        }
        String status = MapUtils.string(body, "status");
        if (!List.of("APPROVED", "REJECTED").contains(status)) throw new AppException(400, "审核状态不正确");
        mapper.reviewRegistration(id, status, MapUtils.string(body, "reviewNote"), user.id());
        return ApiResponse.ok();
    }

    @GetMapping("/tasks")
    public ApiResponse<List<Map<String,Object>>> tasks(HttpServletRequest request) {
        return ApiResponse.ok(mapper.teacherTasks(teacher(request).id()));
    }

    @PostMapping("/tasks")
    public ApiResponse<Void> createTask(HttpServletRequest request, @RequestBody Map<String,Object> body) {
        RequestUser user = teacher(request);
        Long projectId = MapUtils.longValue(body.get("projectId"));
        Map<String,Object> project = mapper.projectAny(projectId);
        if (project == null || MapUtils.longValue(project.get("teacher_id")) != user.id()) {
            throw new AppException(403, "只能给自己的项目发布任务");
        }
        Map<String,Object> task = taskData(body, user);
        mapper.insertTask(task);
        return ApiResponse.ok();
    }

    @PutMapping("/tasks/{id}")
    public ApiResponse<Void> updateTask(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String,Object> body) {
        RequestUser user = teacher(request);
        Map<String,Object> existing = mapper.task(id);
        if (existing == null || MapUtils.longValue(existing.get("teacher_id")) != user.id()) {
            throw new AppException(403, "只能管理自己的任务");
        }
        Map<String,Object> task = taskData(body, user);
        task.put("id", id);
        mapper.updateTask(task);
        return ApiResponse.ok();
    }

    private Map<String,Object> taskData(Map<String,Object> body, RequestUser user) {
        Map<String,Object> task = new LinkedHashMap<>();
        task.put("projectId", MapUtils.longValue(body.get("projectId")));
        task.put("teacherId", user.id());
        task.put("title", MapUtils.string(body, "title"));
        task.put("content", MapUtils.string(body, "content"));
        task.put("dueDate", MapUtils.string(body, "dueDate"));
        task.put("status", body.getOrDefault("status", "OPEN"));
        return task;
    }

    @DeleteMapping("/tasks/{id}")
    public ApiResponse<Void> deleteTask(HttpServletRequest request, @PathVariable Long id) {
        mapper.deleteTask(id, teacher(request).id());
        return ApiResponse.ok();
    }

    @GetMapping("/submissions")
    public ApiResponse<List<Map<String,Object>>> submissions(HttpServletRequest request, @RequestParam(required=false) String status) {
        return ApiResponse.ok(mapper.teacherSubmissions(teacher(request).id(), status));
    }

    @PutMapping("/submissions/{id}/review")
    public ApiResponse<Void> reviewSubmission(HttpServletRequest request, @PathVariable Long id, @RequestBody Map<String,Object> body) {
        RequestUser user = teacher(request);
        Map<String,Object> owner = mapper.submissionOwner(id);
        if (owner == null || MapUtils.longValue(owner.get("teacherId")) != user.id()) {
            throw new AppException(403, "只能审核自己项目的成果");
        }
        String status = MapUtils.string(body, "status");
        if (!List.of("APPROVED", "REJECTED").contains(status)) throw new AppException(400, "审核状态不正确");
        mapper.reviewSubmission(id, status, MapUtils.string(body, "reviewNote"), user.id());
        return ApiResponse.ok();
    }

    @GetMapping("/certification")
    public ApiResponse<Map<String,Object>> certification(HttpServletRequest request) {
        return ApiResponse.ok(mapper.latestCertification(teacher(request).id()));
    }

    @PostMapping("/certification")
    public ApiResponse<Void> certification(HttpServletRequest request, @RequestBody Map<String,Object> body) {
        RequestUser user = teacher(request);
        Map<String,Object> cert = new LinkedHashMap<>();
        cert.put("userId", user.id());
        cert.put("type", body.getOrDefault("type", "创业导师"));
        cert.put("realName", MapUtils.string(body, "realName"));
        cert.put("idCard", MapUtils.string(body, "idCard"));
        cert.put("organization", MapUtils.string(body, "organization"));
        cert.put("attachmentUrl", MapUtils.string(body, "attachmentUrl"));
        mapper.insertCertification(cert);
        return ApiResponse.ok();
    }
}
