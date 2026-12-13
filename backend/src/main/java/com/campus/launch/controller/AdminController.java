package com.campus.launch.controller;

import com.campus.launch.common.*;
import com.campus.launch.mapper.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private static final Map<String,ResourceConfig> RESOURCES = Map.ofEntries(
        Map.entry("categories", new ResourceConfig("category","sort_order",List.of("name","description"),List.of("name","icon","description","sortOrder","status"),true)),
        Map.entry("projects", new ResourceConfig("project","created_at",List.of("title","summary"),List.of("categoryId","teacherId","title","summary","coverUrl","description","innovation","stage","teamSize","status","featured","createdBy"),true)),
        Map.entry("competitions", new ResourceConfig("competition","created_at",List.of("title","organizer"),List.of("title","organizer","level","startDate","endDate","registrationDeadline","coverUrl","content","status","createdBy"),true)),
        Map.entry("registrations", new ResourceConfig("registration","created_at",List.of("reason","contact"),List.of("projectId","userId","competitionId","reason","contact","status","reviewNote","reviewerId"),true)),
        Map.entry("favorites", new ResourceConfig("favorite","created_at",List.of(),List.of("userId","projectId"),false)),
        Map.entry("tasks", new ResourceConfig("task","created_at",List.of("title","content"),List.of("projectId","teacherId","title","content","dueDate","status"),true)),
        Map.entry("submissions", new ResourceConfig("task_submission","submitted_at",List.of("title","summary","file_name"),List.of("taskId","userId","title","summary","fileUrl","fileName","status","reviewNote","reviewerId"),true)),
        Map.entry("questions", new ResourceConfig("question","created_at",List.of("title","content"),List.of("userId","categoryId","title","content","viewCount","status"),true)),
        Map.entry("answers", new ResourceConfig("answer","created_at",List.of("content"),List.of("questionId","userId","content","isAccepted"),false)),
        Map.entry("announcements", new ResourceConfig("announcement","created_at",List.of("title","summary"),List.of("title","summary","content","coverUrl","pinned","status","publishedAt","createdBy"),true)),
        Map.entry("promotions", new ResourceConfig("promotion","created_at",List.of("title","summary","student_name","project_name"),List.of("title","summary","content","coverUrl","studentName","projectName","status","createdBy"),true)),
        Map.entry("banners", new ResourceConfig("banner","sort_order",List.of("title","subtitle"),List.of("title","subtitle","imageUrl","linkUrl","sortOrder","status"),true)),
        Map.entry("certifications", new ResourceConfig("certification","created_at",List.of("real_name","organization"),List.of("userId","type","realName","idCard","organization","attachmentUrl","status","reviewNote","reviewerId"),true)),
        Map.entry("members", new ResourceConfig("project_member","joined_at",List.of("role_in_project"),List.of("projectId","userId","roleInProject"),false))
    );

    private final GenericAdminMapper genericMapper;
    private final UserMapper userMapper;
    private final PlatformMapper mapper;
    private final CertificationReviewExtension certMapper;
    private final PasswordEncoder passwordEncoder;

    public AdminController(GenericAdminMapper genericMapper, UserMapper userMapper, PlatformMapper mapper,
                           CertificationReviewExtension certMapper, PasswordEncoder passwordEncoder) {
        this.genericMapper = genericMapper;
        this.userMapper = userMapper;
        this.mapper = mapper;
        this.certMapper = certMapper;
        this.passwordEncoder = passwordEncoder;
    }

    private RequestUser admin(HttpServletRequest request) {
        return RequestUser.from(request).requireRole("ADMIN");
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String,Object>> dashboard(HttpServletRequest request) {
        admin(request);
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("stats", mapper.adminStats());
        result.put("projectCategories", mapper.projectCategoryChart());
        result.put("registrationStatuses", mapper.registrationChart());
        result.put("projectMonthly", mapper.projectMonthlyChart());
        result.put("userMonthly", mapper.userMonthlyChart());
        result.put("recentProjects", mapper.projects(null,null,null,0,5));
        result.put("pendingRegistrations", mapper.projects(null,null,null,0,0));
        return ApiResponse.ok(result);
    }

    @GetMapping("/users")
    public ApiResponse<PageResult<Map<String,Object>>> users(HttpServletRequest request,
        @RequestParam(required=false) String role,@RequestParam(required=false) String keyword,
        @RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="10") int size) {
        admin(request);
        page = Math.max(1,page); size = Math.min(100,Math.max(1,size));
        List<Map<String,Object>> items = userMapper.list(role,keyword,(page-1)*size,size);
        return ApiResponse.ok(new PageResult<>(items,userMapper.count(role,keyword),page,size));
    }

    @PostMapping("/users")
    public ApiResponse<Void> createUser(HttpServletRequest request,@RequestBody Map<String,Object> body) {
        admin(request);
        String username = MapUtils.string(body,"username");
        String password = MapUtils.string(body,"password");
        String realName = MapUtils.string(body,"realName");
        String role = MapUtils.string(body,"role");
        if (username == null || username.isBlank() || password == null || password.length() < 6 || realName == null || role == null) {
            throw new AppException(400,"请完整填写账号、密码、姓名和角色");
        }
        if (userMapper.findByUsername(username) != null) throw new AppException(400,"用户名已存在");
        Map<String,Object> user = new LinkedHashMap<>(body);
        user.put("password",passwordEncoder.encode(password));
        user.put("avatar",body.getOrDefault("avatar","https://api.dicebear.com/9.x/notionists/svg?seed="+username));
        user.put("status",MapUtils.intValue(body.get("status"),1));
        userMapper.insert(user);
        return ApiResponse.ok();
    }

    @PutMapping("/users/{id}")
    public ApiResponse<Void> updateUser(HttpServletRequest request,@PathVariable Long id,@RequestBody Map<String,Object> body) {
        admin(request);
        Map<String,Object> user = new LinkedHashMap<>(body);
        user.put("id",id);
        user.put("password",body.get("password") == null || body.get("password").toString().isBlank() ? null : passwordEncoder.encode(body.get("password").toString()));
        user.put("status",MapUtils.intValue(body.get("status"),1));
        userMapper.adminUpdate(user);
        return ApiResponse.ok();
    }

    @PutMapping("/users/{id}/status")
    public ApiResponse<Void> updateUserStatus(HttpServletRequest request,@PathVariable Long id,@RequestBody Map<String,Object> body) {
        admin(request);
        userMapper.updateStatus(id,MapUtils.intValue(body.get("status"),1));
        return ApiResponse.ok();
    }

    @DeleteMapping("/users/{id}")
    public ApiResponse<Void> deleteUser(HttpServletRequest request,@PathVariable Long id) {
        RequestUser current = admin(request);
        if (current.id().equals(id)) throw new AppException(400,"不能删除当前登录账号");
        userMapper.delete(id);
        return ApiResponse.ok();
    }

    @GetMapping("/resources/{resource}")
    public ApiResponse<PageResult<Map<String,Object>>> list(HttpServletRequest request,@PathVariable String resource,
        @RequestParam(required=false) String keyword,@RequestParam(required=false) String status,
        @RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="10") int size) {
        admin(request);
        ResourceConfig config = config(resource);
        page = Math.max(1,page); size = Math.min(100,Math.max(1,size));
        String activeStatus = config.hasStatus() ? status : null;
        List<Map<String,Object>> items = genericMapper.list(config.table(),activeStatus,keyword,config.keywordColumns(),config.orderBy(),(page-1)*size,size)
            .stream().map(MapUtils::camelize).toList();
        long total = genericMapper.count(config.table(),activeStatus,keyword,config.keywordColumns());
        return ApiResponse.ok(new PageResult<>(items,total,page,size));
    }

    @GetMapping("/resources/{resource}/{id}")
    public ApiResponse<Map<String,Object>> detail(HttpServletRequest request,@PathVariable String resource,@PathVariable Long id) {
        admin(request);
        Map<String,Object> item = genericMapper.find(config(resource).table(),id);
        if (item == null) throw new AppException(404,"记录不存在");
        return ApiResponse.ok(MapUtils.camelize(item));
    }

    @PostMapping("/resources/{resource}")
    public ApiResponse<Void> create(HttpServletRequest request,@PathVariable String resource,@RequestBody Map<String,Object> body) {
        admin(request);
        ResourceConfig config = config(resource);
        List<String> columns = new ArrayList<>();
        List<Object> values = new ArrayList<>();
        for (String field : config.fields()) {
            if (body.containsKey(field)) {
                columns.add(MapUtils.snake(field));
                values.add(body.get(field));
            }
        }
        if (columns.isEmpty()) throw new AppException(400,"没有可保存的内容");
        genericMapper.insert(config.table(),columns,values,body);
        return ApiResponse.ok();
    }

    @PutMapping("/resources/{resource}/{id}")
    public ApiResponse<Void> update(HttpServletRequest request,@PathVariable String resource,@PathVariable Long id,@RequestBody Map<String,Object> body) {
        admin(request);
        ResourceConfig config = config(resource);
        List<String> sets = new ArrayList<>();
        Map<String,Object> values = new LinkedHashMap<>();
        for (String field : config.fields()) {
            if (body.containsKey(field)) {
                sets.add(MapUtils.snake(field) + "=#{values." + field + "}");
                values.put(field,body.get(field));
            }
        }
        if (sets.isEmpty()) throw new AppException(400,"没有可更新的内容");
        genericMapper.update(config.table(),String.join(",",sets),values,id);
        return ApiResponse.ok();
    }

    @DeleteMapping("/resources/{resource}/{id}")
    public ApiResponse<Void> delete(HttpServletRequest request,@PathVariable String resource,@PathVariable Long id) {
        admin(request);
        genericMapper.delete(config(resource).table(),id);
        return ApiResponse.ok();
    }

    @PutMapping("/registrations/{id}/review")
    public ApiResponse<Void> reviewRegistration(HttpServletRequest request,@PathVariable Long id,@RequestBody Map<String,Object> body) {
        RequestUser user = admin(request);
        mapper.reviewRegistration(id,MapUtils.string(body,"status"),MapUtils.string(body,"reviewNote"),user.id());
        return ApiResponse.ok();
    }

    @PutMapping("/submissions/{id}/review")
    public ApiResponse<Void> reviewSubmission(HttpServletRequest request,@PathVariable Long id,@RequestBody Map<String,Object> body) {
        RequestUser user = admin(request);
        mapper.reviewSubmission(id,MapUtils.string(body,"status"),MapUtils.string(body,"reviewNote"),user.id());
        return ApiResponse.ok();
    }

    @PutMapping("/certifications/{id}/review")
    public ApiResponse<Void> reviewCertification(HttpServletRequest request,@PathVariable Long id,@RequestBody Map<String,Object> body) {
        RequestUser user = admin(request);
        certMapper.reviewCertification(id,MapUtils.string(body,"status"),MapUtils.string(body,"reviewNote"),user.id());
        return ApiResponse.ok();
    }


    @GetMapping("/review/registrations")
    public ApiResponse<List<Map<String,Object>>> reviewRegistrations(HttpServletRequest request,@RequestParam(required=false) String status) {
        admin(request);
        return ApiResponse.ok(mapper.allRegistrations(status));
    }

    @GetMapping("/review/submissions")
    public ApiResponse<List<Map<String,Object>>> reviewSubmissions(HttpServletRequest request,@RequestParam(required=false) String status) {
        admin(request);
        return ApiResponse.ok(mapper.allSubmissions(status));
    }

    private ResourceConfig config(String resource) {
        ResourceConfig config = RESOURCES.get(resource);
        if (config == null) throw new AppException(404,"管理资源不存在");
        return config;
    }

    public record ResourceConfig(String table,String orderBy,List<String> keywordColumns,List<String> fields,boolean hasStatus) {}
}
