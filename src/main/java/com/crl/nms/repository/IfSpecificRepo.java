package com.crl.nms.repository;

import com.crl.nms.databases.IfSpecific;
import com.crl.nms.databases.IfSpecificPK;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */

@Repository
public interface IfSpecificRepo extends JpaRepository<IfSpecific, IfSpecificPK> {

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value =
            "DELETE FROM nms_snmp_ifspecific WHERE NEKEY = ?1")
    void deleteAllByNeKey(String neKey);
}
