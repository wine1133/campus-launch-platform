package com.campus.launch.controller;

import com.campus.launch.auth.JwtService;
import com.campus.launch.common.*;
import com.campus.launch.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String,Object>> login(@Valid @RequestBody LoginRequest body) {
        Map<String,Object> user = userMapper.findByUsername(body.username());
        if (user == null || !passwordEncoder.matches(body.password(), String.valueOf(user.get("password")))) {
            throw new AppException(401, "账号或密码不正确");
        }
        if (MapUtils.intValue(user.get("status"), 0) != 1) {
            throw new AppException(403, "账号已停用，请联系管理员");
        }
        user.remove("password");
        String token = jwtService.create(MapUtils.longValue(user.get("id")), String.valueOf(user.get("username")), String.valueOf(user.get("role")));
        return ApiResponse.ok(Map.of("token", token, "user", user));
    }

    @PostMapping("/register")
    public ApiResponse<Map<String,Object>> register(@Valid @RequestBody RegisterRequest body) {
        if (userMapper.findByUsername(body.username()) != null) {
            throw new AppException(400, "这个用户名已经被使用");
        }
        Map<String,Object> user = new LinkedHashMap<>();
        user.put("username", body.username());
        user.put("password", passwordEncoder.encode(body.password()));
        user.put("realName", body.realName());
        user.put("role", "STUDENT");
        user.put("avatar", "https://api.dicebear.com/9.x/notionists/svg?seed=" + body.username());
        user.put("phone", body.phone());
        user.put("email", body.email());
        user.put("studentNo", body.studentNo());
        user.put("college", body.college());
        user.put("major", body.major());
        user.put("bio", "正在校园里验证一个值得做下去的想法。");
        userMapper.insert(user);
        Map<String,Object> saved = userMapper.findById(MapUtils.longValue(user.get("id")));
        String token = jwtService.create(MapUtils.longValue(saved.get("id")), String.valueOf(saved.get("username")), "STUDENT");
        return ApiResponse.ok(Map.of("token", token, "user", saved));
    }

    @GetMapping("/me")
    public ApiResponse<Map<String,Object>> me(HttpServletRequest request) {
        RequestUser current = RequestUser.from(request);
        Map<String,Object> user = userMapper.findById(current.id());
        if (user == null) throw new AppException(404, "用户不存在");
        return ApiResponse.ok(user);
    }

    @PutMapping("/profile")
    public ApiResponse<Map<String,Object>> updateProfile(HttpServletRequest request, @RequestBody Map<String,Object> body) {
        RequestUser current = RequestUser.from(request);
        Map<String,Object> user = new LinkedHashMap<>();
        user.put("id", current.id());
        user.put("realName", body.getOrDefault("realName", ""));
        user.put("avatar", body.get("avatar"));
        user.put("phone", body.get("phone"));
        user.put("email", body.get("email"));
        user.put("studentNo", body.get("studentNo"));
        user.put("college", body.get("college"));
        user.put("major", body.get("major"));
        user.put("bio", body.get("bio"));
        userMapper.updateProfile(user);
        return ApiResponse.ok(userMapper.findById(current.id()));
    }

    @PutMapping("/password")
    public ApiResponse<Void> changePassword(HttpServletRequest request, @RequestBody Map<String,Object> body) {
        RequestUser current = RequestUser.from(request);
        Map<String,Object> user = userMapper.findByUsername(current.username());
        String oldPassword = MapUtils.string(body, "oldPassword");
        String newPassword = MapUtils.string(body, "newPassword");
        if (user == null || !passwordEncoder.matches(oldPassword, String.valueOf(user.get("password")))) {
            throw new AppException(400, "当前密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new AppException(400, "新密码至少需要 6 位");
        }
        userMapper.updatePassword(current.id(), passwordEncoder.encode(newPassword));
        return ApiResponse.ok();
    }

    public record LoginRequest(@NotBlank(message = "请输入用户名") String username,
                               @NotBlank(message = "请输入密码") String password) {}

    public record RegisterRequest(
        @NotBlank(message = "请输入用户名") @Size(min=3,max=30,message="用户名需要 3-30 位") String username,
        @NotBlank(message = "请输入密码") @Size(min=6,max=30,message="密码需要 6-30 位") String password,
        @NotBlank(message = "请输入姓名") String realName,
        String phone,String email,String studentNo,String college,String major
    ) {}
}
