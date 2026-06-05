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

public class FavoriteServletUnitTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    @InjectMocks
    private FavoriteServlet servlet;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(request.getSession()).thenReturn(session);
    }

    @Test
    public void testAddFavorite_success_redirects() throws Exception {
        System.out.println("[TEST] Favorite: thêm video vào favorites thành công — redirect/OK");
        when(request.getParameter("action")).thenReturn("add");
        when(request.getParameter("videoId")).thenReturn("5");

        servlet.doPost(request, response);

        verify(response, atLeastOnce()).sendRedirect(anyString());
    }

    @Test
    public void testRemoveFavorite_success_redirects() throws Exception {
        System.out.println("[TEST] Favorite: xóa favorite thành công — redirect/OK");
        when(request.getParameter("action")).thenReturn("remove");
        when(request.getParameter("videoId")).thenReturn("5");

        servlet.doPost(request, response);

        verify(response, atLeastOnce()).sendRedirect(anyString());
    }
}
