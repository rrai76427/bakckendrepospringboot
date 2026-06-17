package com.crl.nms.repository;

import com.crl.nms.databases.NmsSnmpEnterPriseData;
import com.crl.nms.databases.NmsSnmpEnterPriseDataPK;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NmsSnmpEnterPriseDataRepo  extends JpaRepository<NmsSnmpEnterPriseData, NmsSnmpEnterPriseDataPK> {

    List<NmsSnmpEnterPriseData> findBynmsSnmpEnterPriseDataPKNeKeyOrderByUpdatedOnDesc(String nekey);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM nms_snmp_enterprise_data WHERE nekey = ?1")
    void deleteAllByNeKey(String neKey);
}
