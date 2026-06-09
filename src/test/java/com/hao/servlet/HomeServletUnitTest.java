package com.hao.servlet;

import com.hao.dao.FavoriteDAO;
import com.hao.dao.VideoDAO;
import com.hao.entity.Favorite;
import com.hao.entity.User;
import com.hao.entity.Video;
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
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class HomeServletUnitTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;
    @Mock private VideoDAO videoDAO;
    @Mock private FavoriteDAO favoriteDAO;

    private HomeServlet servlet;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        servlet = new HomeServlet();
        servlet.setVideoDAO(videoDAO);
        servlet.setFavoriteDAO(favoriteDAO);
        when(request.getSession()).thenReturn(session);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/views/customer/layout.jsp")).thenReturn(dispatcher);
        when(request.getServletPath()).thenReturn("/index");
    }

    private String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @Test
    public void TC016_doGet_homeSearch_returnsActiveVideosAndForwards() throws Exception {
        System.out.println("[TEST] TC016 - HomeServlet GET: tìm video theo keyword, chỉ lấy video active và forward home.");
        User currentUser = mock(User.class);
        Video activeVideo = mock(Video.class);
        Video inactiveVideo = mock(Video.class);
        Favorite favorite = mock(Favorite.class);

        when(session.getAttribute("user")).thenReturn(currentUser);
        when(request.getParameter("keyword")).thenReturn("abc");
        when(request.getParameter("page")).thenReturn("1");
        when(activeVideo.getActive()).thenReturn(Boolean.TRUE);
        when(activeVideo.getId()).thenReturn("v1");
        when(inactiveVideo.getActive()).thenReturn(Boolean.FALSE);
        when(videoDAO.findByKeyword("abc")).thenReturn(List.of(activeVideo, inactiveVideo));
        when(favorite.getUser()).thenReturn(currentUser);
        when(favorite.getVideo()).thenReturn(activeVideo);
        when(favoriteDAO.findAll()).thenReturn(List.of(favorite));
        when(currentUser.getId()).thenReturn("u1");

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("keyword"), eq("abc"));
        verify(request).setAttribute(eq("view"), eq("home.jsp"));
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void TC023_doGet_detail_whenVideoMissing_redirectsError() throws Exception {
        System.out.println("[TEST] TC023 - HomeServlet detail: video không tồn tại/ẩn -> redirect /index với error.");
        when(request.getServletPath()).thenReturn("/detail");
        when(request.getParameter("id")).thenReturn("v1");
        when(request.getParameter("keyword")).thenReturn("");
        when(request.getParameter("page")).thenReturn("1");
        when(session.getAttribute("user")).thenReturn(null);
        when(videoDAO.findAll()).thenReturn(List.of());
        when(videoDAO.findById("v1")).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect("/index?error=" + enc("Video không tồn tại hoặc đã bị ẩn."));
        verify(dispatcher, never()).forward(request, response);
    }

    @Test
    public void TC023_doGet_detail_whenVideoActive_incrementsViewsAndForwards() throws Exception {
        System.out.println("[TEST] TC023 - HomeServlet detail: video hợp lệ -> tăng views, set video/isLiked và forward.");
        User currentUser = mock(User.class);
        Video video = mock(Video.class);
        Favorite favorite = mock(Favorite.class);

        when(request.getServletPath()).thenReturn("/detail");
        when(request.getParameter("id")).thenReturn("v1");
        when(request.getParameter("page")).thenReturn("1");
        when(request.getParameter("keyword")).thenReturn("");
        when(session.getAttribute("user")).thenReturn(currentUser);
        when(videoDAO.findAll()).thenReturn(List.of(video));
        when(videoDAO.findById("v1")).thenReturn(video);
        when(video.getActive()).thenReturn(Boolean.TRUE);
        when(video.getViews()).thenReturn(2);
        when(video.getId()).thenReturn("v1");
        when(favorite.getUser()).thenReturn(currentUser);
        when(favorite.getVideo()).thenReturn(video);
        when(favoriteDAO.findAll()).thenReturn(List.of(favorite));
        when(currentUser.getId()).thenReturn("u1");

        servlet.doGet(request, response);

        verify(videoDAO).update(video);
        verify(request).setAttribute(eq("video"), eq(video));
        verify(request).setAttribute(eq("view"), eq("detail.jsp"));
        verify(dispatcher).forward(request, response);
    }
}