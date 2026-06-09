package com.hao.servlet;

import com.hao.dao.UserDAO;
import com.hao.entity.User;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginServletTest {

    private LoginServlet servlet;
    private UserDAO userDAO;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new LoginServlet();
        userDAO = mock(UserDAO.class);

        Field field = LoginServlet.class.getDeclaredField("userDAO");
        field.setAccessible(true);
        field.set(servlet, userDAO);
    }

    @Test
    void doGet_logoutRedirectsToIndexAndRemovesUserFromSession() throws Exception {
        System.out.println("[TEST] TC004 - doGet_logoutRedirectsToIndexAndRemovesUserFromSession: logout -> xóa session user và redirect /index.");
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);

        when(request.getRequestURI()).thenReturn("/app/logout");
        when(request.getContextPath()).thenReturn("/app");
        when(request.getSession()).thenReturn(session);

        servlet.doGet(request, response);

        verify(session).removeAttribute("user");
        verify(response).sendRedirect("/app/index");
        System.out.println("[OK] TC004 -> session cleared, redirected to /app/index.");
    }

    @Test
    void doGet_registerForwardsToRegisterView() throws Exception {
        System.out.println("[TEST] TC005 - doGet_registerForwardsToRegisterView: register -> forward trang đăng ký.");
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);

        when(request.getRequestURI()).thenReturn("/app/register");
        when(request.getRequestDispatcher("/views/customer/layout.jsp")).thenReturn(dispatcher);
        doNothing().when(dispatcher).forward(request, response);

        servlet.doGet(request, response);

        verify(request).setAttribute("view", "/views/customer/register.jsp");
        verify(dispatcher).forward(request, response);
        System.out.println("[OK] TC005 -> forwarded to register view.");
    }

    @Test
    void doPost_loginSuccessSetsSessionAndRedirects() throws Exception {
        System.out.println("[TEST] TC001 - doPost_loginSuccessSetsSessionAndRedirects: login thành công -> set session user và redirect.");
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        User user = mock(User.class);

        when(request.getRequestURI()).thenReturn("/app/login");
        when(request.getParameter("username")).thenReturn("  demo ");
        when(request.getParameter("password")).thenReturn("secret");
        when(request.getParameter("rememberMe")).thenReturn("on");
        when(request.getContextPath()).thenReturn("/app");
        when(request.getSession()).thenReturn(session);
        when(userDAO.findByIdIncludeInactive("demo")).thenReturn(user);
        when(user.getActive()).thenReturn(Boolean.TRUE);
        when(user.getPassword()).thenReturn("secret");
        when(user.getAdmin()).thenReturn(Boolean.FALSE);

        servlet.doPost(request, response);

        verify(session).setAttribute("user", user);
        verify(response).sendRedirect("/app/index");
        System.out.println("[OK] TC001 -> user stored in session and redirected to /app/index.");
    }

    @Test
    void doPost_loginInvalidForwardsToLoginViewWithError() throws Exception {
        System.out.println("[TEST] TC002 - doPost_loginInvalidForwardsToLoginViewWithError: login sai -> forward login và set error.");
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);

        when(request.getRequestURI()).thenReturn("/app/login");
        when(request.getParameter("username")).thenReturn("demo");
        when(request.getParameter("password")).thenReturn("wrong");
        when(request.getParameter("rememberMe")).thenReturn("off");
        when(request.getRequestDispatcher("/views/customer/layout.jsp")).thenReturn(dispatcher);
        when(userDAO.findByIdIncludeInactive("demo")).thenReturn(null);
        doNothing().when(dispatcher).forward(request, response);

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Tài khoản không tồn tại!");
        verify(request).setAttribute("view", "/views/customer/login.jsp");
        verify(dispatcher).forward(request, response);
        System.out.println("[OK] TC002 -> error set and login view forwarded.");
    }

    @Test
    void doPost_registerSuccessCreatesUserAndRedirects() throws Exception {
        System.out.println("[TEST] TC006 - doPost_registerSuccessCreatesUserAndRedirects: register thành công -> tạo user và redirect login.");
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        when(request.getRequestURI()).thenReturn("/app/register");
        when(request.getParameter("username")).thenReturn("demo");
        when(request.getParameter("password")).thenReturn("secret");
        when(request.getParameter("fullname")).thenReturn("Demo User");
        when(request.getParameter("email")).thenReturn("demo@example.com");
        when(request.getContextPath()).thenReturn("/app");
        when(userDAO.findById("demo")).thenReturn(null);
        when(userDAO.findByIdOrEmail("demo@example.com")).thenReturn(null);

        servlet.doPost(request, response);

        verify(userDAO).create(any(User.class));
        verify(response).sendRedirect(eq("/app/login?message=" + java.net.URLEncoder.encode(
                "Đăng ký thành công, vui lòng đăng nhập.", java.nio.charset.StandardCharsets.UTF_8)));
        System.out.println("[OK] TC006 -> user created and redirected to login.");
    }
}