package com.crl.nms.specification;

import com.crl.nms.databases.TopologyDetails;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

/**
 *
 * @author Sneha Prajapati
 */
public class NmsNodeHierarchySpecification {

    public static Specification<TopologyDetails> filterBy(
            String nodeId, String nodeName, String location,
            String parentNodeId, String nmsIp, String nodeStatus,
            String criticalNode, String geomapType, String sortBy, String orderBy) {

        return (Root<TopologyDetails> root,CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();

            if (nodeId != null && !nodeId.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("nodeId"), nodeId));
            }
            if (nodeName != null && !nodeName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("nodeName")), "%" + nodeName.toLowerCase() + "%"));
            }
            if (location != null && !location.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("location")), "%" + location.toLowerCase() + "%"));
            }
            if (parentNodeId != null && !parentNodeId.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("parentNodeId"), parentNodeId));
            }
            if (nmsIp != null && !nmsIp.equals("-1")) {
                predicate = cb.and(predicate, cb.like(root.get("nmsIp"), "%" + nmsIp + "%"));
            }
            if (nodeStatus != null && !nodeStatus.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("nodeStatus"), nodeStatus));
            }
            if (criticalNode != null && !criticalNode.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("criticalNode"), criticalNode));
            }
            if (geomapType != null && !geomapType.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("geomapType"), geomapType));
            }
            if (sortBy != null) {
                if ("DESC".equalsIgnoreCase(orderBy)) {
                    query.orderBy(cb.desc(root.get(sortByString(sortBy))));
                } else {
                    query.orderBy(cb.asc(root.get(sortByString(sortBy))));
                }
            }
            return predicate;
        };
    }

    static String sortByString(String sortBy){

        if(sortBy.equalsIgnoreCase("NODENAME")){
            return "nodeName";
        } else if(sortBy.equalsIgnoreCase("LOCATION")){
            return "location";
        } else {
            return "nodeId";
        }
    }
}
