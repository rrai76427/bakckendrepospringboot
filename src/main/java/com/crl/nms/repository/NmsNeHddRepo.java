package com.crl.nms.repository;

import com.crl.nms.databases.NmsNeHdd;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * @author Sneha Prajapati
 */
@Repository
public interface NmsNeHddRepo extends JpaRepository<NmsNeHdd, String> {

    List<NmsNeHdd> findBynekeyNekey(String nekey);//done

    Page<NmsNeHdd> findBynekeyNekeyOrderByNmsNeHddPKUpdatetimeDesc(String nekey, PageRequest pageRequest);//done

    @Query(value = "SELECT * FROM nms_ne_hdd ORDER BY update_time DESC LIMIT 10", nativeQuery = true)
    List<NmsNeHdd> findTop10Elements();

    @Query(value = "SELECT nh.mounton, nh.usage_percent, nh.diskutil, nh.totalsize, nh.nekey, nh.filesysname,  nh.update_time " +
            "FROM nms_ne_hdd nh " +
            "JOIN (SELECT mounton, nekey, MAX(update_time) AS max_update_time " +
            "FROM nms_ne_hdd " +
            "WHERE nekey = :nekey " +
            "GROUP BY mounton, nekey) max_times " +
            "ON nh.mounton = max_times.mounton " +
            "AND nh.nekey = max_times.nekey " +
            "AND nh.update_time = max_times.max_update_time",
            nativeQuery = true)
    List<Object[]> findLatestValuesByNekey(String nekey);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value =
            "DELETE FROM NMS_NE_HDD WHERE NEKEY = ?1")
    void deleteAllByNeKey(String neKey);

}
