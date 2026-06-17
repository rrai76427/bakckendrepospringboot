package com.crl.nms.repository;

import com.crl.nms.databases.NeConnectivity;
import com.crl.nms.databases.NeConnectivityPK;
import java.util.List;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/**
 *
 * @author Sneha Prajapati
 */
public interface NeConnectivityRepo extends JpaRepository<NeConnectivity, NeConnectivityPK>{
    
    List<NeConnectivity> findByneConnectivityPKDestNekey(String destNekey);

    List<NeConnectivity> findBySrcNodeidInAndNeConnectivityPKSrcNekeyIn(List<String> srcNodeid, List<String> srcNekeyList);

    List<NeConnectivity> findByDestNodeidInAndNeConnectivityPKDestNekeyIn(List<String> destNodeid, List<String> destNekeyList);

    List<NeConnectivity> findBySrcNodeidAndNeConnectivityPKSrcNekeyIn(String srcNodeid, List<String> srcNekeyList);

    List<NeConnectivity> findByDestNodeidAndNeConnectivityPKDestNekeyIn(String destNodeid, List<String> destNekeyList);

    List<NeConnectivity> findByNeConnectivityPKDestNekeyInAndNeConnectivityPKSrcNekeyIn(List<String> destNekeyList, List<String> srcNekeyList);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM NE_CONNECTIVITY WHERE SRC_NEKEY = ?1")
    void deleteAllBySrcNeKey(String neKey);

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM NE_CONNECTIVITY WHERE DEST_NEKEY = ?1")
    void deleteAllByDestNeKey(String neKey);
}
