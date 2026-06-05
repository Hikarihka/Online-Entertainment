package com.hao.dao.impl;

import com.hao.dao.ShareDAO;
import com.hao.entity.Share;
import com.hao.utils.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ShareDAOImpl implements ShareDAO {

    EntityManager em = JPAUtil.getEntityManager();

    @Override
    public List<Share> findAll() {
        return em.createQuery("SELECT u FROM Share u", Share.class)
                .getResultList();
    }

    @Override
    public Share findById(Long id) {
        return em.find(Share.class, id);
    }

    @Override
    public List<Object[]> findShareStats() {
        String jpql = """
        SELECT s.video.title,
               COUNT(s),
               MIN(s.shareDate),
               MAX(s.shareDate)
        FROM Share s
        GROUP BY s.video.title
        ORDER BY s.video.title
        """;
        return em.createQuery(jpql, Object[].class)
                .getResultList();
    }

    @Override
    public void create(Share Share) {
        try {
            em.getTransaction().begin();
            em.persist(Share);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        }
    }

    @Override
    public void update(Share Share) {
        try {
            em.getTransaction().begin();
            em.merge(Share);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        }
    }

    @Override
    public void deleteById(Long id) {
        try {
            Share Share = findById(id);
            em.getTransaction().begin();
            em.remove(Share);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        }
    }
}
