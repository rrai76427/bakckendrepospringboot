package com.crl.nms.repository;

import com.crl.nms.databases.NmsNeDetail;
import java.util.List;
import com.crl.nms.databases.NmsNeTypes;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsNeDetailRepo extends JpaRepository<NmsNeDetail, String>, JpaSpecificationExecutor<NmsNeDetail> {

    List<NmsNeDetail> findByneIp(String deviceIP);

    List<NmsNeDetail> findByneTypeNeType(Short deviceType);

    List<NmsNeDetail> findByneStatus(Short neStatus);

    List<NmsNeDetail> findByNodeIdIn(List<Integer> nodeList);

    List<NmsNeDetail> findByNeTypeIn(List<NmsNeTypes> nmsNeTypes);

    List<NmsNeDetail> findByNodeId(Integer nodeId);

    @Query(nativeQuery = true, value =
            "SELECT nnt.ne_type, nnt.ne_desc, " +
                    "COUNT(nnt.ne_type) AS neTypeCount, " +
                    "SUM(CASE WHEN nnd.ne_status = 1 THEN 1 ELSE 0 END) AS neStatusUpCount, " +
                    "SUM(CASE WHEN nnd.ne_status = 2 THEN 1 ELSE 0 END) AS neStatusPartialCount, " +
                    "SUM(CASE WHEN nnd.ne_status = 3 THEN 1 ELSE 0 END) AS neStatusDownCount " +
                    "FROM NMS_NE_DETAIL nnd " +
                    "JOIN NMS_NE_TYPES nnt ON nnd.ne_type = nnt.ne_type " +
                    "GROUP BY nnt.ne_type, nnt.ne_desc")
    List<List<Object>> getNeTypeStatusCount();

    @Query(nativeQuery = true, value =
            "SELECT DISTINCT e.ne_group FROM NMS_NE_DETAIL e")
    List<String> findDistinctNeGroup();

    List<NmsNeDetail> findByNeGroup(String neGroup);

    @Transactional
    @Modifying
    @Query(value = "update NMS_NE_DETAIL set ne_group = ?1 where ne_group = ?2 ", nativeQuery = true)
    void updateGroupName(String newGroupName, String oldGroupName);

    @Query(nativeQuery = true,
            value = "SELECT CASE WHEN COUNT(e) > 0 THEN FALSE ELSE TRUE END " +
                    "FROM NMS_NE_DETAIL e WHERE e.NE_DESC = ?1 AND e.NEKEY <> ?2")
    boolean isNameValidForUpdate(String neDesc, String nekey);

    @Query(nativeQuery = true,
            value = "SELECT CASE WHEN COUNT(e) > 0 THEN FALSE ELSE TRUE END " +
                    "FROM NMS_NE_DETAIL e WHERE e.NE_IP = ?1 AND e.NEKEY <> ?2")
    boolean isIpValidForUpdate(String neIp, String nekey);

    List<NmsNeDetail> findBySnmpProfileStatus(Short snmpProfileStatus);

    @Query(value = "SELECT e.ne_status, COUNT(e) FROM nms_ne_detail e GROUP BY e.ne_status ORDER BY e.ne_status", nativeQuery = true)
    List<Object[]> countByStatus();

    @Query(value = """
            SELECT\s
                e.ne_type,\s
                e.ne_status,\s
                COUNT(*) AS count,\s
                ne_type_count.type_count
            FROM\s
                nms_ne_detail e
            JOIN (
                SELECT\s
                    ne_type,\s
                    COUNT(*) AS type_count
                FROM\s
                    nms_ne_detail
                GROUP BY\s
                    ne_type
            ) ne_type_count ON e.ne_type = ne_type_count.ne_type
            GROUP BY\s
                e.ne_type,\s
                e.ne_status,\s
                ne_type_count.type_count
            ORDER BY\s
                e.ne_type,\s
                e.ne_status;
            """, nativeQuery = true)
    List<Object[]> countByTypeAndItsStatus();

    @Query(value = "SELECT e.ne_type, e.ne_status, COUNT(*) FROM nms_ne_detail e WHERE e.ne_type = ?1 GROUP BY e.ne_type, e.ne_status ORDER BY e.ne_type, e.ne_status", nativeQuery = true)
    List<Object[]> countStatusOfGivenType(Short neType);

    @Query(value = """
            SELECT\s
                td.node_id,\s
                td.location,
                nnt.ne_desc,
                SUM(CASE WHEN nnd.ne_status = 1 THEN 1 ELSE 0 END) AS upCount,
                SUM(CASE WHEN nnd.ne_status = 2 THEN 1 ELSE 0 END) AS partialCount,
                SUM(CASE WHEN nnd.ne_status = 3 THEN 1 ELSE 0 END) AS downCount,
                COUNT(nnd.ne_status) AS totalCount
            FROM\s
                nms_ne_detail nnd
            JOIN\s
                topology_details td ON td.node_id = nnd.node_id
            JOIN\s
                nms_ne_types nnt ON nnt.ne_type = nnd.ne_type
            WHERE\s
                nnd.node_key = :nodeId
            GROUP BY\s
                td.node_id,
                td.location,
                nnt.ne_desc;""", nativeQuery = true)
    List<List<Object>> getDeviceTypeDetails(Integer nodeId);

    @Query(nativeQuery = true,
            value = "SELECT * FROM NMS_NE_DETAIL WHERE NE_TYPE = ?1 AND NE_STATUS = ?2")
    List<NmsNeDetail> getDeviceListByStatusAndType(Short neType, Short status);

    @Query(nativeQuery = true,
            value = "SELECT COUNT(*) FROM NMS_NE_DETAIL WHERE NE_TYPE = ?1")
    Integer getTotalDeviceByDeviceType(Short neType);

    List<NmsNeDetail> findByNeTypeNeTypeInAndNodeId(List<Short> neTypeList, int nodeId);

    @Query(nativeQuery = true, value =
            "SELECT * FROM public.nms_ne_detail WHERE LOWER(ne_desc) = LOWER(:deviceName)")
    List<NmsNeDetail> findByDeviceName(String deviceName);

    @Query(nativeQuery = true,
            value = "SELECT * FROM NMS_NE_DETAIL WHERE NEKEY <> ?1")
    List<NmsNeDetail> getDeviceListNotByNeKey(String neKey);
}

