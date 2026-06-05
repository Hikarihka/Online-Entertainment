package com.hao.dao.impl;

import com.hao.dao.VideoDAO;
import com.hao.entity.Video;
import com.hao.utils.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class VideoDAOImpl implements VideoDAO {

    EntityManager em = JPAUtil.getEntityManager();

    @Override
    public List<Video> findAll() {
        em.clear();
        return em.createQuery("SELECT u FROM Video u", Video.class)
                .getResultList();
    }

    @Override
    public Video findById(String id) {
        em.clear();
        return em.find(Video.class, id);
    }

    @Override
    public List<Video> findByKeyword(String keyword) {
        em.clear();
        String jpql = "SELECT o FROM Video o WHERE o.title LIKE :kw";
        return em.createQuery(jpql, Video.class)
                .setParameter("kw", "%" + keyword + "%")
                .getResultList();
    }

    @Override
    public List<Video> findTop10MostLiked() {
        em.clear();
        String jpql = """
        SELECT o FROM Video o
        WHERE SIZE(o.favorites) > 0
        ORDER BY SIZE(o.favorites) DESC
        """;
        return em.createQuery(jpql, Video.class)
                .setMaxResults(10)
                .getResultList();
    }

    @Override
    public List<Video> findNotLiked() {
        em.clear();
        String jpql = "SELECT o FROM Video o WHERE SIZE(o.favorites) = 0";
        return em.createQuery(jpql, Video.class)
                .getResultList();
    }

    @Override
    public List<Video> findSharedIn2024() {
        em.clear();
        String jpql = """
        SELECT DISTINCT o FROM Video o
        JOIN o.shares s
        WHERE YEAR(s.shareDate) = 2024
        ORDER BY s.shareDate ASC
        """;
        return em.createQuery(jpql, Video.class)
                .getResultList();
    }


    @Override
    public void create(Video Video) {
        try {
            em.getTransaction().begin();
            em.persist(Video);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        }
    }

    @Override
    public void update(Video Video) {
        try {
            em.getTransaction().begin();
            em.merge(Video);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        }
    }

    @Override
    public void deleteById(String id) {
        try {
            Video Video = findById(id);
            if (Video == null) {
                return;
            }
            em.getTransaction().begin();
            Video.setActive(Boolean.FALSE);
            em.merge(Video);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        }
    }
}
