package com.hao.servlet;

import com.hao.dao.FavoriteDAO;
import com.hao.dao.ShareDAO;
import com.hao.dao.VideoDAO;
import com.hao.entity.Favorite;
import com.hao.entity.Share;
import com.hao.entity.User;
import com.hao.entity.Video;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class AdminDashboardServletUnitTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private RequestDispatcher dispatcher;
    @Mock private VideoDAO videoDAO;
    @Mock private FavoriteDAO favoriteDAO;
    @Mock private ShareDAO shareDAO;

    private AdminDashboardServlet servlet;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        servlet = new AdminDashboardServlet();
        servlet.setVideoDAO(videoDAO);
        servlet.setFavoriteDAO(favoriteDAO);
        servlet.setShareDAO(shareDAO);
        when(request.getRequestDispatcher("/views/admin/dashboard.jsp")).thenReturn(dispatcher);
    }

    @Test
    public void TC020_doGet_populatesDashboardStatsAndForwards() throws Exception {
        System.out.println("[TEST] TC020 - AdminDashboardServlet GET: populate thống kê favorites/users/shares và forward view.");
        Video v1 = mock(Video.class);
        User user = mock(User.class);
        Favorite favorite = mock(Favorite.class);
        Share share = mock(Share.class);

        when(v1.getId()).thenReturn("v1");
        when(v1.getTitle()).thenReturn("Video A");
        when(v1.getViews()).thenReturn(20);
        when(videoDAO.findAll()).thenReturn(List.of(v1));
        when(videoDAO.findById("v1")).thenReturn(v1);
        when(request.getParameter("videoId")).thenReturn("v1");
        when(request.getParameter("sortBy")).thenReturn("favorites");

        when(favorite.getVideo()).thenReturn(v1);
        when(favorite.getUser()).thenReturn(user);
        when(favorite.getLikeDate()).thenReturn(new Date());
        when(favoriteDAO.findAll()).thenReturn(List.of(favorite));

        when(user.getFullname()).thenReturn("User One");
        when(user.getEmail()).thenReturn("u1@x.com");
        when(share.getVideo()).thenReturn(v1);
        when(share.getUser()).thenReturn(user);
        when(share.getEmails()).thenReturn("friend@x.com");
        when(share.getShareDate()).thenReturn(new Date());
        when(shareDAO.findAll()).thenReturn(List.of(share));

        servlet.doGet(request, response);

        ArgumentCaptor<Object> statsCaptor = ArgumentCaptor.forClass(Object.class);
        verify(request).setAttribute(eq("selectedVideoId"), eq("v1"));
        verify(request).setAttribute(eq("selectedVideo"), eq(v1));
        verify(request).setAttribute(eq("sortBy"), eq("favorites"));
        verify(request).setAttribute(eq("favoriteStats"), statsCaptor.capture());
        verify(request).setAttribute(eq("favoriteUsers"), any());
        verify(request).setAttribute(eq("sharedFriends"), any());
        verify(dispatcher).forward(request, response);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> stats = (List<Map<String, Object>>) statsCaptor.getValue();
        assertEquals(1, stats.size());
        assertEquals(1, stats.get(0).get("count"));
        assertEquals(20, stats.get(0).get("views"));
    }
}