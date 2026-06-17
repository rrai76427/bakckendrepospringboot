package com.crl.nms.specification;

import com.crl.nms.databases.NmsTrapConfiguration;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

/**
 *
 * @author Sneha Prajapati
 */
public class NmsTrapConfigurationSpecification {

    public static Specification<NmsTrapConfiguration> filterBy(
            String deviceName, String trapOid, String alarmId,
            String description, String deviceType, String nodeId,
            String severity, String trapType, String sortBy,
            String orderBy) {
        return (Root<NmsTrapConfiguration> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();

            if (deviceName != null && !deviceName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("nmsNeDetail").get("neDesc")), "%" + deviceName.toLowerCase() + "%"));
            }
            if (trapOid != null && !trapOid.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("nmsTrapConfigurationPK").get("trapOid"), trapOid));
            }
            if (alarmId != null && !alarmId.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("alarmId"), alarmId));
            }
            if (description != null && !description.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("description")), "%" + description.toLowerCase() + "%"));
            }
            if (deviceType != null && !deviceType.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("neType"), deviceType));
            }
            if (nodeId != null && !nodeId.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("nodeId"), nodeId));
            }
            if (severity != null && !severity.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("severity"), severity));
            }
            if (trapType != null && !trapType.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("trapType"), trapType));
            }
            if (sortBy != null) {
                Path<?> sortFieldPath = getSortFieldPath(sortBy, root);
                if (sortFieldPath != null) {
                    if ("DESC".equalsIgnoreCase(orderBy)) {
                        query.orderBy(cb.desc(sortFieldPath));
                    } else {
                        query.orderBy(cb.asc(sortFieldPath));
                    }
                }
            }
            return predicate;
        };
    }

    private static Path<?> getSortFieldPath(String sortBy, Root<NmsTrapConfiguration> root) {

        if (sortBy.equalsIgnoreCase("DEVICENAME")) {
            return root.get("nmsNeDetail").get("neDesc");
        } else if (sortBy.equalsIgnoreCase("DESCRIPTION")) {
            return root.get("description");
        } else if (sortBy.equalsIgnoreCase("ALARMID")) {
            return root.get("alarmId");
        } else {
            return root.get("alarmId");
        }
    }
}
