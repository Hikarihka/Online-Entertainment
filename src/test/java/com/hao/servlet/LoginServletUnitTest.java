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
    public void TC001_testLoginSuccess_redirectsToIndex() throws Exception {
        System.out.println("[TEST] TC001 - testLoginSuccess_redirectsToIndex: đăng nhập thành công -> gọi DAO, lưu session, redirect /index.");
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
    public void TC002_testLoginFailure_forwardsToLoginWithError() throws Exception {
        System.out.println("[TEST] TC002 - testLoginFailure_forwardsToLoginWithError: mật khẩu sai -> gọi DAO, set error/view và forward login layout.");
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

    @Test
    public void TC003_testLoginFailure_whenUsernameBlank_setsErrorAndForwards() throws Exception {
        System.out.println("[TEST] TC003 - testLoginFailure_whenUsernameBlank_setsErrorAndForwards: username rỗng -> không login được, forward login layout.");
        when(request.getParameter("username")).thenReturn("   ");
        when(request.getParameter("password")).thenReturn("any");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(userDAO.findByIdIncludeInactive("")).thenReturn(null);

        servlet.doPost(request, response);

        verify(userDAO).findByIdIncludeInactive("");
        verify(request).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void TC022_testLoginSqlInjectionPayload_failsAndDoesNotBypass() throws Exception {
        System.out.println("[TEST] TC022 - testLoginSqlInjectionPayload_failsAndDoesNotBypass: payload SQLi không được bypass login.");
        when(request.getParameter("username")).thenReturn("' OR '1'='1");
        when(request.getParameter("password")).thenReturn("anything");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(userDAO.findByIdIncludeInactive("' OR '1'='1")).thenReturn(null);

        servlet.doPost(request, response);

        verify(userDAO).findByIdIncludeInactive("' OR '1'='1");
        verify(request).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(request, response);
    }
}
