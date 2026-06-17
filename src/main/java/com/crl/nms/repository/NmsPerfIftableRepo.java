package com.crl.nms.repository;

import com.crl.nms.databases.NmsPerfIftable;
import com.crl.nms.databases.NmsPerfIftablePK;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsPerfIftableRepo extends JpaRepository<NmsPerfIftable, NmsPerfIftablePK>{

    List<NmsPerfIftable> findByNmsPerfIftablePKNekey(String neKey);

    @Query(nativeQuery = true, value ="SELECT DISTINCT IFINDEX FROM NMS_PERF_IFTABLE WHERE NEKEY = :neKey")
    List<Integer> findPorts(String neKey);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value =
            "DELETE FROM NMS_PERF_IFTABLE WHERE NEKEY = ?1")
    void deleteAllByNeKey(String neKey);
    
}
