package com.crl.nms.repository;

import com.crl.nms.databases.SysLogMessages;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SysLogMessageRepository extends JpaRepository<SysLogMessages, Long> , JpaSpecificationExecutor<SysLogMessages> {

    @Query(value = "SELECT e.severity, COUNT(e) FROM NMS_SYSLOG_MESSAGES e GROUP BY e.severity ORDER BY e.severity", nativeQuery = true)
    List<Object[]> countBySeverity();

    @Query(value = "SELECT * FROM NMS_SYSLOG_MESSAGES WHERE LOWER(severity) LIKE '%severity%' ORDER BY  timestamp DESC", nativeQuery = true)
    List<SysLogMessages> sysLogTimeline();

}
