package com.crl.nms.repository;

import com.crl.nms.databases.NmsNeTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsNeTypesRepo extends JpaRepository<NmsNeTypes, Short>, JpaSpecificationExecutor<NmsNeTypes> {

    @Query(nativeQuery = true,
            value ="SELECT MAX(a.ne_type) FROM NMS_NE_TYPES a")
    Integer findMaxNeType();

    @Query(nativeQuery = true,
            value ="SELECT * FROM NMS_NE_TYPES WHERE IS_SNMP_DEVICE = '1'")
    List<NmsNeTypes> findSnmpDevice();

    @Query(nativeQuery = true,
            value ="SELECT * FROM NMS_NE_TYPES WHERE IS_CONNECTIVITY_APPLICABLE = '1'")
    List<NmsNeTypes> findConnectivityType();
}
