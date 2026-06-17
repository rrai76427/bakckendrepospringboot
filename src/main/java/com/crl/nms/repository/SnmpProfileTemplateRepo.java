package com.crl.nms.repository;

import com.crl.nms.databases.SnmpProfileTemplate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface SnmpProfileTemplateRepo extends JpaRepository<SnmpProfileTemplate, Short>, JpaSpecificationExecutor<SnmpProfileTemplate> {

    List<SnmpProfileTemplate> findByprofileName(String profileName);

    List<SnmpProfileTemplate> findByneType(Short neType);

    @Query(value = "SELECT * FROM snmp_profile_template WHERE NE_TYPE = :neType AND AUTO_DISCOVERY_DEFAULT_FLAG = '1'", nativeQuery = true)
    SnmpProfileTemplate findDefaultByNeType(Short neType);

    @Query(nativeQuery = true, value =
            "SELECT * FROM public.snmp_profile_template WHERE LOWER(profile_name) = LOWER(:profileName)")
    List<SnmpProfileTemplate> findBySnmpProfileName(String profileName);
}
