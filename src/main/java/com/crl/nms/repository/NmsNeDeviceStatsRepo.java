package com.crl.nms.repository;

import com.crl.nms.databases.NmsNeDeviceStats;
import com.crl.nms.databases.NmsNeDeviceStatsPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * @author satwikanmol
 */
@Repository
public interface NmsNeDeviceStatsRepo extends JpaRepository<NmsNeDeviceStats, NmsNeDeviceStatsPK> {

    @Query(value = """
            select nnds.ram_percent_usage, nnt.ne_desc, nnd.ne_desc\s
            from nms_ne_device_stats nnds\s
            join nms_ne_detail nnd on nnd.nekey = nnds.nekey\s
            join nms_ne_types nnt on nnt.ne_type = nnd.ne_type\s
            order by ram_percent_usage desc limit :limit offset :offset ;""", nativeQuery = true)
    List<List<Object>> getPaginatedTopRamUsage(Integer limit, Integer offset);

    @Query(value = """
            select nnds.cpu_percent_usage, nnt.ne_desc, nnd.ne_desc\s
            from nms_ne_device_stats nnds\s
            join nms_ne_detail nnd on nnd.nekey = nnds.nekey\s
            join nms_ne_types nnt on nnt.ne_type = nnd.ne_type\s
            order by ram_percent_usage desc limit :limit offset :offset ;""", nativeQuery = true)
    List<List<Object>> getPaginatedTopCpuUsage(Integer limit, Integer offset);

    @Query(value = """
            select nnds.hdd_usage_percent, nnt.ne_desc, nnd.ne_desc\s
            from nms_ne_device_stats nnds\s
            join nms_ne_detail nnd on nnd.nekey = nnds.nekey\s
            join nms_ne_types nnt on nnt.ne_type = nnd.ne_type\s
            order by ram_percent_usage desc limit :limit offset :offset ;""", nativeQuery = true)
    List<List<Object>> getPaginatedTopHddUsage(Integer limit, Integer offset);

    List<NmsNeDeviceStats> findByNmsNeDetailNekey(String nekey);
}
