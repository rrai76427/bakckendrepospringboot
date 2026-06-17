package com.crl.nms.specification;

import com.crl.nms.databases.NmsNeProcesses;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 *
 * @author Sneha Prajapati
 */
public class NmsProcessSpecification {

    public static Specification<NmsNeProcesses> filterBy(
            String deviceType, String fromDatetime, String toDatetime,
            String proState, String proName, String deviceName, String sortBy,
            String orderBy) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return (Root<NmsNeProcesses> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();

            if (fromDatetime != null && !fromDatetime.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("updatetime"), format.parse(fromDatetime)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (toDatetime != null && !toDatetime.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("updatetime"), format.parse(toDatetime)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (deviceType != null && !deviceType.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("nmsNeDetail").get("neType").get("neType"), deviceType));
            }
            if (proState != null && !proState.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("procstate"), proState));
            }
            if (proName != null && !proName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("nmsNeProcessesPK").get("procname")), "%" + proName.toLowerCase() + "%"));
            }
            if (deviceName != null && !deviceName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("nmsNeDetail").get("neDesc")), "%" + deviceName.toLowerCase() + "%"));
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

    private static Path<?> getSortFieldPath(String sortBy, Root<NmsNeProcesses> root) {

        if (sortBy.equalsIgnoreCase("DEVICENAME")) {
            return root.get("nmsNeDetail").get("neDesc");
        } else if (sortBy.equalsIgnoreCase("PROCESSNAME")) {
            return root.get("nmsNeProcessesPK").get("procname");
        } else {
            return root.get("updatetime");
        }
    }
}
