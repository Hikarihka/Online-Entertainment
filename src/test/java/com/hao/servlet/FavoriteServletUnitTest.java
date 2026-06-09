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
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class FavoriteServletUnitTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    @Mock
    private FavoriteDAO favoriteDAO;

    @Mock
    private VideoDAO videoDAO;

    private FavoriteServlet servlet;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        servlet = new FavoriteServlet();
        servlet.setFavoriteDAO(favoriteDAO);
        servlet.setVideoDAO(videoDAO);

        when(request.getSession()).thenReturn(session);
        when(request.getContextPath()).thenReturn("");
    }

    @Test
    public void testDoGet_whenUserIsNull_redirectsToLogin() throws Exception {
        System.out.println("[TEST] testDoGet_whenUserIsNull_redirectsToLogin: chưa đăng nhập -> redirect /login.");
        when(session.getAttribute("user")).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect(eq("/login?error=Vui+l%C3%B2ng+%C4%91%C4%83ng+nh%E1%BA%ADp+%C4%91%E1%BB%83+xem+danh+s%C3%A1ch+y%C3%AAu+th%C3%ADch"));
        verifyNoInteractions(favoriteDAO, videoDAO, dispatcher);
    }

    @Test
    public void testDoGet_whenUserHasFavorites_forwardsToLayoutWithFilteredList() throws Exception {
        System.out.println("[TEST] testDoGet_whenUserHasFavorites_forwardsToLayoutWithFilteredList: có user -> load favorites, lọc video và forward layout.");
        User user = mock(User.class);
        Video activeVideo = mock(Video.class);
        Video inactiveVideo = mock(Video.class);
        Favorite activeFavorite = mock(Favorite.class);
        Favorite inactiveFavorite = mock(Favorite.class);
        Favorite nullVideoFavorite = mock(Favorite.class);

        when(session.getAttribute("user")).thenReturn(user);
        when(request.getRequestDispatcher("/views/customer/layout.jsp")).thenReturn(dispatcher);
        when(activeVideo.getId()).thenReturn("v1");
        when(activeVideo.getActive()).thenReturn(Boolean.TRUE);
        when(inactiveVideo.getActive()).thenReturn(Boolean.FALSE);
        when(activeFavorite.getVideo()).thenReturn(activeVideo);
        when(inactiveFavorite.getVideo()).thenReturn(inactiveVideo);
        when(nullVideoFavorite.getVideo()).thenReturn(null);
        when(favoriteDAO.findByUser(user)).thenReturn(new ArrayList<>(List.of(activeFavorite, inactiveFavorite, nullVideoFavorite)));

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("currentUser"), eq(user));
        verify(request).setAttribute(eq("view"), eq("favorites.jsp"));
        verify(dispatcher).forward(request, response);
        verify(favoriteDAO).findByUser(user);
    }

    @Test
    public void testDoPost_whenUserIsNull_redirectsToLogin() throws Exception {
        System.out.println("[TEST] testDoPost_whenUserIsNull_redirectsToLogin: chưa đăng nhập -> redirect /login, không gọi DAO.");
        when(session.getAttribute("user")).thenReturn(null);
        when(request.getParameter("videoId")).thenReturn("v1");
        when(request.getParameter("returnUrl")).thenReturn("/detail?id=v1");

        servlet.doPost(request, response);

        verify(response).sendRedirect(eq("/login?error=Vui+l%C3%B2ng+%C4%91%C4%83ng+nh%E1%BA%ADp+%C4%91%E1%BB%83+like+video"));
        verifyNoInteractions(favoriteDAO, videoDAO);
    }

    @Test
    public void testDoPost_whenVideoNotFound_redirectsBackWithError() throws Exception {
        System.out.println("[TEST] testDoPost_whenVideoNotFound_redirectsBackWithError: video không tồn tại/bị ẩn -> redirect back với error.");
        User user = mock(User.class);
        when(session.getAttribute("user")).thenReturn(user);
        when(request.getParameter("videoId")).thenReturn("v1");
        when(request.getParameter("returnUrl")).thenReturn("/detail?id=v1");
        when(videoDAO.findById("v1")).thenReturn(null);

        servlet.doPost(request, response);

        verify(videoDAO).findById("v1");
        verify(response).sendRedirect(eq("/detail?id=v1&error=Video+khong+ton+tai+hoac+da+bi+an."));
        verifyNoInteractions(favoriteDAO);
    }

    @Test
    public void testDoPost_whenFavoriteNotExist_createsFavoriteAndRedirects() throws Exception {
        System.out.println("[TEST] testDoPost_whenFavoriteNotExist_createsFavoriteAndRedirects: chưa có favorite -> tạo mới favorite và redirect back.");
        User user = mock(User.class);
        Video video = mock(Video.class);

        when(session.getAttribute("user")).thenReturn(user);
        when(request.getParameter("videoId")).thenReturn("v1");
        when(request.getParameter("returnUrl")).thenReturn("/detail?id=v1");
        when(videoDAO.findById("v1")).thenReturn(video);
        when(video.getActive()).thenReturn(Boolean.TRUE);
        when(favoriteDAO.findByUserAndVideo(user, video)).thenReturn(null);

        servlet.doPost(request, response);

        ArgumentCaptor<Favorite> favoriteCaptor = ArgumentCaptor.forClass(Favorite.class);
        verify(favoriteDAO).create(favoriteCaptor.capture());
        assertEquals(user, favoriteCaptor.getValue().getUser());
        assertEquals(video, favoriteCaptor.getValue().getVideo());
        verify(response).sendRedirect(eq("/detail?id=v1&message=%C4%90%C3%A3+th%C3%AAm+video+v%C3%A0o+danh+s%C3%A1ch+y%C3%AAu+th%C3%ADch."));
    }

    @Test
    public void testDoPost_whenFavoriteExists_deletesFavoriteAndRedirects() throws Exception {
        System.out.println("[TEST] testDoPost_whenFavoriteExists_deletesFavoriteAndRedirects: đã có favorite -> xóa theo id và redirect back.");
        User user = mock(User.class);
        Video video = mock(Video.class);
        Favorite existed = mock(Favorite.class);

        when(session.getAttribute("user")).thenReturn(user);
        when(request.getParameter("videoId")).thenReturn("v1");
        when(request.getParameter("returnUrl")).thenReturn("/detail?id=v1");
        when(videoDAO.findById("v1")).thenReturn(video);
        when(video.getActive()).thenReturn(Boolean.TRUE);
        when(favoriteDAO.findByUserAndVideo(user, video)).thenReturn(existed);
        when(existed.getId()).thenReturn(99L);

        servlet.doPost(request, response);

        verify(favoriteDAO).deleteById(99L);
        verify(response).sendRedirect(eq("/detail?id=v1&message=%C4%90%C3%A3+b%E1%BB%8F+th%C3%ADch+video."));
    }
}