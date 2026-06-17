package com.crl.nms.repository;

import com.crl.nms.databases.WidgetConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */

@Repository
public interface WidgetConfigRepo extends JpaRepository<WidgetConfig, Integer> {
}
