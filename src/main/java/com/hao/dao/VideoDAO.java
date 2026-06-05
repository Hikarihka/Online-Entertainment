package com.hao.dao;

import com.hao.entity.Video;

import java.util.List;

public interface VideoDAO {
    List<Video> findAll();
    Video findById(String id);
    void create(Video Video);
    void update(Video Video);
    void deleteById(String id);

    List<Video> findByKeyword(String keyword);
    List<Video> findTop10MostLiked();
    List<Video> findNotLiked();
    List<Video> findSharedIn2024();

}
