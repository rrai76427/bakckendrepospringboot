package com.crl.nms.repository;

import com.crl.nms.databases.WidgetMetaData;
import com.crl.nms.databases.WidgetMetaDataPK;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
public interface WidgetMetaDataRepo extends JpaRepository<WidgetMetaData, WidgetMetaDataPK> {

    List<WidgetMetaData> findByWidgetMetaDataPKWidgetConfigId(Integer widgetConfigId);
}
