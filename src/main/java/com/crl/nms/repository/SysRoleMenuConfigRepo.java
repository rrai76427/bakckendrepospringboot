package com.crl.nms.repository;

import com.crl.nms.databases.SysRoleMenuConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 *
 * @author Satwik Anmol
 */
@Repository
public interface SysRoleMenuConfigRepo extends JpaRepository<SysRoleMenuConfig, Integer> {

    Optional<SysRoleMenuConfig> findByRole(String role);

    Optional<SysRoleMenuConfig> findByRoleId(Integer roleId);

    void deleteByRole(String role);

    @Query(value = "SELECT MAX(roleId) FROM SysRoleMenuConfig")
    Integer findLatestRoleId();
}
