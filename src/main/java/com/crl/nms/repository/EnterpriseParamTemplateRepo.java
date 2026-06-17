package com.crl.nms.repository;

import com.crl.nms.databases.EnterpriseParamTemplate;
import com.crl.nms.databases.EnterpriseParamTemplatePK;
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
public interface EnterpriseParamTemplateRepo extends JpaRepository<EnterpriseParamTemplate, EnterpriseParamTemplatePK>{

    List<EnterpriseParamTemplate> findByenterpriseParamTemplatePKTemplateName(String templateName);

    List<EnterpriseParamTemplate> findByenterpriseParamTemplatePKNekey(String neKey);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value =
            "DELETE FROM ENTERPRISE_PARAM_TEMPLATE WHERE NEKEY = ?1")
    void deleteAllByNeKey(String neKey);

}
