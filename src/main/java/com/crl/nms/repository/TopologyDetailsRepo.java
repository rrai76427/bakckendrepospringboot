package com.crl.nms.repository;

import com.crl.nms.databases.TopologyDetails;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/**
 *
 * @author Sneha Prajapati
 */
public interface TopologyDetailsRepo extends JpaRepository<TopologyDetails, Integer>, JpaSpecificationExecutor<TopologyDetails> {

    @Query(value = "SELECT * FROM NMS_NODE_HIERARCHY WHERE geomap_type = ?1", nativeQuery = true)
    List<TopologyDetails> findNodeByGeomapType(Short geoMapType);

    @Query(value = "SELECT e.node_id FROM NMS_NODE_HIERARCHY e", nativeQuery = true)
    List<String> findNodeId();

    @Query(value = "SELECT * FROM NMS_NODE_HIERARCHY WHERE critical_node = '1'", nativeQuery = true)
    List<TopologyDetails> findAllCriticalNode();

    @Query(nativeQuery = true,
            value = "SELECT CASE WHEN COUNT(e) < 0 THEN FALSE ELSE TRUE END " +
                    "FROM NMS_NODE_HIERARCHY e WHERE e.PARENT_NODE_ID = '0'")
    boolean isRootPresent();

    @Modifying
    @Query(value = "UPDATE NMS_NODE_HIERARCHY SET PARENT_NODE_ID = NULL WHERE NODE_ID = ?1", nativeQuery = true)
    void deleteParentNodeId(Integer nodeId);

    @Modifying
    @Query(value = "UPDATE NMS_NODE_HIERARCHY SET NO_OF_CHILD = ?2 WHERE NODE_ID = ?1", nativeQuery = true)
    void setNoOfChildren(Integer nodeId, Short noOfChild);

    @Query(value = "SELECT * FROM NMS_NODE_HIERARCHY WHERE NODE_ID = :nodeId", nativeQuery = true)
    List<TopologyDetails> findByNodeId(Integer nodeId);

    @Query(value = "SELECT * FROM NMS_NODE_HIERARCHY WHERE NODE_NAME = :nodeName", nativeQuery = true)
    List<TopologyDetails> findByNodeName(String nodeName);

    @Query(value = "SELECT * FROM NMS_NODE_HIERARCHY WHERE NMS_IP = :nodeIp", nativeQuery = true)
    List<TopologyDetails> findByNodeIp(String nodeIp);

    @Query(value = "SELECT * FROM NMS_NODE_HIERARCHY WHERE DB_IP = :dbIp", nativeQuery = true)
    List<TopologyDetails> findByDbIp(String dbIp);
}
