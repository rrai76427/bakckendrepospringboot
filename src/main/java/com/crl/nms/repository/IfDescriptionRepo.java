package com.crl.nms.repository;

import com.crl.nms.databases.IfDescription;
import com.crl.nms.databases.IfDescriptionPK;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */

@Repository
public interface IfDescriptionRepo extends JpaRepository<IfDescription, IfDescriptionPK> {

    @Query(value = "SELECT DISTINCT i.param_value FROM nms_snmp_ifdescr i WHERE i.nekey = ?1", nativeQuery = true)
    List<String> findDistinctParamValue(String nekey);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value =
            "DELETE FROM nms_snmp_ifdescr WHERE NEKEY = ?1")
    void deleteAllByNeKey(String neKey);
}
