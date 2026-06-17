package com.crl.nms.repository;

import com.crl.nms.databases.NmsAlarmClassification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsAlarmClassificationRepo extends JpaRepository<NmsAlarmClassification, Short>, JpaSpecificationExecutor<NmsAlarmClassification> {

    List<NmsAlarmClassification> findBydescription(String alarmName);
}
