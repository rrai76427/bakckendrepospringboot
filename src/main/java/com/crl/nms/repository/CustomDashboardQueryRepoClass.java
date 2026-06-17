package com.crl.nms.repository;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public class CustomDashboardQueryRepoClass implements CustomDashboardQueryRepo {
    private final EntityManager entityManager;

    public CustomDashboardQueryRepoClass(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Object[]> findDynamicTable(String selectClause) {

        return entityManager.createNativeQuery(selectClause).getResultList();
    }
}
