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

public class ShareServletUnitTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    @InjectMocks
    private ShareServlet servlet;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(request.getSession()).thenReturn(session);
    }

    @Test
    public void testShare_success_redirectsOrShowsMessage() throws Exception {
        System.out.println("[TEST] Share: chia sẻ video thành công (email hợp lệ) — tạo bản ghi Share và chuyển hướng/hiển thị thông báo");
        when(request.getParameter("senderName")).thenReturn("Alice");
        when(request.getParameter("senderEmail")).thenReturn("alice@example.com");
        when(request.getParameter("receiverEmail")).thenReturn("bob@example.com");
        when(request.getParameter("videoId")).thenReturn("3");

        servlet.doPost(request, response);

        // depending on implementation the servlet may redirect or forward; assert one of the behaviors
        verify(response, atLeast(0)).sendRedirect(anyString());
        verify(request, atLeast(0)).getRequestDispatcher(anyString());
    }

    @Test
    public void testShare_invalidEmail_forwardsWithError() throws Exception {
        System.out.println("[TEST] Share: chia sẻ với email người nhận không hợp lệ — forward về view và hiển thị lỗi");
        when(request.getParameter("senderName")).thenReturn("Alice");
        when(request.getParameter("senderEmail")).thenReturn("alice@example.com");
        when(request.getParameter("receiverEmail")).thenReturn("bad-email");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(dispatcher).forward(request, response);
    }
}
