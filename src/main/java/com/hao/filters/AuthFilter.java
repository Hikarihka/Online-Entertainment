package com.hao.filters;

import com.hao.entity.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebFilter({"/admin/*", "/favorites", "/share/send", "/account"})
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        
        User user = (User) req.getSession().getAttribute("user");
        String uri = req.getRequestURI();

        // Chưa đăng nhập
        if (user == null) {

            String errorMsg = URLEncoder.encode("Vui lòng đăng nhập để tiếp tục", StandardCharsets.UTF_8);
            String redirect = req.getParameter("returnUrl");
            String target = req.getContextPath() + "/login?error=" + errorMsg;
            if (redirect != null && !redirect.isBlank()) {
                String safeRedirect = URLEncoder.encode(redirect, StandardCharsets.UTF_8);
                target += "&redirect=" + safeRedirect;
            }
            resp.sendRedirect(target);
            return;
        }

        // Đã đăng nhập nhưng truy cập trang admin mà không phải admin
        if (uri.startsWith(req.getContextPath() + "/admin") && !Boolean.TRUE.equals(user.getAdmin())) {
            String errorMsg = URLEncoder.encode("Bạn không có quyền truy cập trang quản trị", StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/index?error=" + errorMsg);
            return;
        }

        chain.doFilter(request, response);
    }
}