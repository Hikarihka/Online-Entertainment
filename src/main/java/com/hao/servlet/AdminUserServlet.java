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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@WebServlet("/admin/user")
public class AdminUserServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAOImpl();

    public void setUserDAO(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        loadUserData(req);
        req.getRequestDispatcher("/views/admin/user.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");

        try {
            if ("save".equalsIgnoreCase(action)) {
                handleSave(req);
                redirectWithMessage(req, resp, "Da luu thay doi tai khoan.");
                return;
            }

            if ("toggleAdmin".equalsIgnoreCase(action)) {
                handleToggleAdmin(req);
                redirectWithMessage(req, resp, "Da cap nhat quyen tai khoan.");
                return;
            }

            if ("delete".equalsIgnoreCase(action)) {
                handleDelete(req);
                redirectWithMessage(req, resp, "Da xoa tai khoan khoi he thong.");
                return;
            }

            redirectWithError(req, resp, "Hanh dong khong hop le.");
        } catch (IllegalArgumentException ex) {
            redirectWithError(req, resp, ex.getMessage());
        } catch (Exception ex) {
            redirectWithError(req, resp, "Loi he thong: " + ex.getMessage());
        }
    }

    private void loadUserData(HttpServletRequest req) {
        List<User> sourceUsers = new ArrayList<>(userDAO.findAll());
        sourceUsers.sort(Comparator.comparing(User::getId, String.CASE_INSENSITIVE_ORDER));

        String search = req.getParameter("search");
        List<User> filteredUsers = new ArrayList<>(sourceUsers);
        if (search != null && !search.trim().isEmpty()) {
            String keyword = search.trim().toLowerCase();
            filteredUsers.removeIf(user -> {
                String id = safeLower(user.getId());
                String fullname = safeLower(user.getFullname());
                String email = safeLower(user.getEmail());
                return !(id.contains(keyword) || fullname.contains(keyword) || email.contains(keyword));
            });
        }

        User editingUser = null;
        String editId = req.getParameter("edit");
        if (editId != null && !editId.trim().isEmpty()) {
            editingUser = userDAO.findById(editId.trim());
        }

        long adminCount = sourceUsers.stream().filter(user -> Boolean.TRUE.equals(user.getAdmin())).count();
        long memberCount = sourceUsers.size() - adminCount;

        req.setAttribute("users", filteredUsers);
        req.setAttribute("editingUser", editingUser);
        req.setAttribute("search", search == null ? "" : search);
        req.setAttribute("totalUsers", sourceUsers.size());
        req.setAttribute("adminCount", adminCount);
        req.setAttribute("memberCount", memberCount);
    }

    private void handleSave(HttpServletRequest req) {
        String id = trim(req.getParameter("id"));
        String fullname = trim(req.getParameter("fullname"));
        String email = trim(req.getParameter("email"));
        String password = trim(req.getParameter("password"));
        boolean admin = "on".equalsIgnoreCase(req.getParameter("admin")) || "true".equalsIgnoreCase(req.getParameter("admin"));

        if (id.isEmpty() || fullname.isEmpty() || email.isEmpty()) {
            throw new IllegalArgumentException("Vui long nhap day du ma tai khoan, ho ten va email.");
        }

        User existing = userDAO.findById(id);
        User emailOwner = userDAO.findByEmail(email);

        if (existing == null) {
            if (password.isEmpty()) {
                throw new IllegalArgumentException("Vui long nhap mat khau cho tai khoan moi.");
            }

            if (emailOwner != null) {
                if (Boolean.TRUE.equals(emailOwner.getActive()) && !id.equalsIgnoreCase(emailOwner.getId())) {
                    throw new IllegalArgumentException("Email đã được sử dụng bởi tài khoản khác.");
                }

                if (!Boolean.TRUE.equals(emailOwner.getActive())) {
                    emailOwner.setFullname(fullname);
                    emailOwner.setEmail(email);
                    emailOwner.setPassword(password);
                    emailOwner.setAdmin(admin);
                    emailOwner.setActive(Boolean.TRUE);
                    userDAO.update(emailOwner);
                    syncCurrentSessionUser(req, emailOwner);
                    return;
                }
            }

            User user = new User();
            user.setId(id);
            user.setFullname(fullname);
            user.setEmail(email);
            user.setPassword(password);
            user.setAdmin(admin);
            user.setActive(Boolean.TRUE);
            userDAO.create(user);
            syncCurrentSessionUser(req, user);
            return;
        }

        if (emailOwner != null && !id.equalsIgnoreCase(emailOwner.getId())) {
            throw new IllegalArgumentException("Email đã được sử dụng bởi tài khoản khác.");
        }

        existing.setFullname(fullname);
        existing.setEmail(email);
        if (!password.isEmpty()) {
            existing.setPassword(password);
        }
        existing.setAdmin(admin);
        existing.setActive(Boolean.TRUE);
        userDAO.update(existing);
        syncCurrentSessionUser(req, existing);
    }

    private void handleToggleAdmin(HttpServletRequest req) {
        String id = trim(req.getParameter("id"));
        User user = userDAO.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("Khong tim thay tai khoan can cap nhat.");
        }

        User currentUser = (User) req.getSession().getAttribute("user");
        boolean newAdminValue = !Boolean.TRUE.equals(user.getAdmin());

        if (currentUser != null && currentUser.getId().equalsIgnoreCase(user.getId()) && !newAdminValue) {
            throw new IllegalArgumentException("Khong the tu thu hoi quyen quan tri cua tai khoan dang dang nhap.");
        }

        if (!newAdminValue) {
            long adminCount = userDAO.findAll().stream().filter(item -> Boolean.TRUE.equals(item.getAdmin())).count();
            if (Boolean.TRUE.equals(user.getAdmin()) && adminCount <= 1) {
                throw new IllegalArgumentException("He thong phai con it nhat mot tai khoan quan tri.");
            }
        }

        user.setAdmin(newAdminValue);
        userDAO.update(user);
    }

    private void handleDelete(HttpServletRequest req) {
        String id = trim(req.getParameter("id"));
        User user = userDAO.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("Khong tim thay tai khoan can xoa.");
        }

        User currentUser = (User) req.getSession().getAttribute("user");
        if (currentUser != null && currentUser.getId().equalsIgnoreCase(user.getId())) {
            throw new IllegalArgumentException("Khong the xoa tai khoan dang dang nhap.");
        }

        if (Boolean.TRUE.equals(user.getAdmin())) {
            long adminCount = userDAO.findAll().stream().filter(item -> Boolean.TRUE.equals(item.getAdmin())).count();
            if (adminCount <= 1) {
                throw new IllegalArgumentException("He thong phai con it nhat mot tai khoan quan tri.");
            }
        }

        userDAO.deleteById(id);
    }

    private void redirectWithMessage(HttpServletRequest req, HttpServletResponse resp, String message) throws IOException {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        resp.sendRedirect(req.getContextPath() + "/admin/user?message=" + encoded);
    }

    private void redirectWithError(HttpServletRequest req, HttpServletResponse resp, String message) throws IOException {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        resp.sendRedirect(req.getContextPath() + "/admin/user?error=" + encoded);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String safeLower(String value) {
        return value == null ? "" : value.toLowerCase();
    }

    private void syncCurrentSessionUser(HttpServletRequest req, User updatedUser) {
        User currentUser = (User) req.getSession().getAttribute("user");
        if (currentUser != null && currentUser.getId() != null && currentUser.getId().equalsIgnoreCase(updatedUser.getId())) {
            req.getSession().setAttribute("user", updatedUser);
        }
    }
}
