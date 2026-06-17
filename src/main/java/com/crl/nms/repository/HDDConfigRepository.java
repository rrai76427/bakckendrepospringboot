package com.crl.nms.repository;

import com.crl.nms.databases.HDDConfig;
import com.crl.nms.databases.HDDConfigPK;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface HDDConfigRepository extends JpaRepository<HDDConfig, HDDConfigPK> {

    @Transactional
    @Modifying
    @Query(nativeQuery = true, value = "DELETE FROM HDDCONFIG WHERE NEKEY = ?1")
    void deleteAllByNeKey(String neKey);
}
