package com.campus.launch.common;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;

public record RequestUser(Long id, String username, String role) {
    public static RequestUser from(HttpServletRequest request) {
        Object id = request.getAttribute("userId");
        if (id == null) throw new AppException(401, "请先登录");
        return new RequestUser(
            ((Number) id).longValue(),
            String.valueOf(request.getAttribute("username")),
            String.valueOf(request.getAttribute("role"))
        );
    }

    public RequestUser requireRole(String... roles) {
        if (Arrays.stream(roles).noneMatch(role::equals)) {
            throw new AppException(403, "当前账号没有此操作权限");
        }
        return this;
    }
}
