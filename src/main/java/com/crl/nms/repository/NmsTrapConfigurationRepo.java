package com.crl.nms.repository;

import com.crl.nms.databases.NmsTrapConfiguration;
import com.crl.nms.databases.NmsTrapConfigurationPK;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsTrapConfigurationRepo extends JpaRepository<NmsTrapConfiguration, NmsTrapConfigurationPK>, JpaSpecificationExecutor<NmsTrapConfiguration> {

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value =
            "DELETE FROM NMS_TRAP_CONFIGURATION WHERE NEKEY = ?1")
    void deleteAllByNeKey(String neKey);
}
