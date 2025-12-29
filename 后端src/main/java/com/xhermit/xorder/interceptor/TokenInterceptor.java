package com.xhermit.xorder.interceptor;

import com.xhermit.xorder.domain.po.SysUserPO;
import com.xhermit.xorder.mapper.SysUserMapper;
import com.xhermit.xorder.util.JwtUtil;
import com.xhermit.xorder.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Token拦截器：
 * 1. 拦截需要认证的接口，解析Header中的Token
 * 2. 验证Token有效性，将用户信息存入ThreadLocal
 */
@Component
public class TokenInterceptor implements HandlerInterceptor {
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 请求处理前执行：验证Token
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 非Controller方法直接放行（如静态资源）
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        // 2. 从Header中获取Token（格式：Bearer {token}）
        final String authorizationHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            token = authorizationHeader.substring(7); // 截取Bearer后的Token
            try {
                username = jwtUtil.extractUsername(token); // 解析用户名
            } catch (Exception e) {
                // Token解析失败，返回401
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\",\"data\":null}");
                return false;
            }
        }

        // 3. Token为空/无效，返回401未认证
        if (username == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或Token失效\",\"data\":null}");
            return false;
        }

        // 4. 验证Token有效性 + 查询用户信息
        SysUserPO user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"用户不存在\",\"data\":null}");
            return false;
        }
        
        try {
            if (!jwtUtil.validateToken(token, username)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\",\"data\":null}");
                return false;
            }
        } catch (Exception e) {
            // Token验证失败，返回401
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\",\"data\":null}");
            return false;
        }

        // 5. 将用户信息存入ThreadLocal（后续业务可直接获取）
        UserContext.setUser(user);
        return true;
    }

    /**
     * 请求处理后执行：清理ThreadLocal（防止内存泄漏）
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        UserContext.clear();
    }
}