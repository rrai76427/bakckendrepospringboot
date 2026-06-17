package com.crl.nms.repository;

import com.crl.nms.databases.CustomDashboard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface CustomDashboardRepo extends JpaRepository<CustomDashboard, Integer> {
}
