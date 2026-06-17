package com.crl.nms.repository;

import com.crl.nms.databases.NmsNeCpu;

import java.util.Date;
import java.util.List;

import com.crl.nms.databases.NmsNeCpuPK;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsNeCpuRepo extends JpaRepository<NmsNeCpu, NmsNeCpuPK>{

    List<NmsNeCpu> findBynekeyNekey(String nekey);//done
    
    List<NmsNeCpu> findAllByOrderByNmsNeCpuPKUpdatetime();//done
    
    List<NmsNeCpu> findAllByOrderByNmsNeCpuPKUpdatetimeDesc();//done

    List<NmsNeCpu> findByNekeyNekeyOrderByNmsNeCpuPKUpdatetimeDesc(String nekey);//done

    Page<NmsNeCpu> findByNekeyNekeyOrderByNmsNeCpuPKUpdatetimeDesc(String nekey, PageRequest pageRequest);//done

    @Query(value = "SELECT * FROM nms_ne_cpu ORDER BY updatetime DESC LIMIT 10", nativeQuery = true)
    List<NmsNeCpu> findTop10Elements();//done

    List<NmsNeCpu> findByNekeyNekeyAndNmsNeCpuPKUpdatetimeBetweenOrderByNmsNeCpuPKUpdatetimeDesc(String nekey, Date startDate, Date endDate);//done

    @Query(value = "SELECT DATE(nc.updatetime) AS date, AVG(nc.cpu_percentusage) AS average_cpu_percent " +          //done
            "FROM nms_ne_cpu nc " +
            "WHERE nc.nekey = ?1 AND nc.updatetime BETWEEN ?2 AND ?3 " +
            "GROUP BY DATE(nc.updatetime) ORDER BY DATE(nc.updatetime) ASC", nativeQuery = true)
    List<Object[]> findAverageCpuPercentageByDay(String nekey, Date startDate, Date endDate);

    @Query(value = "SELECT DATE(nc.updatetime) AS date, EXTRACT(HOUR FROM nc.updatetime) AS hour, AVG(nc.cpu_percentusage) AS average_cpu_percent " +
            "FROM nms_ne_cpu nc " +
            "WHERE nc.nekey = ?1 AND nc.updatetime BETWEEN ?2 AND ?3 " +
            "GROUP BY DATE(nc.updatetime), EXTRACT(HOUR FROM nc.updatetime) ORDER BY DATE(nc.updatetime), EXTRACT(HOUR FROM nc.updatetime) ASC",
            nativeQuery = true)
    List<Object[]> findAverageCpuPercentageByHour(String nekey, Date startDate, Date endDate); //done

    @Query(value = "SELECT DATE(nc.updatetime) AS date, " +
            "EXTRACT(HOUR FROM nc.updatetime) AS hour, " +
            "FLOOR(EXTRACT(MINUTE FROM nc.updatetime) / 30) * 30 AS minute_interval, " +
            "AVG(nc.cpu_percentusage) AS average_cpu_percent " +
            "FROM nms_ne_cpu nc " +
            "WHERE nc.nekey = ?1 AND nc.updatetime BETWEEN ?2 AND ?3 " +
            "GROUP BY DATE(nc.updatetime), EXTRACT(HOUR FROM nc.updatetime), FLOOR(EXTRACT(MINUTE FROM nc.updatetime) / 30) " +
            "ORDER BY DATE(nc.updatetime), EXTRACT(HOUR FROM nc.updatetime), FLOOR(EXTRACT(MINUTE FROM nc.updatetime) / 30) ASC",
            nativeQuery = true)
    List<Object[]> findAverageCpuPercentageByHalfHour(String nekey, Date startDate, Date endDate);//done

    @Query(value = "SELECT DATE(nc.updatetime) AS date, " +
            "EXTRACT(HOUR FROM nc.updatetime) AS hour, " +
            "EXTRACT(MINUTE FROM nc.updatetime) AS minute, " +
            "AVG(nc.cpu_percentusage) AS average_cpu_percent " +
            "FROM nms_ne_cpu nc " +
            "WHERE nc.nekey = ?1 AND nc.updatetime BETWEEN ?2 AND ?3 " +
            "GROUP BY DATE(nc.updatetime), EXTRACT(HOUR FROM nc.updatetime), EXTRACT(MINUTE FROM nc.updatetime) " +
            "ORDER BY DATE(nc.updatetime), EXTRACT(HOUR FROM nc.updatetime), EXTRACT(MINUTE FROM nc.updatetime) ASC",
            nativeQuery = true)
    List<Object[]> findAverageCpuPercentageByMinute(String nekey, Date startDate, Date endDate); //done

    @Query(value = "SELECT MIN(a.updatetime) FROM nms_ne_cpu a WHERE a.nekey = ?1", nativeQuery = true)
    Date findOldestDateByNeKey(String neKey);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM NMS_NE_CPU WHERE NEKEY = ?1")
    void deleteAllByNeKey(String neKey);

}
