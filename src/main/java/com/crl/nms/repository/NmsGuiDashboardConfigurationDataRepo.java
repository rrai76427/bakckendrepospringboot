package com.crl.nms.repository;

import com.crl.nms.databases.NmsGuiDashboardConfigurationData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */

@Repository
public interface NmsGuiDashboardConfigurationDataRepo extends JpaRepository<NmsGuiDashboardConfigurationData, String> {

    List<NmsGuiDashboardConfigurationData> findByName(String name);

    List<NmsGuiDashboardConfigurationData> findByUserId(String userId);
}
