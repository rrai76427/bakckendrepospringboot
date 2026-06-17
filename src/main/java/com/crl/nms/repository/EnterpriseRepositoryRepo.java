package com.crl.nms.repository;

import com.crl.nms.databases.EnterpriseRepository;
import com.crl.nms.databases.EnterpriseRepositoryPK;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface EnterpriseRepositoryRepo extends JpaRepository<EnterpriseRepository, EnterpriseRepositoryPK>{

    @Query(value = "SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM enterprise_repository p WHERE p.template_name = ?1", nativeQuery = true)
    boolean existsByTemplateName(String name);
    
    List<EnterpriseRepository> findByenterpriseRepositoryPKTemplateName(String templateName);

    List<Object> deleteByenterpriseRepositoryPKTemplateName(String templateName);

    List<EnterpriseRepository> findByneType(Short neType);

    List<EnterpriseRepository> findByDisplayFlag(Short displayFlag);

    @Query(value = "SELECT * FROM enterprise_repository WHERE NE_TYPE = :neType AND AUTO_DISCOVERY_DEFAULT_FLAG = '1'", nativeQuery = true)
    EnterpriseRepository findDefaultByNeType(Short neType);
}
