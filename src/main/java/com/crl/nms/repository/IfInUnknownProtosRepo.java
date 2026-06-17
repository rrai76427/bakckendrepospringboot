package com.crl.nms.repository;

import com.crl.nms.databases.IfInUnknownProtos;
import com.crl.nms.databases.IfInUnknownProtosPK;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */

@Repository
public interface IfInUnknownProtosRepo extends JpaRepository<IfInUnknownProtos, IfInUnknownProtosPK> {

    List<IfInUnknownProtos> findByIfInUnknownProtosPKNeKeyAndIfInUnknownProtosPKUpdatedOnBetweenOrderByIfInUnknownProtosPKUpdatedOnDesc(String nekey, Date startDate, Date endDate);

    @Query(value = "SELECT DATE(nc.updated_on) AS date, AVG(CAST(nc.param_value AS DECIMAL)) AS paramValue " +
            "FROM nms_snmp_ifinunknownprotos nc " +
            "WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 " +
            "GROUP BY DATE(nc.updated_on) ORDER BY DATE(nc.updated_on) ASC", nativeQuery = true)
    List<Object[]> findAverageSwitchPercentageByDay(String nekey, Date startDate, Date endDate);

    @Query(value = "SELECT DATE(nc.updated_on) AS date, EXTRACT(HOUR FROM nc.updated_on) AS hour, AVG(CAST(nc.param_value AS DECIMAL)) AS paramValue " +
            "FROM nms_snmp_ifinunknownprotos nc " +
            "WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 " +
            "GROUP BY DATE(nc.updated_on), EXTRACT(HOUR FROM nc.updated_on) ORDER BY DATE(nc.updated_on), EXTRACT(HOUR FROM nc.updated_on) ASC",
            nativeQuery = true)
    List<Object[]> findAverageSwitchPercentageByHour(String nekey, Date startDate, Date endDate);

    @Query(value = "SELECT DATE(nc.updated_on) AS date, " +
            "EXTRACT(HOUR FROM nc.updated_on) AS hour, " +
            "FLOOR(EXTRACT(MINUTE FROM nc.updated_on) / 30) * 30 AS minute_interval, " +
            "AVG(CAST(nc.param_value AS DECIMAL)) AS paramValue " +
            "FROM nms_snmp_ifinunknownprotos nc " +
            "WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 " +
            "GROUP BY DATE(nc.updated_on), EXTRACT(HOUR FROM nc.updated_on), FLOOR(EXTRACT(MINUTE FROM nc.updated_on) / 30) " +
            "ORDER BY DATE(nc.updated_on), EXTRACT(HOUR FROM nc.updated_on), FLOOR(EXTRACT(MINUTE FROM nc.updated_on) / 30) ASC",
            nativeQuery = true)
    List<Object[]> findAverageSwitchPercentageByHalfHour(String nekey, Date startDate, Date endDate);

    @Query(value = "SELECT DATE(nc.updated_on) AS date, " +
            "EXTRACT(HOUR FROM nc.updated_on) AS hour, " +
            "EXTRACT(MINUTE FROM nc.updated_on) AS minute, " +
            "AVG(CAST(nc.param_value AS DECIMAL)) AS paramValue " +
            "FROM nms_snmp_ifinunknownprotos nc " +
            "WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 " +
            "GROUP BY DATE(nc.updated_on), EXTRACT(HOUR FROM nc.updated_on), EXTRACT(MINUTE FROM nc.updated_on) " +
            "ORDER BY DATE(nc.updated_on), EXTRACT(HOUR FROM nc.updated_on), EXTRACT(MINUTE FROM nc.updated_on) ASC",
            nativeQuery = true)
    List<Object[]> findAverageSwitchPercentageByMinute(String nekey, Date startDate, Date endDate);


//    @Query(value = "SELECT DATE(nc.updated_on) AS date, AVG(CAST(nc.param_value AS DECIMAL)) AS paramValue " +
//            "FROM nms_snmp_ifinunknownprotos nc " +
//            "WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 " +
//            "AND TRIM(nc.trap_oid) LIKE CONCAT('%.', ?4) " +
//            "GROUP BY DATE(nc.updated_on) ORDER BY DATE(nc.updated_on) ASC", nativeQuery = true)
//    List<Object[]> findAverageSwitchPercentageSpecificToIfIndexByDay(String nekey, Date startDate, Date endDate, String ifIndex);
//
//    @Query(value = "SELECT DATE(nc.updated_on) AS date, EXTRACT(HOUR FROM nc.updated_on) AS hour, AVG(CAST(nc.param_value AS DECIMAL)) AS paramValue " +
//            "FROM nms_snmp_ifinunknownprotos nc " +
//            "WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 " +
//            "AND TRIM(nc.trap_oid) LIKE CONCAT('%.', ?4) " +
//            "GROUP BY DATE(nc.updated_on), EXTRACT(HOUR FROM nc.updated_on) ORDER BY DATE(nc.updated_on), EXTRACT(HOUR FROM nc.updated_on) ASC",
//            nativeQuery = true)
//    List<Object[]> findAverageSwitchPercentageSpecificToIfIndexByHour(String nekey, Date startDate, Date endDate, String ifIndex);
//
//    @Query(value = "SELECT DATE(nc.updated_on) AS date, " +
//            "EXTRACT(HOUR FROM nc.updated_on) AS hour, " +
//            "FLOOR(EXTRACT(MINUTE FROM nc.updated_on) / 30) * 30 AS minute_interval, " +
//            "AVG(CAST(nc.param_value AS DECIMAL)) AS paramValue " +
//            "FROM nms_snmp_ifinunknownprotos nc " +
//            "WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 " +
//            "AND TRIM(nc.trap_oid) LIKE CONCAT('%.', ?4) " +
//            "GROUP BY DATE(nc.updated_on), EXTRACT(HOUR FROM nc.updated_on), FLOOR(EXTRACT(MINUTE FROM nc.updated_on) / 30) " +
//            "ORDER BY DATE(nc.updated_on), EXTRACT(HOUR FROM nc.updated_on), FLOOR(EXTRACT(MINUTE FROM nc.updated_on) / 30) ASC",
//            nativeQuery = true)
//    List<Object[]> findAverageSwitchPercentageSpecificToIfIndexByHalfHour(String nekey, Date startDate, Date endDate, String ifIndex);

    @Query(value = "SELECT DATE(nc.updated_on) AS date, " +
            "EXTRACT(HOUR FROM nc.updated_on) AS hour, " +
            "EXTRACT(MINUTE FROM nc.updated_on) AS minute, " +
            "AVG(CAST(nc.param_value AS DECIMAL)) AS paramValue " +
            "FROM nms_snmp_ifinunknownprotos nc " +
            "WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 " +
            "AND TRIM(nc.trap_oid) LIKE CONCAT('%.', ?4) " +
            "GROUP BY DATE(nc.updated_on), EXTRACT(HOUR FROM nc.updated_on), EXTRACT(MINUTE FROM nc.updated_on) " +
            "ORDER BY DATE(nc.updated_on), EXTRACT(HOUR FROM nc.updated_on), EXTRACT(MINUTE FROM nc.updated_on) ASC",
            nativeQuery = true)
    List<Object[]> findAverageSwitchPercentageSpecificToIfIndexByMinute(String nekey, Date startDate, Date endDate, String ifIndex);

    @Query(value = "SELECT TO_CHAR(nc.updated_on, 'YYYY-MM-DD HH24:MI:SS') AS date, CAST(nc.param_value AS DECIMAL) AS paramValue " +
            "FROM nms_snmp_ifinunknownprotos nc " +
            "WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 " +
            "GROUP BY TO_CHAR(nc.updated_on, 'YYYY-MM-DD HH24:MI:SS') ORDER BY TO_CHAR(nc.updated_on, 'YYYY-MM-DD HH24:MI:SS') ASC", nativeQuery = true)
    List<Object[]> findSwitchPercentageBySpecificDate(String nekey, Date startDate, Date endDate);

//    @Query(value = "SELECT TO_CHAR(nc.updated_on, 'YYYY-MM-DD HH24:MI:SS') AS date, CAST(nc.param_value AS DECIMAL) AS paramValue " +
//            "FROM nms_snmp_ifinunknownprotos nc " +
//            "WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 " +
//            "AND TRIM(nc.trap_oid) LIKE CONCAT('%.', ?4) " +
//            "GROUP BY TO_CHAR(nc.updated_on, 'YYYY-MM-DD HH24:MI:SS'), nc.param_value " +
//            "ORDER BY TO_CHAR(nc.updated_on, 'YYYY-MM-DD HH24:MI:SS') ASC", nativeQuery = true)
//    List<Object[]> findSwitchPercentageSpecificToIfIndexBySpecificDate(String nekey, Date startDate, Date endDate, String ifIndex);

    @Query(value = "SELECT MIN(a.updated_on) FROM nms_snmp_ifinunknownprotos a WHERE a.nekey = ?1 AND TRIM(a.trap_oid) LIKE CONCAT('%.', ?2)", nativeQuery = true)
    Date findOldestDateByNeKey(String neKey, String ifIndex);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value =
            "DELETE FROM nms_snmp_ifinunknownprotos WHERE NEKEY = ?1")
    void deleteAllByNeKey(String neKey);

    @Query(value = """
            WITH TimestampData AS (SELECT DATE(nc.updated_on) AS date, CAST(nc.param_value AS DECIMAL) AS paramValue\s
            FROM nms_snmp_ifinunknownprotos nc WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 AND nc.trap_oid LIKE CONCAT('%', '.', ?4))\s
            SELECT date, AVG(paramValue) AS paramValue FROM TimestampData GROUP BY date ORDER BY date ASC
            """,
            nativeQuery = true)
    List<Object[]> findAverageSwitchPercentageSpecificToIfIndexByDay(String nekey, Date startDate, Date endDate, String ifIndex);

    @Query(value = """
            WITH TimestampData AS (SELECT DATE(nc.updated_on) AS date, EXTRACT(HOUR FROM nc.updated_on) AS hour, CAST(nc.param_value AS DECIMAL) AS paramValue\s
            FROM nms_snmp_ifinunknownprotos nc WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 AND nc.trap_oid LIKE CONCAT('%', '.', ?4))\s
            SELECT date, hour, AVG(paramValue) AS paramValue FROM TimestampData GROUP BY date, hour ORDER BY date ASC, hour ASC\s
            """,
            nativeQuery = true)
    List<Object[]> findAverageSwitchPercentageSpecificToIfIndexByHour(String nekey, Date startDate, Date endDate, String ifIndex);

    @Query(value = """
            WITH TimestampData AS (SELECT DATE(nc.updated_on) AS date, EXTRACT(HOUR FROM nc.updated_on) AS hour,
            FLOOR(EXTRACT(MINUTE FROM nc.updated_on) / 30) * 30 AS minute_interval, CAST(nc.param_value AS DECIMAL) AS paramValue\s
            FROM nms_snmp_ifinunknownprotos nc WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 AND nc.trap_oid LIKE CONCAT('%.', ?4))\s
            SELECT date, hour, minute_interval, AVG(paramValue) AS paramValue FROM TimestampData GROUP BY date, hour, minute_interval\s
            ORDER BY date, hour, minute_interval ASC
            """,
            nativeQuery = true)
    List<Object[]> findAverageSwitchPercentageSpecificToIfIndexByHalfHour(String nekey, Date startDate, Date endDate, String ifIndex);

    @Query(value = """
            SELECT TO_CHAR(nc.updated_on, 'YYYY-MM-DD HH24:MI:SS') AS date, CAST(nc.param_value AS DECIMAL) AS paramValue FROM nms_snmp_ifinunknownprotos nc\s
            WHERE nc.nekey = ?1 AND nc.updated_on BETWEEN ?2 AND ?3 AND nc.trap_oid LIKE CONCAT('%', '.', ?4) GROUP BY nc.updated_on, nc.param_value\s
            ORDER BY date ASC
            """,
            nativeQuery = true)
    List<Object[]> findSwitchPercentageSpecificToIfIndexBySpecificDate(String nekey, Date startDate, Date endDate, String ifIndex);
}
