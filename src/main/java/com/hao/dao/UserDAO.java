package com.hao.dao;

import com.hao.entity.User;

import java.util.List;

public interface UserDAO {
    List<User> findAll();
    User findById(String id);
    User findByIdIncludeInactive(String id);
    User findByEmail(String email);
    User findByIdOrEmail(String value);
    void create(User user);
    void update(User user);
    void deleteById(String id);
}