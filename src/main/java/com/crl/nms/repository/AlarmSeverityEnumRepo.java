package com.crl.nms.repository;

import com.crl.nms.databases.AlarmSeverityEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface AlarmSeverityEnumRepo extends JpaRepository<AlarmSeverityEnum, Integer> {
}
