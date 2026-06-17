package com.crl.nms.repository;

import com.crl.nms.databases.NmsRefreshConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NmsRefreshConfigRepo extends JpaRepository<NmsRefreshConfig, Integer> {
}
