package com.hao.servlet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

import com.hao.dao.UserDAO;
import com.hao.entity.User;

public class LoginServletUnitTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    @InjectMocks
    private LoginServlet servlet;

    @Mock
    private UserDAO userDAO;

    @Mock
    private User user;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(request.getSession()).thenReturn(session);
        servlet.setUserDAO(userDAO);
        when(request.getRequestURI()).thenReturn("/login");
        when(request.getContextPath()).thenReturn("");
    }

    @Test
    public void testLoginSuccess_redirectsToIndex() throws Exception {
        System.out.println("[TEST] Login: kiểm tra đăng nhập thành công — kịch bản:\n  - request URI: /login\n  - params: username=user1, password=pass1\nKỳ vọng (expected): gọi userDAO.findByIdIncludeInactive('user1'), lưu user vào session, redirect về /index (non-admin).\nNếu servlet đi sai flow, các verify bên dưới sẽ fail và in stacktrace.");
        when(request.getParameter("username")).thenReturn("user1");
        when(request.getParameter("password")).thenReturn("pass1");
        when(request.getContextPath()).thenReturn("");
        when(userDAO.findByIdIncludeInactive("user1")).thenReturn(user);
        when(user.getActive()).thenReturn(Boolean.TRUE);
        when(user.getPassword()).thenReturn("pass1");
        when(user.getAdmin()).thenReturn(Boolean.FALSE);

        servlet.doPost(request, response);

        // Kiểm tra DAO được gọi
        verify(userDAO).findByIdIncludeInactive("user1");
        // Kiểm tra session lưu user
        verify(session).setAttribute(eq("user"), eq(user));
        // Kiểm tra redirect về trang khách (không phải admin)
        verify(response).sendRedirect("/index");
    }

    @Test
    public void testLoginFailure_forwardsToLoginWithError() throws Exception {
        System.out.println("[TEST] Login: kiểm tra đăng nhập thất bại (mật khẩu sai) — kịch bản:\n  - request URI: /login\n  - params: username=user1, password=wrong\nKỳ vọng (expected): gọi userDAO.findByIdIncludeInactive('user1'), detect password mismatch, set request.attribute 'error' với thông báo, set view '/views/customer/login.jsp', và forward tới layout.jsp.");
        when(request.getParameter("username")).thenReturn("user1");
        when(request.getParameter("password")).thenReturn("wrong");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(userDAO.findByIdIncludeInactive("user1")).thenReturn(user);
        when(user.getActive()).thenReturn(Boolean.TRUE);
        when(user.getPassword()).thenReturn("pass1");

        servlet.doPost(request, response);

        // Kiểm tra DAO được gọi
        verify(userDAO).findByIdIncludeInactive("user1");
        // Kiểm tra servlet đặt thông báo lỗi và view
        verify(request).setAttribute(eq("error"), anyString());
        verify(request).setAttribute(eq("view"), eq("/views/customer/login.jsp"));
        // Kiểm tra forward tới layout
        verify(dispatcher).forward(request, response);
    }
}
