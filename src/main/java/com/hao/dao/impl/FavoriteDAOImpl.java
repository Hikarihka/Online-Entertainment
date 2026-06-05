package com.hao.dao.impl;

import com.hao.dao.FavoriteDAO;
import com.hao.entity.Favorite;
import com.hao.entity.User;
import com.hao.entity.Video;
import com.hao.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.List;

public class FavoriteDAOImpl implements FavoriteDAO {

    EntityManager em = JPAUtil.getEntityManager();

    @Override
    public List<Favorite> findAll() {
        return em.createQuery("SELECT u FROM Favorite u", Favorite.class)
                .getResultList();
    }

    @Override
    public Favorite findById(Long id) {
        return em.find(Favorite.class, id);
    }

    @Override
    public List<Favorite> findByUser(User user) {
        String jpql = """
        SELECT f FROM Favorite f
        JOIN FETCH f.video
        WHERE f.user = :user
        ORDER BY f.likeDate DESC
        """;
        return em.createQuery(jpql, Favorite.class)
                .setParameter("user", user)
                .getResultList();
    }

    @Override
    public Favorite findByUserAndVideo(User user, Video video) {
        String jpql = """
        SELECT f FROM Favorite f
        WHERE f.user = :user AND f.video = :video
        """;
        try {
            return em.createQuery(jpql, Favorite.class)
                    .setParameter("user", user)
                    .setParameter("video", video)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public void create(Favorite Favorite) {
        try {
            em.getTransaction().begin();
            em.persist(Favorite);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        }
    }

    @Override
    public void update(Favorite Favorite) {
        try {
            em.getTransaction().begin();
            em.merge(Favorite);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        }
    }

    @Override
    public void deleteById(Long id) {
        try {
            Favorite Favorite = findById(id);
            em.getTransaction().begin();
            em.remove(Favorite);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        }
    }
}

