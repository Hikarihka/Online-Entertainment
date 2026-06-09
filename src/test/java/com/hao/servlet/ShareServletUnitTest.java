package com.hao.servlet;

import com.hao.dao.ShareDAO;
import com.hao.dao.VideoDAO;
import com.hao.entity.Share;
import com.hao.entity.User;
import com.hao.entity.Video;
import jakarta.mail.internet.AddressException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class ShareServletUnitTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private ShareDAO shareDAO;

    @Mock
    private VideoDAO videoDAO;

    private ShareServlet servlet;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        servlet = org.mockito.Mockito.spy(new ShareServlet());
        servlet.setShareDAO(shareDAO);
        servlet.setVideoDAO(videoDAO);

        when(request.getSession()).thenReturn(session);
        when(request.getContextPath()).thenReturn("");
    }

    @Test
    public void testDoPost_whenUserIsNull_redirectsToLogin() throws Exception {
        System.out.println("[TEST] testDoPost_whenUserIsNull_redirectsToLogin: chưa đăng nhập -> redirect /login, không gọi DAO.");
        when(session.getAttribute("user")).thenReturn(null);
        when(request.getParameter("videoId")).thenReturn("v1");
        when(request.getParameter("emails")).thenReturn("a@gmail.com");
        when(request.getParameter("returnUrl")).thenReturn("/detail?id=v1");

        servlet.doPost(request, response);

        verify(response).sendRedirect(eq("/login?error=Vui+l%C3%B2ng+%C4%91%C4%83ng+nh%E1%BA%ADp+%C4%91%E1%BB%83+chia+s%E1%BA%BB+video"));
        verifyNoInteractions(shareDAO, videoDAO);
    }

    @Test
    public void testDoPost_whenEmailsBlank_redirectsBackWithError() throws Exception {
        System.out.println("[TEST] testDoPost_whenEmailsBlank_redirectsBackWithError: email rỗng -> redirect back với error.");
        User user = mock(User.class);
        when(session.getAttribute("user")).thenReturn(user);
        when(request.getParameter("videoId")).thenReturn("v1");
        when(request.getParameter("emails")).thenReturn("   ");
        when(request.getParameter("returnUrl")).thenReturn("/detail?id=v1");

        servlet.doPost(request, response);

        verify(response).sendRedirect(eq("/detail?id=v1&error=Vui+l%C3%B2ng+nh%E1%BA%ADp+%C3%ADt+nh%E1%BA%A5t+m%E1%BB%99t+email+%C4%91%E1%BB%83+chia+s%E1%BA%BB."));
        verifyNoInteractions(videoDAO, shareDAO);
    }

    @Test
    public void testDoPost_whenVideoNotFound_redirectsBackWithError() throws Exception {
        System.out.println("[TEST] testDoPost_whenVideoNotFound_redirectsBackWithError: video không tồn tại -> redirect back với error.");
        User user = mock(User.class);
        when(session.getAttribute("user")).thenReturn(user);
        when(request.getParameter("videoId")).thenReturn("v1");
        when(request.getParameter("emails")).thenReturn("a@gmail.com");
        when(request.getParameter("returnUrl")).thenReturn("/detail?id=v1");
        when(videoDAO.findById("v1")).thenReturn(null);

        servlet.doPost(request, response);

        verify(videoDAO).findById("v1");
        verify(response).sendRedirect(eq("/detail?id=v1&error=Kh%C3%B4ng+t%C3%ACm+th%E1%BA%A5y+video+c%E1%BA%A7n+chia+s%E1%BA%BB."));
        verifyNoInteractions(shareDAO);
    }

    @Test
    public void testDoPost_whenShareMailSuccess_createsShareAndRedirects() throws Exception {
        System.out.println("[TEST] testDoPost_whenShareMailSuccess_createsShareAndRedirects: email hợp lệ -> tạo Share và redirect back.");
        User user = mock(User.class);
        Video video = mock(Video.class);
        when(session.getAttribute("user")).thenReturn(user);
        when(request.getParameter("videoId")).thenReturn("v1");
        when(request.getParameter("emails")).thenReturn("a@gmail.com,b@gmail.com");
        when(request.getParameter("returnUrl")).thenReturn("/detail?id=v1");
        when(videoDAO.findById("v1")).thenReturn(video);
        doNothing().when(servlet).sendShareMail(request, user, video, "a@gmail.com,b@gmail.com");

        servlet.doPost(request, response);

        ArgumentCaptor<Share> shareCaptor = ArgumentCaptor.forClass(Share.class);
        verify(shareDAO).create(shareCaptor.capture());
        assertEquals(user, shareCaptor.getValue().getUser());
        assertEquals(video, shareCaptor.getValue().getVideo());
        assertEquals("a@gmail.com,b@gmail.com", shareCaptor.getValue().getEmails());
        verify(response).sendRedirect(eq("/detail?id=v1&message=%C4%90%C3%A3+l%C6%B0u+th%C3%B4ng+tin+chia+s%E1%BA%BB+video."));
    }

    @Test
    public void testDoPost_whenShareMailInvalidEmail_redirectsBackWithError() throws Exception {
        System.out.println("[TEST] testDoPost_whenShareMailInvalidEmail_redirectsBackWithError: email không hợp lệ -> không tạo Share, redirect back với error.");
        User user = mock(User.class);
        Video video = mock(Video.class);
        when(session.getAttribute("user")).thenReturn(user);
        when(request.getParameter("videoId")).thenReturn("v1");
        when(request.getParameter("emails")).thenReturn("bad-email");
        when(request.getParameter("returnUrl")).thenReturn("/detail?id=v1");
        when(videoDAO.findById("v1")).thenReturn(video);
        doThrow(new AddressException("bad", "bad-email")).when(servlet).sendShareMail(request, user, video, "bad-email");

        servlet.doPost(request, response);

        verify(shareDAO, org.mockito.Mockito.never()).create(any());
        verify(response).sendRedirect(eq("/detail?id=v1&error=Email+kh%C3%B4ng+h%E1%BB%A3p+l%E1%BB%87%3A+bad-email"));
    }
}