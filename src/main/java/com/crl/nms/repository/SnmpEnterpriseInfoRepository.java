package com.crl.nms.repository;

import com.crl.nms.databases.SnmpEnterpriseInfo;
import com.crl.nms.databases.SnmpEnterpriseInfoPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface SnmpEnterpriseInfoRepository extends JpaRepository<SnmpEnterpriseInfo, SnmpEnterpriseInfoPK> {

    List<SnmpEnterpriseInfo> findBySnmpEnterpriseInfoPKNeKeyAndSnmpEnterpriseInfoPKTableOid(String neKey, String oid);
}
