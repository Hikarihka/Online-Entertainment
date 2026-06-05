package com.hao.dao.impl;

import com.hao.dao.UserDAO;
import com.hao.entity.User;
import com.hao.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.List;

public class UserDAOImpl implements UserDAO {

    EntityManager em = JPAUtil.getEntityManager();

    @Override
    public List<User> findAll() {
        return em.createQuery("SELECT u FROM User u WHERE u.active = true", User.class)
                .getResultList();
    }

    @Override
    public User findById(String id) {
        User user = em.find(User.class, id);
        if (user == null || !Boolean.TRUE.equals(user.getActive())) {
            return null;
        }
        return user;
    }

    @Override
    public User findByIdIncludeInactive(String id) {
        return em.find(User.class, id);
    }

    @Override
    public User findByEmail(String email) {
        String jpql = "SELECT u FROM User u WHERE u.email = :email";
        try {
            return em.createQuery(jpql, User.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public User findByIdOrEmail(String value) {
        String jpql = """
        SELECT u FROM User u
                WHERE (u.id = :value OR u.email = :value)
                    AND u.active = true
        """;
        try {
            return em.createQuery(jpql, User.class)
                    .setParameter("value", value)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;  // không tìm thấy → trả về null
        }
    }

    @Override
    public void create(User user) {
        try {
            em.getTransaction().begin();
            em.persist(user);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        }
    }

    @Override
    public void update(User user) {
        try {
            em.getTransaction().begin();
            em.merge(user);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        }
    }

    @Override
    public void deleteById(String id) {
        try {
            User user = findById(id);
            if (user == null) {
                return;
            }
            em.getTransaction().begin();
            user.setActive(Boolean.FALSE);
            em.merge(user);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        }
    }
}
