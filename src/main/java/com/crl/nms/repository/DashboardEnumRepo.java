package com.crl.nms.repository;

import com.crl.nms.databases.DashboardEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface DashboardEnumRepo extends JpaRepository<DashboardEnum, Integer> {
}
