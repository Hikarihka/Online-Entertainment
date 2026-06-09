package com.hao.servlet;

import com.hao.dao.VideoDAO;
import com.hao.entity.Video;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class AdminVideoServletUnitTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private RequestDispatcher dispatcher;
    @Mock private VideoDAO videoDAO;

    private AdminVideoServlet servlet;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        servlet = new AdminVideoServlet();
        servlet.setVideoDAO(videoDAO);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/views/admin/video.jsp")).thenReturn(dispatcher);
    }

    private String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    @Test
    public void TC019_doGet_loadsVideoListAndForwards() throws Exception {
        System.out.println("[TEST] TC019 - AdminVideoServlet GET: load danh sách video, set attributes và forward view.");
        Video v1 = mock(Video.class);
        Video v2 = mock(Video.class);
        when(v1.getId()).thenReturn("v1");
        when(v1.getTitle()).thenReturn("A");
        when(v1.getDescription()).thenReturn("desc1");
        when(v1.getActive()).thenReturn(Boolean.TRUE);
        when(v2.getId()).thenReturn("v2");
        when(v2.getTitle()).thenReturn("B");
        when(v2.getDescription()).thenReturn("desc2");
        when(v2.getActive()).thenReturn(Boolean.FALSE);
        when(videoDAO.findAll()).thenReturn(List.of(v1, v2));

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("videos"), any());
        verify(request).setAttribute(eq("totalVideos"), eq(2));
        verify(request).setAttribute(eq("activeVideoCount"), eq(1L));
        verify(request).setAttribute(eq("inactiveVideoCount"), eq(1L));
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void TC019_doPost_saveVideo_successCreatesVideo() throws Exception {
        System.out.println("[TEST] TC019 - AdminVideoServlet POST saveVideo: tạo video mới thành công.");
        when(request.getParameter("action")).thenReturn("saveVideo");
        when(request.getParameter("videoId")).thenReturn("https://www.youtube.com/watch?v=abc1234");
        when(request.getParameter("videoTitle")).thenReturn("New Video");
        when(request.getParameter("videoDescription")).thenReturn("desc");
        when(request.getParameter("videoViews")).thenReturn("10");
        when(request.getParameter("videoActive")).thenReturn("on");
        when(videoDAO.findById("abc1234")).thenReturn(null);

        servlet.doPost(request, response);

        ArgumentCaptor<Video> captor = ArgumentCaptor.forClass(Video.class);
        verify(videoDAO).create(captor.capture());
        assertEquals("abc1234", captor.getValue().getId());
        assertEquals("New Video", captor.getValue().getTitle());
        verify(response).sendRedirect("/admin/video?message=" + enc("Đã lưu thông tin video."));
    }

    @Test
    public void TC021_doPost_missingTitle_redirectsWithError() throws Exception {
        System.out.println("[TEST] TC021 - AdminVideoServlet POST saveVideo: thiếu title -> redirect error, không tạo video.");
        when(request.getParameter("action")).thenReturn("saveVideo");
        when(request.getParameter("videoId")).thenReturn("https://www.youtube.com/watch?v=abc1234");
        when(request.getParameter("videoTitle")).thenReturn("   ");
        when(request.getParameter("videoDescription")).thenReturn("desc");
        when(request.getParameter("videoViews")).thenReturn("10");

        servlet.doPost(request, response);

        verify(videoDAO, never()).create(any());
        verify(response).sendRedirect("/admin/video?error=" + enc("Vui lòng nhập Youtube ID và tiêu đề video."));
    }

    @Test
    public void TC024_doPost_invalidYoutubeId_redirectsWithError() throws Exception {
        System.out.println("[TEST] TC024 - AdminVideoServlet POST saveVideo: Youtube ID không hợp lệ -> redirect error.");
        when(request.getParameter("action")).thenReturn("saveVideo");
        when(request.getParameter("videoId")).thenReturn("bad");
        when(request.getParameter("videoTitle")).thenReturn("Title");
        when(request.getParameter("videoDescription")).thenReturn("desc");
        when(request.getParameter("videoViews")).thenReturn("0");

        servlet.doPost(request, response);

        verify(videoDAO, never()).create(any());
        verify(response).sendRedirect("/admin/video?error=" + enc("Youtube ID không hợp lệ."));
    }

    @Test
    public void TC019_doPost_toggleVideoActive_successRedirects() throws Exception {
        System.out.println("[TEST] TC019 - AdminVideoServlet POST deleteVideo: bật/tắt trạng thái video thành công.");
        Video video = mock(Video.class);
        when(request.getParameter("action")).thenReturn("deleteVideo");
        when(request.getParameter("videoId")).thenReturn("https://www.youtube.com/watch?v=abc1234");
        when(videoDAO.findById("abc1234")).thenReturn(video);
        when(video.getActive()).thenReturn(Boolean.FALSE);

        servlet.doPost(request, response);

        verify(videoDAO).update(video);
        verify(response).sendRedirect("/admin/video?message=" + enc("Đã bật video."));
    }
}