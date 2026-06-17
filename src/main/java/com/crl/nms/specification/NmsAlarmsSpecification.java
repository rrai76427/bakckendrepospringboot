package com.crl.nms.specification;

import com.crl.nms.databases.NmsAlarms;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 *
 * @author Sneha Prajapati
 */
public class NmsAlarmsSpecification {

    public static Specification<NmsAlarms> filterBy(
            String fromClearingDateTime, String toClearingDateTime,
            String fromReceivingDateTime, String toReceivingDateTime,
            String faultStatus, String severity,
            String deviceType, String alarmDescription,
            String deviceName, String deviceIp,
            String sortBy, String orderBy) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return (Root<NmsAlarms> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();

            if (fromClearingDateTime != null && !fromClearingDateTime.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("clearingDateTime"), format.parse(fromClearingDateTime)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (toClearingDateTime != null && !toClearingDateTime.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("clearingDateTime"), format.parse(toClearingDateTime)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (fromReceivingDateTime != null && !fromReceivingDateTime.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("receivingDateTime"), format.parse(fromReceivingDateTime)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (toReceivingDateTime != null && !toReceivingDateTime.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("receivingDateTime"), format.parse(toReceivingDateTime)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (faultStatus != null && !faultStatus.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("faultStatus"), faultStatus));
            }
            if (severity != null && !severity.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("severity"), severity));
            }
            if (deviceType != null && !deviceType.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("neType"), deviceType));
            }
            if (alarmDescription != null && !alarmDescription.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("alarmDesc")), "%" + alarmDescription.toLowerCase() + "%"));
            }
            if (deviceName != null && !deviceName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("nmsNeDetail").get("neDesc")), "%" + deviceName.toLowerCase() + "%"));
            }
            if (deviceIp != null && !deviceIp.equals("-1")) {
                predicate = cb.and(predicate, cb.like(root.get("nmsNeDetail").get("neIp"), "%" + deviceIp + "%"));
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

    private static Path<?> getSortFieldPath(String sortBy, Root<NmsAlarms> root) {

        if (sortBy.equalsIgnoreCase("DEVICENAME")) {
            return root.get("nmsNeDetail").get("neDesc");
        } else if (sortBy.equalsIgnoreCase("RECVDATETIME")) {
            return root.get("receivingDateTime");
        } else if (sortBy.equalsIgnoreCase("CLEARINGDATETIME")) {
            return root.get("clearingDateTime");
        } else {
            return root.get("nmsNeDetail").get("neDesc");
        }
    }
}
