package com.crl.nms.repository;

import com.crl.nms.databases.ParameterConfig;
import com.crl.nms.databases.ParameterConfigPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface ParameterConfigRepo extends JpaRepository<ParameterConfig, ParameterConfigPK> {

    List<ParameterConfig> findByParameterConfigPKWidgetConfigId(Integer widgetConfigId);
}
