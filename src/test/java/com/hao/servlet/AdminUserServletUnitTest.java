package com.hao.servlet;

import com.hao.dao.UserDAO;
import com.hao.entity.User;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class AdminUserServletUnitTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;
    @Mock private UserDAO userDAO;

    private AdminUserServlet servlet;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        servlet = new AdminUserServlet();
        servlet.setUserDAO(userDAO);
        when(request.getSession()).thenReturn(session);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/views/admin/user.jsp")).thenReturn(dispatcher);
    }

    private String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @Test
    public void TC017_doGet_loadsUserListAndForwards() throws Exception {
        System.out.println("[TEST] TC017 - AdminUserServlet GET: load danh sách user, set attributes và forward view.");
        User u1 = mock(User.class);
        User u2 = mock(User.class);
        when(u1.getId()).thenReturn("u1");
        when(u1.getAdmin()).thenReturn(Boolean.TRUE);
        when(u1.getFullname()).thenReturn("Admin One");
        when(u1.getEmail()).thenReturn("a@x.com");
        when(u2.getId()).thenReturn("u2");
        when(u2.getAdmin()).thenReturn(Boolean.FALSE);
        when(u2.getFullname()).thenReturn("Member Two");
        when(u2.getEmail()).thenReturn("b@x.com");
        when(userDAO.findAll()).thenReturn(List.of(u1, u2));

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("users"), any());
        verify(request).setAttribute(eq("totalUsers"), eq(2));
        verify(request).setAttribute(eq("adminCount"), eq(1L));
        verify(request).setAttribute(eq("memberCount"), eq(1L));
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void TC018_doPost_deleteUser_success_redirectsWithMessage() throws Exception {
        System.out.println("[TEST] TC018 - AdminUserServlet POST delete: xóa user thành công và redirect message.");
        User target = mock(User.class);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("u2");
        when(userDAO.findById("u2")).thenReturn(target);
        when(target.getAdmin()).thenReturn(Boolean.FALSE);
        User currentUser = mock(User.class);
        when(currentUser.getId()).thenReturn("admin1");
        when(session.getAttribute("user")).thenReturn(currentUser);

        servlet.doPost(request, response);

        verify(userDAO).deleteById("u2");
        verify(response).sendRedirect("/admin/user?message=" + enc("Da xoa tai khoan khoi he thong."));
    }

    @Test
    public void TC018_doPost_deleteMissingUser_redirectsError() throws Exception {
        System.out.println("[TEST] TC018 - AdminUserServlet POST delete: user không tồn tại -> redirect error.");
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("missing");
        when(userDAO.findById("missing")).thenReturn(null);

        servlet.doPost(request, response);

        verify(userDAO, never()).deleteById(anyString());
        verify(response).sendRedirect("/admin/user?error=" + enc("Khong tim thay tai khoan can xoa."));
    }

    @Test
    public void TC018_doPost_saveNewUser_successCreatesUser() throws Exception {
        System.out.println("[TEST] TC018 - AdminUserServlet POST save: tạo user mới thành công.");
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("newUser");
        when(request.getParameter("fullname")).thenReturn("New User");
        when(request.getParameter("email")).thenReturn("new@x.com");
        when(request.getParameter("password")).thenReturn("1234");
        when(request.getParameter("admin")).thenReturn("on");
        when(userDAO.findById("newUser")).thenReturn(null);
        when(userDAO.findByEmail("new@x.com")).thenReturn(null);

        servlet.doPost(request, response);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDAO).create(captor.capture());
        assertEquals("newUser", captor.getValue().getId());
        assertEquals(Boolean.TRUE, captor.getValue().getAdmin());
        verify(response).sendRedirect("/admin/user?message=" + enc("Da luu thay doi tai khoan."));
    }
}