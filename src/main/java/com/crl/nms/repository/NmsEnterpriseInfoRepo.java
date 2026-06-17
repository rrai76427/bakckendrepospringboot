package com.crl.nms.repository;

import com.crl.nms.databases.NmsEnterpriseInfo;
import com.crl.nms.databases.NmsEnterpriseInfoPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsEnterpriseInfoRepo extends JpaRepository<NmsEnterpriseInfo, NmsEnterpriseInfoPK> {
}
