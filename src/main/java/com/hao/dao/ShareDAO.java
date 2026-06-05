package com.hao.dao;

import com.hao.entity.Share;

import java.util.List;

public interface ShareDAO {
    List<Share> findAll();
    Share findById(Long id);
    void create(Share Share);
    void update(Share Share);
    void deleteById(Long id);

    List<Object[]> findShareStats();
}
