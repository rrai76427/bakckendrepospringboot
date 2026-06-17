package com.crl.nms.repository;

import com.crl.nms.databases.NmsNeSnmpConfig;
import com.crl.nms.databases.NmsNeSnmpConfigPK;
import java.util.List;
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
public interface NmsNeSnmpConfigRepo extends JpaRepository<NmsNeSnmpConfig, NmsNeSnmpConfigPK>{

   List<NmsNeSnmpConfig> findBynmsNeSnmpConfigPKProfileId(Short profileId);

   void deleteBynmsNeSnmpConfigPKProfileId(short profileId);

   @Transactional
   @Modifying
   @Query(nativeQuery = true, value = "DELETE FROM NMS_NE_SNMP_CONFIG WHERE NEKEY = ?1")
   void deleteAllByNeKey(String neKey);
}
