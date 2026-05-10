package com.itheima.filter;

import com.alibaba.fastjson.JSON;
import com.itheima.common.BaseCotext;
import com.itheima.common.JwtUtils;
import com.itheima.common.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.AntPathMatcher;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Checks whether user has logged in using JWT
 */
@WebFilter(filterName = "loginCheckFilter", urlPatterns = "/*")
@Slf4j
public class LoginCheckFilter implements Filter {
    public static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String requestURI = request.getRequestURI();
        log.info("Stopped requests: {}", requestURI);

        // URLs that do not require login
        String[] urls = new String[]{
                "/employee/login",
                "/employee/logout",
                "/user/login",
                "/user/sendMsg",
                "/backend/**",
                "/front/**",
                "/common/**",
                "/employee/dev/reset-admin-password",
                "/rag/**"
        };

        // Skip filter for public resources
        if (check(urls, requestURI)) {
            log.info("request {} needs no processing", requestURI);
            filterChain.doFilter(request, response);
            return;
        }


        // JWT logic, newly added
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            log.info("ENTERED");
            String token = authHeader.substring(7);

            try {
                Long userId = JwtUtils.parseToken(token);
                log.info("JWT valid, user id: {}", userId);
                BaseCotext.setCurrentId(userId);

                // 续签：剩余不足 30 分钟就重新生成 token 写回响应头
                if (JwtUtils.needRenew(token)) {
                    String newToken = JwtUtils.createToken(userId);
                    response.setHeader("Authorization", "Bearer " + newToken);
                    log.info("Token 已续签，userId={}", userId);
                }

                filterChain.doFilter(request, response);
                return;
            } catch (Exception e) {
                log.warn("JWT parsing failed: {}", e.getMessage());
            }
        }

        // Not logged in
        log.info("user not logged in");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSON.toJSONString(R.error("NOTLOGIN")));
    }

    /**
     * Match URI against whitelist
     */
    public boolean check(String[] urls, String requestURI) {
        for (String url : urls) {
            if (PATH_MATCHER.match(url, requestURI)) {
                return true;
            }
        }
        return false;
    }
}
