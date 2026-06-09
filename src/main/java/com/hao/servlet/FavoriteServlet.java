package com.hao.servlet;

import com.hao.dao.FavoriteDAO;
import com.hao.dao.VideoDAO;
import com.hao.dao.impl.FavoriteDAOImpl;
import com.hao.dao.impl.VideoDAOImpl;
import com.hao.entity.Favorite;
import com.hao.entity.User;
import com.hao.entity.Video;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/favorites")
public class FavoriteServlet extends HttpServlet {
    private FavoriteDAO favoriteDAO = new FavoriteDAOImpl();
    private VideoDAO videoDAO = new VideoDAOImpl();

    public void setFavoriteDAO(FavoriteDAO favoriteDAO) {
        this.favoriteDAO = favoriteDAO;
    }

    public void setVideoDAO(VideoDAO videoDAO) {
        this.videoDAO = videoDAO;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=" + url("Vui lòng đăng nhập để xem danh sách yêu thích"));
            return;
        }

        List<Favorite> favorites = favoriteDAO.findByUser(user);
        favorites.removeIf(favorite -> favorite.getVideo() == null || !Boolean.TRUE.equals(favorite.getVideo().getActive()));
        Map<String, Boolean> likedMap = new HashMap<>();
        for (Favorite favorite : favorites) {
            if (favorite.getVideo() != null) {
                likedMap.put(favorite.getVideo().getId(), Boolean.TRUE);
            }
        }

        req.setAttribute("currentUser", user);
        req.setAttribute("favorites", favorites);
        req.setAttribute("likedMap", likedMap);
        req.setAttribute("view", "favorites.jsp");
        req.getRequestDispatcher("/views/customer/layout.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = (User) req.getSession().getAttribute("user");
        String videoId = trim(req.getParameter("videoId"));
        String returnUrl = trim(req.getParameter("returnUrl"));

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=" + url("Vui lòng đăng nhập để like video"));
            return;
        }

        Video video = videoDAO.findById(videoId);
        if (video == null || !Boolean.TRUE.equals(video.getActive())) {
            redirectBack(req, resp, returnUrl, "Video khong ton tai hoac da bi an.", true);
            return;
        }

        Favorite existed = favoriteDAO.findByUserAndVideo(user, video);
        String message;
        if (existed == null) {
            Favorite favorite = new Favorite();
            favorite.setUser(user);
            favorite.setVideo(video);
            favoriteDAO.create(favorite);
            message = "Đã thêm video vào danh sách yêu thích.";
        } else {
            favoriteDAO.deleteById(existed.getId());
            message = "Đã bỏ thích video.";
        }

        redirectBack(req, resp, returnUrl, message, false);
    }

    private void redirectBack(HttpServletRequest req, HttpServletResponse resp, String returnUrl, String message, boolean error) throws IOException {
        String base = (returnUrl == null || returnUrl.isBlank()) ? "/index" : returnUrl;
        String separator = base.contains("?") ? "&" : "?";
        String encodedMessage = url(message);
        String target = req.getContextPath() + base + separator + (error ? "error=" : "message=") + encodedMessage;
        resp.sendRedirect(target);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String url(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}