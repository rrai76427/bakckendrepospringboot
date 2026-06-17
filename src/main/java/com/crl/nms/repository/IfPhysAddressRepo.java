package com.crl.nms.repository;

import com.crl.nms.databases.IfPhysAddress;
import com.crl.nms.databases.IfPhysAddressPK;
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
public interface IfPhysAddressRepo extends JpaRepository<IfPhysAddress, IfPhysAddressPK> {

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value =
            "DELETE FROM nms_snmp_ifphysaddress WHERE NEKEY = ?1")
    void deleteAllByNeKey(String neKey);
}
