package com.crl.nms.repository;

import com.crl.nms.databases.StaticDashboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface StaticDashboardRepo extends JpaRepository<StaticDashboard, Integer> {
}
