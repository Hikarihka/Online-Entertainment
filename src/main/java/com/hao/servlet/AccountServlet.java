package com.hao.servlet;

import com.hao.dao.UserDAO;
import com.hao.dao.impl.UserDAOImpl;
import com.hao.entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/account")
public class AccountServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAOImpl();

    public void setUserDAO(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = getCurrentUser(req, resp);
        if (user == null) {
            return;
        }

        String page = trim(req.getParameter("page"));
        if ("password".equalsIgnoreCase(page)) {
            req.setAttribute("view", "change-password.jsp");
        } else {
            req.setAttribute("view", "profile.jsp");
        }
        req.getRequestDispatcher("/views/customer/layout.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User currentUser = getCurrentUser(req, resp);
        if (currentUser == null) {
            return;
        }

        String action = trim(req.getParameter("action"));
        try {
            if ("saveProfile".equalsIgnoreCase(action)) {
                handleSaveProfile(req, currentUser);
                resp.sendRedirect(req.getContextPath() + "/account?page=profile&message=" + url("Đã cập nhật hồ sơ."));
                return;
            }

            if ("changePassword".equalsIgnoreCase(action)) {
                handleChangePassword(req, currentUser);
                resp.sendRedirect(req.getContextPath() + "/account?page=password&message=" + url("Đã đổi mật khẩu."));
                return;
            }

            resp.sendRedirect(req.getContextPath() + "/account?page=profile&error=" + url("Hành động không hợp lệ."));
        } catch (IllegalArgumentException ex) {
            String page = "changePassword".equalsIgnoreCase(action) ? "password" : "profile";
            resp.sendRedirect(req.getContextPath() + "/account?page=" + page + "&error=" + url(ex.getMessage()));
        }
    }

    private void handleSaveProfile(HttpServletRequest req, User currentUser) {
        String fullname = trim(req.getParameter("fullname"));
        String email = trim(req.getParameter("email"));

        if (fullname.isEmpty() || email.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ họ tên và email.");
        }

        User user = userDAO.findById(currentUser.getId());
        if (user == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản.");
        }

        user.setFullname(fullname);
        user.setEmail(email);
        userDAO.update(user);
        currentUser.setFullname(fullname);
        currentUser.setEmail(email);
    }

    private void handleChangePassword(HttpServletRequest req, User currentUser) {
        String currentPassword = trim(req.getParameter("currentPassword"));
        String newPassword = trim(req.getParameter("newPassword"));
        String confirmPassword = trim(req.getParameter("confirmPassword"));

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ mật khẩu.");
        }
        if (!currentUser.getPassword().equals(currentPassword)) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
        }
        if (newPassword.length() < 4) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 4 ký tự.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Xác nhận mật khẩu không khớp.");
        }

        User user = userDAO.findById(currentUser.getId());
        if (user == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản.");
        }

        user.setPassword(newPassword);
        userDAO.update(user);
        currentUser.setPassword(newPassword);
    }

    private User getCurrentUser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=" + url("Vui lòng đăng nhập để tiếp tục"));
            return null;
        }
        return user;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String url(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}