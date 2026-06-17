package com.crl.nms.repository;

import com.crl.nms.databases.TopologyGroup;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface TopologyGroupRepo extends JpaRepository<TopologyGroup, String> {

    @Transactional
    @Modifying
    @Query(value = "update topology_group set group_name = ?1 where group_name = ?2 ", nativeQuery = true)
    void updateGroupName(String newGroupName, String oldGroupName);
}
