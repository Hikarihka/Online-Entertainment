package com.hao.servlet;

import com.hao.dao.FavoriteDAO;
import com.hao.dao.impl.FavoriteDAOImpl;
import com.hao.dao.VideoDAO;
import com.hao.entity.Favorite;
import com.hao.entity.User;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet({"/index", "/home", "", "/detail"})
public class HomeServlet extends HttpServlet {

    private static final int PAGE_SIZE = 6;
    private VideoDAO videoDAO = new VideoDAOImpl();
    private FavoriteDAO favoriteDAO = new FavoriteDAOImpl();

    public void setVideoDAO(VideoDAO videoDAO) {
        this.videoDAO = videoDAO;
    }

    public void setFavoriteDAO(FavoriteDAO favoriteDAO) {
        this.favoriteDAO = favoriteDAO;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        String keyword = req.getParameter("keyword");
        keyword = keyword == null ? "" : keyword.trim();

        req.setAttribute("keyword", keyword);

        List<Video> allVideos = keyword.isEmpty()
            ? new ArrayList<>(videoDAO.findAll())
            : new ArrayList<>(videoDAO.findByKeyword(keyword));
        allVideos.removeIf(video -> !Boolean.TRUE.equals(video.getActive()));
        int totalItems = allVideos.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
        int currentPage = parsePage(req.getParameter("page"), totalPages);

        int fromIndex = (currentPage - 1) * PAGE_SIZE;
        int toIndex = Math.min(fromIndex + PAGE_SIZE, totalItems);
        List<Video> videos = totalItems == 0 ? List.of() : allVideos.subList(fromIndex, toIndex);

        req.setAttribute("videos", videos);
        req.setAttribute("currentPage", currentPage);
        req.setAttribute("totalPages", totalPages);

        User currentUser = (User) req.getSession().getAttribute("user");
        req.setAttribute("currentUser", currentUser);
        Map<String, Boolean> likedMap = buildLikedMap(currentUser);
        req.setAttribute("likedMap", likedMap);

        if ("/detail".equals(path)) {
            String id = req.getParameter("id");
            if (id != null) {
                Video video = videoDAO.findById(id);
                if (video == null || !Boolean.TRUE.equals(video.getActive())) {
                    resp.sendRedirect(req.getContextPath() + "/index?error=" + url("Video không tồn tại hoặc đã bị ẩn."));
                    return;
                }
                if (video != null) {
                    int currentViews = video.getViews() == null ? 0 : video.getViews();
                    video.setViews(currentViews + 1);
                    videoDAO.update(video);
                }
                req.setAttribute("video", video);
                if (video != null) {
                    req.setAttribute("isLiked", Boolean.TRUE.equals(likedMap.get(video.getId())));
                }
            }
            req.setAttribute("view", "detail.jsp");
        } else {

            req.setAttribute("view", "home.jsp");
        }

        req.getRequestDispatcher("/views/customer/layout.jsp").forward(req, resp);
    }

    private Map<String, Boolean> buildLikedMap(User user) {
        Map<String, Boolean> likedMap = new HashMap<>();
        if (user == null) {
            return likedMap;
        }

        List<Favorite> favorites = favoriteDAO.findAll();
        for (Favorite favorite : favorites) {
            if (favorite.getUser() != null && user.getId().equalsIgnoreCase(favorite.getUser().getId()) && favorite.getVideo() != null) {
                likedMap.put(favorite.getVideo().getId(), Boolean.TRUE);
            }
        }
        return likedMap;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }

    private int parsePage(String pageParam, int totalPages) {
        int page = 1;
        try {
            if (pageParam != null) {
                page = Integer.parseInt(pageParam);
            }
        } catch (NumberFormatException ignored) {
            page = 1;
        }
        if (page < 1) {
            return 1;
        }
        return Math.min(page, totalPages);
    }

    private String url(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}