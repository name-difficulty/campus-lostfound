package com.campus.lostfound.security;

import com.campus.lostfound.common.R;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 鉴权拦截器：受保护接口校验 Token，并区分角色
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        if (path.startsWith("/auth/")) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (token == null || token.isBlank() || !token.startsWith("Bearer ")) {
            writeError(response, 401, "请先登录");
            return false;
        }
        token = token.substring(7);
        if (!jwtUtil.validate(token)) {
            writeError(response, 401, "登录已过期，请重新登录");
            return false;
        }

        LoginUser user = new LoginUser();
        user.setUserId(jwtUtil.getUserId(token));
        user.setUsername(jwtUtil.parseToken(token).getSubject());
        user.setRole(jwtUtil.getRole(token));
        UserContext.set(user);

        // 管理员接口鉴权
        if (path.startsWith("/admin/") && !"admin".equals(user.getRole())) {
            writeError(response, 403, "无权限访问");
            return false;
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeError(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(R.fail(code, message)));
    }
}
