package com.crl.nms.repository;

import com.crl.nms.databases.NmsLevel;
import com.crl.nms.databases.NmsLevelPK;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 *
 * @author Sneha Prajapati
 */
public interface NmsLevelRepo extends JpaRepository<NmsLevel, NmsLevelPK>{

    List<NmsLevel> findBynmsLevelPKNodeId(int nodeId);
}
