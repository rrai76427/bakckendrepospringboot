package com.crl.nms.repository;

import com.crl.nms.databases.GroupTopology;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface GroupTopologyRepo extends JpaRepository<GroupTopology, Integer> {

    List<GroupTopology> findByGroupName(String groupName);
}
