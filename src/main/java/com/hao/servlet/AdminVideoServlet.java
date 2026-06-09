package com.hao.servlet;

import com.hao.dao.VideoDAO;
import com.hao.dao.impl.VideoDAOImpl;
import com.hao.entity.Video;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@WebServlet("/admin/video")
public class AdminVideoServlet extends HttpServlet {
    private VideoDAO videoDAO = new VideoDAOImpl();

    public void setVideoDAO(VideoDAO videoDAO) {
        this.videoDAO = videoDAO;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        loadVideoData(req);
        req.getRequestDispatcher("/views/admin/video.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");

        try {
            if ("saveVideo".equalsIgnoreCase(action)) {
                handleSaveVideo(req);
                redirectWithMessage(req, resp, "Đã lưu thông tin video.");
                return;
            }

            if ("deleteVideo".equalsIgnoreCase(action)) {
                boolean active = handleToggleVideoActive(req);
                redirectWithMessage(req, resp, active ? "Đã bật video." : "Đã tắt video.");
                return;
            }

            redirectWithError(req, resp, "Hành động không hợp lệ.");
        } catch (IllegalArgumentException ex) {
            redirectWithError(req, resp, ex.getMessage());
        } catch (Exception ex) {
            redirectWithError(req, resp, "Lỗi hệ thống: " + ex.getMessage());
        }
    }

    private void loadVideoData(HttpServletRequest req) {
        List<Video> sourceVideos = new ArrayList<>(videoDAO.findAll());
        sourceVideos.sort(Comparator.comparing(Video::getId, String.CASE_INSENSITIVE_ORDER));

        String videoSearch = req.getParameter("videoSearch");
        List<Video> filteredVideos = new ArrayList<>(sourceVideos);
        if (videoSearch != null && !videoSearch.trim().isEmpty()) {
            String keyword = videoSearch.trim().toLowerCase();
            filteredVideos.removeIf(video -> {
                String id = safeLower(video.getId());
                String title = safeLower(video.getTitle());
                String description = safeLower(video.getDescription());
                return !(id.contains(keyword) || title.contains(keyword) || description.contains(keyword));
            });
        }

        Video editingVideo = null;
        String videoEditId = req.getParameter("videoEdit");
        if (videoEditId != null && !videoEditId.trim().isEmpty()) {
            editingVideo = videoDAO.findById(videoEditId.trim());
        }

        long activeVideoCount = sourceVideos.stream().filter(video -> Boolean.TRUE.equals(video.getActive())).count();
        long inactiveVideoCount = sourceVideos.size() - activeVideoCount;

        req.setAttribute("videos", filteredVideos);
        req.setAttribute("editingVideo", editingVideo);
        req.setAttribute("videoSearch", videoSearch == null ? "" : videoSearch);
        req.setAttribute("totalVideos", sourceVideos.size());
        req.setAttribute("activeVideoCount", activeVideoCount);
        req.setAttribute("inactiveVideoCount", inactiveVideoCount);
    }

    private void handleSaveVideo(HttpServletRequest req) {
        String idInput = trim(req.getParameter("videoId"));
        String youtubeId = extractYouTubeId(idInput);
        String title = trim(req.getParameter("videoTitle"));
        String description = trim(req.getParameter("videoDescription"));
        int views = parseViews(req.getParameter("videoViews"));
        boolean active = "on".equalsIgnoreCase(req.getParameter("videoActive"))
                || "true".equalsIgnoreCase(req.getParameter("videoActive"));

        if (youtubeId.isEmpty() || title.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập Youtube ID và tiêu đề video.");
        }

        String poster = buildYoutubeThumbnailUrl(youtubeId);
        Video existing = videoDAO.findById(youtubeId);

        if (existing == null) {
            Video video = new Video();
            video.setId(youtubeId);
            video.setTitle(title);
            video.setDescription(description);
            video.setPoster(poster);
            video.setViews(views);
            video.setActive(active);
            videoDAO.create(video);
            return;
        }

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setPoster(poster);
        existing.setViews(views);
        existing.setActive(active);
        videoDAO.update(existing);
    }

    private boolean handleToggleVideoActive(HttpServletRequest req) {
        String id = extractYouTubeId(trim(req.getParameter("videoId")));
        Video video = videoDAO.findById(id);
        if (video == null) {
            throw new IllegalArgumentException("Không tìm thấy video cần cập nhật trạng thái.");
        }
        boolean newActive = !Boolean.TRUE.equals(video.getActive());
        video.setActive(newActive);
        videoDAO.update(video);
        return newActive;
    }

    private String buildYoutubeThumbnailUrl(String youtubeId) {
        return "https://i.ytimg.com/vi/" + youtubeId + "/maxresdefault.jpg";
    }

    private String extractYouTubeId(String raw) {
        String value = trim(raw);
        if (value.isEmpty()) {
            return "";
        }

        if (value.contains("watch?v=")) {
            String[] parts = value.split("watch\\?v=");
            value = parts.length > 1 ? parts[1] : value;
            int ampIndex = value.indexOf('&');
            if (ampIndex >= 0) {
                value = value.substring(0, ampIndex);
            }
        } else if (value.contains("youtu.be/")) {
            String[] parts = value.split("youtu\\.be/");
            value = parts.length > 1 ? parts[1] : value;
            int queryIndex = value.indexOf('?');
            if (queryIndex >= 0) {
                value = value.substring(0, queryIndex);
            }
        } else if (value.contains("/shorts/")) {
            String[] parts = value.split("/shorts/");
            value = parts.length > 1 ? parts[1] : value;
            int queryIndex = value.indexOf('?');
            if (queryIndex >= 0) {
                value = value.substring(0, queryIndex);
            }
        }

        value = value.trim();
        if (!value.matches("[A-Za-z0-9_-]{6,50}")) {
            throw new IllegalArgumentException("Youtube ID không hợp lệ.");
        }
        return value;
    }

    private void redirectWithMessage(HttpServletRequest req, HttpServletResponse resp, String message) throws IOException {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        resp.sendRedirect(req.getContextPath() + "/admin/video?message=" + encoded);
    }

    private void redirectWithError(HttpServletRequest req, HttpServletResponse resp, String message) throws IOException {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        resp.sendRedirect(req.getContextPath() + "/admin/video?error=" + encoded);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private int parseViews(String rawViews) {
        String value = trim(rawViews);
        if (value.isEmpty()) {
            return 0;
        }
        try {
            int views = Integer.parseInt(value);
            if (views < 0) {
                throw new IllegalArgumentException("Lượt xem không được nhỏ hơn 0.");
            }
            return views;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Lượt xem phải là số nguyên hợp lệ.");
        }
    }

    private String safeLower(String value) {
        return value == null ? "" : value.toLowerCase();
    }
}
