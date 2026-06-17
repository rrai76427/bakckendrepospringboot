package com.crl.nms.repository;

import com.crl.nms.databases.SysRoleSystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Satwik Anmol
 */
@Repository
public interface SysRoleSystemConfigurationRepo extends JpaRepository<SysRoleSystemConfig, Integer> {
}
