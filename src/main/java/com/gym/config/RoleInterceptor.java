package com.gym.config;

import com.gym.common.RequireRole;
import com.gym.common.Result;
import com.gym.common.UserContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class RoleInterceptor implements HandlerInterceptor {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);

        // 没有注解，放行（但仍然需要登录，由 AuthInterceptor 保证）
        if (requireRole == null) {
            return true;
        }

        Integer currentRole = UserContext.getCurrentRole();
        if (currentRole == null) {
            sendError(response, 401, "未登录");
            return false;
        }

        int[] allowedRoles = requireRole.value();
        boolean hasRole = false;
        for (int role : allowedRoles) {
            if (currentRole == role) {
                hasRole = true;
                break;
            }
        }

        if (!hasRole) {
            sendError(response, 403, "无权访问");
            return false;
        }

        return true;
    }

    private void sendError(HttpServletResponse response, int code, String msg) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> result = Result.error(code, msg);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
