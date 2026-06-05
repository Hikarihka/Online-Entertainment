package com.hao.dao;

import com.hao.entity.Favorite;
import com.hao.entity.User;
import com.hao.entity.Video;

import java.util.List;

public interface FavoriteDAO {
    List<Favorite> findAll();
    Favorite findById(Long id);
    List<Favorite> findByUser(User user);
    Favorite findByUserAndVideo(User user, Video video);
    void create(Favorite Favorite);
    void update(Favorite Favorite);
    void deleteById(Long id);
}
