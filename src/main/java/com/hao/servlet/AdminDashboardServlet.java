package com.hao.servlet;

import com.hao.dao.FavoriteDAO;
import com.hao.dao.ShareDAO;
import com.hao.dao.VideoDAO;
import com.hao.dao.impl.FavoriteDAOImpl;
import com.hao.dao.impl.ShareDAOImpl;
import com.hao.dao.impl.VideoDAOImpl;
import com.hao.entity.Favorite;
import com.hao.entity.Share;
import com.hao.entity.Video;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private static final String SORT_BY_FAVORITES = "favorites";
    private static final String SORT_BY_VIEWS = "views";

    private VideoDAO videoDAO = new VideoDAOImpl();
    private FavoriteDAO favoriteDAO = new FavoriteDAOImpl();
    private ShareDAO shareDAO = new ShareDAOImpl();

    public void setVideoDAO(VideoDAO videoDAO) {
        this.videoDAO = videoDAO;
    }

    public void setFavoriteDAO(FavoriteDAO favoriteDAO) {
        this.favoriteDAO = favoriteDAO;
    }

    public void setShareDAO(ShareDAO shareDAO) {
        this.shareDAO = shareDAO;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Video> videos = new ArrayList<>(videoDAO.findAll());
        videos.sort(Comparator.comparing(Video::getTitle, String.CASE_INSENSITIVE_ORDER));

        String selectedVideoId = trim(req.getParameter("videoId"));
        if (selectedVideoId.isEmpty() && !videos.isEmpty()) {
            selectedVideoId = videos.get(0).getId();
        }

        String sortBy = normalizeSortBy(req.getParameter("sortBy"));

        Video selectedVideo = selectedVideoId.isEmpty() ? null : videoDAO.findById(selectedVideoId);
        List<Favorite> allFavorites = favoriteDAO.findAll();
        List<Share> allShares = shareDAO.findAll();

        req.setAttribute("videos", videos);
        req.setAttribute("selectedVideoId", selectedVideoId);
        req.setAttribute("selectedVideo", selectedVideo);
        req.setAttribute("sortBy", sortBy);
        req.setAttribute("favoriteStats", buildFavoriteStats(videos, allFavorites, sortBy));
        req.setAttribute("favoriteUsers", buildFavoriteUsers(selectedVideoId, allFavorites));
        req.setAttribute("sharedFriends", buildSharedFriends(selectedVideoId, allShares));

        req.getRequestDispatcher("/views/admin/dashboard.jsp").forward(req, resp);
    }

    private List<Map<String, Object>> buildFavoriteStats(List<Video> videos, List<Favorite> favorites, String sortBy) {
        Map<String, List<Favorite>> grouped = new LinkedHashMap<>();
        for (Favorite favorite : favorites) {
            if (favorite.getVideo() == null || favorite.getVideo().getId() == null) {
                continue;
            }
            grouped.computeIfAbsent(favorite.getVideo().getId(), key -> new ArrayList<>()).add(favorite);
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Video video : videos) {
            List<Favorite> videoFavorites = grouped.getOrDefault(video.getId(), new ArrayList<>());

            Map<String, Object> row = new HashMap<>();
            row.put("video", video);
            row.put("views", safeViews(video));
            row.put("count", videoFavorites.size());
            row.put("latestDate", videoFavorites.stream()
                    .map(Favorite::getLikeDate)
                    .filter(date -> date != null)
                    .max(Date::compareTo)
                    .orElse(null));
            row.put("oldestDate", videoFavorites.stream()
                    .map(Favorite::getLikeDate)
                    .filter(date -> date != null)
                    .min(Date::compareTo)
                    .orElse(null));
            rows.add(row);
        }

        if (SORT_BY_VIEWS.equals(sortBy)) {
            rows.sort((left, right) -> {
                int compareViews = Integer.compare((Integer) right.get("views"), (Integer) left.get("views"));
                if (compareViews != 0) {
                    return compareViews;
                }
                return Integer.compare((Integer) right.get("count"), (Integer) left.get("count"));
            });
        } else {
            rows.sort((left, right) -> {
                int compareFavorites = Integer.compare((Integer) right.get("count"), (Integer) left.get("count"));
                if (compareFavorites != 0) {
                    return compareFavorites;
                }
                return Integer.compare((Integer) right.get("views"), (Integer) left.get("views"));
            });
        }

        return rows;
    }

    private List<Map<String, Object>> buildFavoriteUsers(String selectedVideoId, List<Favorite> favorites) {
        if (selectedVideoId.isEmpty()) {
            return new ArrayList<>();
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Favorite favorite : favorites) {
            if (favorite.getVideo() == null || favorite.getUser() == null) {
                continue;
            }
            if (!selectedVideoId.equalsIgnoreCase(favorite.getVideo().getId())) {
                continue;
            }

            Map<String, Object> row = new HashMap<>();
            row.put("user", favorite.getUser());
            row.put("favoriteDate", favorite.getLikeDate());
            rows.add(row);
        }

        rows.sort((left, right) -> compareDates(right.get("favoriteDate"), left.get("favoriteDate")));
        return rows;
    }

    private List<Map<String, Object>> buildSharedFriends(String selectedVideoId, List<Share> shares) {
        if (selectedVideoId.isEmpty()) {
            return new ArrayList<>();
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Share share : shares) {
            if (share.getVideo() == null || share.getShareDate() == null) {
                continue;
            }
            if (!selectedVideoId.equalsIgnoreCase(share.getVideo().getId())) {
                continue;
            }

            Map<String, Object> row = new HashMap<>();
            row.put("senderName", share.getUser() == null ? "" : share.getUser().getFullname());
            row.put("senderEmail", share.getUser() == null ? "" : share.getUser().getEmail());
            row.put("receiverEmail", trim(share.getEmails()));
            row.put("sentDate", share.getShareDate());
            rows.add(row);
        }

        rows.sort((left, right) -> compareDates(right.get("sentDate"), left.get("sentDate")));
        return rows;
    }

    private int compareDates(Object left, Object right) {
        Date leftDate = left instanceof Date ? (Date) left : null;
        Date rightDate = right instanceof Date ? (Date) right : null;
        if (leftDate == null && rightDate == null) {
            return 0;
        }
        if (leftDate == null) {
            return -1;
        }
        if (rightDate == null) {
            return 1;
        }
        return leftDate.compareTo(rightDate);
    }

    private int safeViews(Video video) {
        return video == null || video.getViews() == null ? 0 : video.getViews();
    }

    private String normalizeSortBy(String sortBy) {
        String normalized = trim(sortBy).toLowerCase();
        if (SORT_BY_VIEWS.equals(normalized)) {
            return SORT_BY_VIEWS;
        }
        return SORT_BY_FAVORITES;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}