package com.hao.utils;

import jakarta.persistence.*;

public class JPAUtil {
    private static EntityManagerFactory factory;

    static {
        factory = Persistence.createEntityManagerFactory("ASM_Java4");
    }

    public static EntityManager getEntityManager() {
        return factory.createEntityManager();
    }
}