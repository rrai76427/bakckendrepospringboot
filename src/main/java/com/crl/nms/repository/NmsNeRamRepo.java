package com.crl.nms.repository;

import com.crl.nms.databases.NmsNeRam;
import java.util.Date;
import java.util.List;
import com.crl.nms.databases.NmsNeRamPK;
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
public interface NmsNeRamRepo extends JpaRepository<NmsNeRam, NmsNeRamPK> {

    List<NmsNeRam> findByNmsNeRamPKNekey(String nekey);

    List<NmsNeRam> findByNmsNeRamPKNekeyOrderByNmsNeRamPKUpdatetimeDesc(String nekey);

    Page<NmsNeRam> findByNmsNeRamPKNekeyOrderByNmsNeRamPKUpdatetimeDesc(String nekey, PageRequest pageRequest);

    List<NmsNeRam> findByNmsNeRamPKNekeyOrderByNmsNeRamPKUpdatetime(String nekey);

    @Query(value = "SELECT * FROM nms_ne_ram ORDER BY updatetime DESC LIMIT 10", nativeQuery = true)
    List<NmsNeRam> findTop10Elements();

    List<NmsNeRam> findByNmsNeRamPKNekeyAndNmsNeRamPKUpdatetimeBetweenOrderByNmsNeRamPKUpdatetimeDesc(String nekey, Date startDate, Date endDate);

    @Query(value = "SELECT DATE(nc.updatetime) AS date, AVG(nc.ram_percentusage) AS average_ram_percent " +
            "FROM nms_ne_ram nc " +
            "WHERE nc.nekey = ?1 AND nc.updatetime BETWEEN ?2 AND ?3 " +
            "GROUP BY DATE(nc.updatetime) ORDER BY DATE(nc.updatetime) ASC", nativeQuery = true)
    List<Object[]> findAverageRamPercentageByDay(String nekey, Date startDate, Date endDate);

    @Query(value = "SELECT DATE(nc.updatetime) AS date, EXTRACT(HOUR FROM nc.updatetime) AS hour, AVG(nc.ram_percentusage) AS average_ram_percent " +
            "FROM nms_ne_ram nc " +
            "WHERE nc.nekey = ?1 AND nc.updatetime BETWEEN ?2 AND ?3 " +
            "GROUP BY DATE(nc.updatetime), EXTRACT(HOUR FROM nc.updatetime) ORDER BY DATE(nc.updatetime), EXTRACT(HOUR FROM nc.updatetime) ASC",
            nativeQuery = true)
    List<Object[]> findAverageRamPercentageByHour(String nekey, Date startDate, Date endDate);

    @Query(value = "SELECT DATE(nc.updatetime) AS date, " +
            "EXTRACT(HOUR FROM nc.updatetime) AS hour, " +
            "FLOOR(EXTRACT(MINUTE FROM nc.updatetime) / 30) * 30 AS minute_interval, " +
            "AVG(nc.ram_percentusage) AS average_ram_percent " +
            "FROM nms_ne_ram nc " +
            "WHERE nc.nekey = ?1 AND nc.updatetime BETWEEN ?2 AND ?3 " +
            "GROUP BY DATE(nc.updatetime), EXTRACT(HOUR FROM nc.updatetime), FLOOR(EXTRACT(MINUTE FROM nc.updatetime) / 30) " +
            "ORDER BY DATE(nc.updatetime), EXTRACT(HOUR FROM nc.updatetime), FLOOR(EXTRACT(MINUTE FROM nc.updatetime) / 30) ASC",
            nativeQuery = true)
    List<Object[]> findAverageRamPercentageByHalfHour(String nekey, Date startDate, Date endDate);

    @Query(value = "SELECT DATE(nc.updatetime) AS date, " +
            "EXTRACT(HOUR FROM nc.updatetime) AS hour, " +
            "EXTRACT(MINUTE FROM nc.updatetime) AS minute, " +
            "AVG(nc.ram_percentusage) AS average_ram_percent " +
            "FROM nms_ne_ram nc " +
            "WHERE nc.nekey = ?1 AND nc.updatetime BETWEEN ?2 AND ?3 " +
            "GROUP BY DATE(nc.updatetime), EXTRACT(HOUR FROM nc.updatetime), EXTRACT(MINUTE FROM nc.updatetime) " +
            "ORDER BY DATE(nc.updatetime), EXTRACT(HOUR FROM nc.updatetime), EXTRACT(MINUTE FROM nc.updatetime) ASC",
            nativeQuery = true)
    List<Object[]> findAverageRamPercentageByMinute(String nekey, Date startDate, Date endDate);

    @Query(value = "SELECT MIN(a.updatetime) FROM nms_ne_ram a WHERE a.nekey = ?1", nativeQuery = true)
    Date findOldestDateByNeKey(String neKey);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value =
            "DELETE FROM NMS_NE_RAM WHERE NEKEY = ?1")
    void deleteAllByNeKey(String neKey);


}
