package com.hao.servlet;

import com.hao.dao.UserDAO;
import com.hao.entity.User;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class AccountServletUnitTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;
    @Mock private UserDAO userDAO;

    private AccountServlet servlet;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        servlet = new AccountServlet();
        servlet.setUserDAO(userDAO);
        when(request.getSession()).thenReturn(session);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/views/customer/layout.jsp")).thenReturn(dispatcher);
    }

    private String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @Test
    public void TC007_doPost_changePasswordSuccess_redirectsWithMessage() throws Exception {
        System.out.println("[TEST] TC007 - changePassword thành công: đúng mật khẩu hiện tại, đổi mật khẩu và redirect thông báo.");
        User currentUser = mock(User.class);
        User persisted = mock(User.class);
        when(session.getAttribute("user")).thenReturn(currentUser);
        when(currentUser.getId()).thenReturn("u1");
        when(currentUser.getPassword()).thenReturn("old");
        when(request.getParameter("action")).thenReturn("changePassword");
        when(request.getParameter("currentPassword")).thenReturn("old");
        when(request.getParameter("newPassword")).thenReturn("new1");
        when(request.getParameter("confirmPassword")).thenReturn("new1");
        when(userDAO.findById("u1")).thenReturn(persisted);

        servlet.doPost(request, response);

        verify(userDAO).findById("u1");
        verify(userDAO).update(persisted);
        verify(response).sendRedirect("/account?page=password&message=" + enc("Đã đổi mật khẩu."));
    }

    @Test
    public void TC008_doPost_changePasswordWrongCurrent_redirectsWithError() throws Exception {
        System.out.println("[TEST] TC008 - changePassword thất bại: mật khẩu hiện tại sai, redirect về password với error.");
        User currentUser = mock(User.class);
        when(session.getAttribute("user")).thenReturn(currentUser);
        when(currentUser.getId()).thenReturn("u1");
        when(currentUser.getPassword()).thenReturn("old");
        when(request.getParameter("action")).thenReturn("changePassword");
        when(request.getParameter("currentPassword")).thenReturn("wrong");
        when(request.getParameter("newPassword")).thenReturn("new1");
        when(request.getParameter("confirmPassword")).thenReturn("new1");

        servlet.doPost(request, response);

        verify(userDAO, never()).findById(anyString());
        verify(userDAO, never()).update(any());
        verify(response).sendRedirect("/account?page=password&error=" + enc("Mật khẩu hiện tại không đúng."));
    }

    @Test
    public void TC023_doGet_whenSessionMissing_redirectsToLogin() throws Exception {
        System.out.println("[TEST] TC023 - AccountServlet không có session user: redirect về /login.");
        when(session.getAttribute("user")).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect("/login?error=" + enc("Vui lòng đăng nhập để tiếp tục"));
        verifyNoInteractions(userDAO, dispatcher);
    }
}