package com.crl.nms.repository;

import com.crl.nms.databases.NmsAlarms;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import com.crl.nms.databases.NmsNeDetail;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsAlarmsRepo extends JpaRepository<NmsAlarms, BigDecimal>, PagingAndSortingRepository<NmsAlarms, BigDecimal>, JpaSpecificationExecutor<NmsAlarms> {

    @Query(nativeQuery = true,
            value = """
                    select
                    \tna.tagno,
                    \tna.receiving_date_time,
                    \tna.severity,
                    \tna.alarm_desc,
                    \tnnt.ne_type as device_type,
                    \tnnt.ne_desc as device_type_str,
                    \tnnd.ne_desc as device_name,
                    \tnnd.ne_ip,
                    \tnnd.ne_status
                    from
                    \tnms_alarms na
                    join nms_ne_detail nnd on
                    \tnnd.nekey = na.nekey
                    join nms_ne_types nnt on
                    \tnnd.ne_type = nnt.ne_type\s
                    where
                    \tna.location_code = :locationCode ;"""
    )
    List<List<Object>> getAlarmsDataByLocationCode(String locationCode);

    @Query(nativeQuery = true, value = """
            SELECT\s
                na.severity,\s
                nnt.ne_desc,\s
                COUNT(*) AS alarm_count\s
            FROM\s
                NMS_ALARMS AS na
            JOIN\s
                nms_ne_detail AS ned
            ON na.nekey = ned.nekey
            JOIN\s
                nms_ne_types AS nnt\s
            ON\s
                ned.ne_type = nnt.ne_type\s
            GROUP BY\s
                na.severity,\s
                nnt.ne_desc;""")
    List<Object[]> getSeveritySummaryByDeviceType();

    @Query(nativeQuery = true, value = """
            SELECT\s
                na.severity,\s
                COUNT(*) AS alarm_count\s
            FROM\s
                NMS_ALARMS AS na
            JOIN\s
                nms_ne_detail AS ned
            ON na.nekey = ned.nekey
            JOIN\s
                nms_ne_types AS nnt\s
            ON\s
                ned.ne_type = nnt.ne_type\s
            WHERE\s
                na.node_id = :nodeId\s
            GROUP BY\s
                na.severity;""")
    List<List<Object>> getSeverityTypeCountByNodeId(Integer nodeId);

    @Query(nativeQuery = true, value = """
               SELECT
                na.severity,
                nnd.ne_status,
                nnd.ne_ip,
                nnd.ne_desc,
                nnt.ne_type,
                nnt.ne_desc,
                na.alarm_desc,
                na.receiving_date_time,
                na.clearing_date_time,
                na.nekey,
                na.tagno,
                na.ack_flg
            FROM\s
                NMS_ALARMS AS na
            JOIN\s
                nms_ne_detail as nnd
            ON\s
                nnd.nekey = na.nekey\s
            JOIN\s
                nms_ne_types as nnt
            ON\s
                na.ne_type = nnt.ne_type
             WHERE\s
                na.ne_type = :deviceType\s
            ORDER BY\s
                na.receiving_date_time DESC
            LIMIT 10;""")
    List<Object[]> getTop10AlarmsDataByDeviceType(Short deviceType);

    @Query(nativeQuery = true, value = """
               SELECT
                na.severity,
                nnd.ne_status,
                nnd.ne_ip,
                nnd.ne_desc,
                nnt.ne_type,
                nnt.ne_desc,
                na.alarm_desc,
                na.receiving_date_time,
                na.clearing_date_time,
                na.nekey,
                na.tagno,
                na.ack_flg
            FROM\s
                NMS_ALARMS AS na
            JOIN\s
                nms_ne_detail as nnd
            ON\s
                nnd.nekey = na.nekey\s
            JOIN\s
                nms_ne_types as nnt
            ON\s
                na.ne_type = nnt.ne_type
             WHERE\s
                na.node_id = :nodeId\s
            ORDER BY\s
                na.receiving_date_time DESC
            LIMIT 10;""")
    List<Object[]> getTop10AlarmsDataByNodeId(Integer nodeId);


    @Query(nativeQuery = true, value = """
            SELECT\s
                COALESCE(a.ne_desc, b.ne_desc) AS ne_desc,
                COALESCE(a.count_ne_detail, 0) AS count_ne_detail,
                COALESCE(b.count_alarms, 0) AS count_alarms
            FROM\s
                (SELECT\s
                    nnt.ne_desc,\s
                    COUNT(*) AS count_ne_detail\s
                 FROM\s
                    nms_ne_detail nnd
                 JOIN\s
                    nms_ne_types nnt ON nnt.ne_type = nnd.ne_type\s
                 GROUP BY\s
                    nnt.ne_type, nnt.ne_desc
                ) a
            FULL OUTER JOIN\s
                (SELECT\s
                    nnt.ne_desc,\s
                    COUNT(*) AS count_alarms\s
                 FROM\s
                    nms_alarms na
                 JOIN\s
                    nms_ne_types nnt ON nnt.ne_type = na.ne_type\s
                 GROUP BY\s
                    na.ne_type, nnt.ne_desc
                ) b
            ON\s
                a.ne_desc = b.ne_desc;""")
    List<List<Object>> getAlarmStatusByDeviceType();

    List<NmsAlarms> findByNekeyLikeAndReceivingDateTimeBetweenOrderByReceivingDateTimeDesc(NmsNeDetail netype, Date startDate, Date endDate);

    List<NmsAlarms> findByNekeyAndReceivingDateTimeBetweenOrderByReceivingDateTimeDesc(NmsNeDetail netype, Date startDate, Date endDate);

    List<NmsAlarms> findByNekeyAndReceivingDateTimeBetween(String nekey, Date startDate, Date endDate);

    @Query(value = "SELECT e.severity, COUNT(e) FROM NMS_ALARMS e GROUP BY e.severity ORDER BY e.severity", nativeQuery = true)
    List<Object[]> countBySeverity();

    @Query(value = "SELECT * FROM NMS_ALARMS WHERE LOWER(ALARM_DESC) LIKE '%device%' ORDER BY RECEIVING_DATE_TIME DESC", nativeQuery = true)
    List<NmsAlarms> deviceAlarmTimeline();

    @Query(value = "SELECT * FROM NMS_ALARMS WHERE LOWER(ALARM_DESC) LIKE '%process%' ORDER BY RECEIVING_DATE_TIME DESC", nativeQuery = true)
    List<NmsAlarms> processAlarmTimeline();

    @Query(value = "SELECT e.severity, COUNT(e) FROM NMS_ALARMS e WHERE e.nekey = :nekey GROUP BY e.severity ORDER BY e.severity", nativeQuery = true)
    List<Object[]> getSeverityCountByNekey(String nekey);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value =
            "DELETE FROM NMS_ALARMS WHERE NEKEY = ?1")
    void deleteAllByNeKey(String neKey);
}
