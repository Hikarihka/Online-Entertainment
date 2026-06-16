package com.hao.servlet;

import com.hao.dao.UserDAO;
import com.hao.dao.impl.UserDAOImpl;
import com.hao.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet({ "/login", "/logout", "/register" })
public class LoginServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAOImpl();

    // Setter để hỗ trợ unit test (inject mock)
    public void setUserDAO(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String uri = req.getRequestURI();
        if (uri.contains("logout")) {
            req.getSession().removeAttribute("user");
            resp.sendRedirect(req.getContextPath() + "/index");
            return;
        }

        if (uri.contains("register")) {
            req.setAttribute("view", "/views/customer/register.jsp");
            req.getRequestDispatcher("/views/customer/layout.jsp").forward(req, resp);
            return;
        }

        String rememberedUsername = getCookieValue(req, "remember_username");
        if (rememberedUsername != null && !rememberedUsername.isBlank()) {
            req.setAttribute("rememberedUsername", rememberedUsername);
            req.setAttribute("rememberChecked", true);
        }

        req.setAttribute("view", "/views/customer/login.jsp");
        req.getRequestDispatcher("/views/customer/layout.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String uri = req.getRequestURI();
        if (uri.contains("register")) {
            handleRegister(req, resp);
            return;
        }

        String id = trim(req.getParameter("username"));
        String pass = trim(req.getParameter("password"));
        boolean rememberMe = "on".equalsIgnoreCase(req.getParameter("rememberMe"))
            || "true".equalsIgnoreCase(req.getParameter("rememberMe"));

        try {
            User user = userDAO.findByIdIncludeInactive(id);
            if (user == null || !Boolean.TRUE.equals(user.getActive())) {
                req.setAttribute("error", "Tài khoản không tồn tại!");
                req.setAttribute("view", "/views/customer/login.jsp");
                req.getRequestDispatcher("/views/customer/layout.jsp").forward(req, resp);
                return;
            }

            if (user.getPassword().equals(pass)) {
                updateRememberCookie(resp, req.getContextPath(), id, rememberMe);

                // Đăng nhập thành công, lưu vào session
                req.getSession().setAttribute("user", user);

                String redirect = req.getParameter("redirect");
                if (redirect != null && !redirect.isBlank()) {
                    if (redirect.startsWith("/") && !redirect.contains("://")) {
                        resp.sendRedirect(req.getContextPath() + redirect);
                        return;
                    }
                }

                // Phân quyền chuyển hướng
                if (Boolean.TRUE.equals(user.getAdmin())) {
                    resp.sendRedirect(req.getContextPath() + "/admin/user"); // Trang quản trị
                } else {
                    resp.sendRedirect(req.getContextPath() + "/index"); // Trang chủ khách hàng
                }
            } else {
                req.setAttribute("error", "Sai tài khoản hoặc mật khẩu!");
                // Đặt biến 'view' là trang login
                req.setAttribute("view", "/views/customer/login.jsp");
                // Forward tới layout.jsp
                req.getRequestDispatcher("/views/customer/layout.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            req.setAttribute("error", "Lỗi hệ thống: " + e.getMessage());
            // Đặt biến 'view' là trang login
            req.setAttribute("view", "/views/customer/login.jsp");
            // Forward tới layout.jsp
            req.getRequestDispatcher("/views/customer/layout.jsp").forward(req, resp);
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String id = trim(req.getParameter("username"));
        String password = trim(req.getParameter("password"));
        String fullname = trim(req.getParameter("fullname"));
        String email = trim(req.getParameter("email"));

        try {
            if (id.isEmpty() || password.isEmpty() || fullname.isEmpty() || email.isEmpty()) {
                throw new IllegalArgumentException("Vui lòng nhập đầy đủ thông tin đăng ký.");
            }

            User existedById = userDAO.findById(id);
            if (existedById != null) {
                throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
            }

            User existedByEmail = userDAO.findByIdOrEmail(email);
            if (existedByEmail != null && email.equalsIgnoreCase(existedByEmail.getEmail())) {
                throw new IllegalArgumentException("Email đã được sử dụng.");
            }

            User newUser = new User();
            newUser.setId(id);
            newUser.setPassword(password);
            newUser.setFullname(fullname);
            newUser.setEmail(email);
            newUser.setAdmin(Boolean.FALSE);
            newUser.setActive(Boolean.TRUE);
            userDAO.create(newUser);

            resp.sendRedirect(req.getContextPath() + "/login?message=" + url("Đăng ký thành công, vui lòng đăng nhập."));
        } catch (IllegalArgumentException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("view", "/views/customer/register.jsp");
            req.getRequestDispatcher("/views/customer/layout.jsp").forward(req, resp);
        } catch (Exception ex) {
            req.setAttribute("error", "Lỗi hệ thống: " + ex.getMessage());
            req.setAttribute("view", "/views/customer/register.jsp");
            req.getRequestDispatcher("/views/customer/layout.jsp").forward(req, resp);
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String url(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private void updateRememberCookie(HttpServletResponse resp, String contextPath, String username, boolean rememberMe) {
        Cookie cookie = new Cookie("remember_username", rememberMe ? username : "");
        cookie.setPath(contextPath == null || contextPath.isBlank() ? "/" : contextPath);
        cookie.setHttpOnly(true);
        cookie.setMaxAge(rememberMe ? 60 * 60 * 24 * 30 : 0);
        resp.addCookie(cookie);
    }

    private String getCookieValue(HttpServletRequest req, String cookieName) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}