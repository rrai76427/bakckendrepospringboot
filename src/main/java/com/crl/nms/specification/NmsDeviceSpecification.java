package com.crl.nms.specification;

import com.crl.nms.databases.NmsNeDetail;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 *
 * @author Sneha Prajapati
 */
public class NmsDeviceSpecification {

    public static Specification<NmsNeDetail> filterBy(
            String fromDownTime, String toDownTime,
            String fromUpTime, String toUpTime,
            String deviceIp, String deviceName,
            String deviceType, String nodeId,
            String status, String sortBy, String orderBy) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        return (Root<NmsNeDetail> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();

            if (fromDownTime != null && !fromDownTime.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("neDowntime"), format.parse(fromDownTime)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (toDownTime != null && !toDownTime.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("neDowntime"), format.parse(toDownTime)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (fromUpTime != null && !fromUpTime.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("neUptime"), format.parse(fromUpTime)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (toUpTime != null && !toUpTime.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("neUptime"), format.parse(toUpTime)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (deviceIp != null && !deviceIp.equals("-1")) {
                predicate = cb.and(predicate, cb.like(root.get("neIp"), "%" + deviceIp + "%"));
            }
            if (deviceName != null && !deviceName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("neDesc")), "%" + deviceName.toLowerCase() + "%"));
            }
            if (deviceType != null && !deviceType.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("neType").get("neType"), deviceType));
            }
            if (nodeId != null && !nodeId.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("nodeId"), nodeId));
            }
            if (status != null && !status.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("neStatus"), status));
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

        if(sortBy.equalsIgnoreCase("DEVICENAME")){
            return "neDesc";
        } else if(sortBy.equalsIgnoreCase("NEDOWNTIME")){
            return "neDowntime";
        } else if(sortBy.equalsIgnoreCase("NEUPTIME")){
            return "neUptime";
        } else {
            return "nekey";
        }
    }
}
