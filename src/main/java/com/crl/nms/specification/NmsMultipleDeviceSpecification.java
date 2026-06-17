package com.crl.nms.specification;

import com.crl.nms.databases.NmsNeDetail;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 *
 * @author Satwik Anmol
 */
public class NmsMultipleDeviceSpecification {

    public static Specification<NmsNeDetail> filterBy(
            String fromDownTime, String toDownTime,
            String fromUpTime, String toUpTime,
            String deviceIp, String deviceName,
            List<String> deviceTypes, String nodeId,
            String status) {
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
            if (nodeId != null && !nodeId.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("nodeId"), nodeId));
            }
            if (status != null && !status.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("neStatus"), status));
            }
            if (deviceTypes != null && !deviceTypes.isEmpty() && !deviceTypes.contains("-1")) {
                predicate = cb.and(predicate, root.get("neType").get("neType").in(deviceTypes));
            }

            return predicate;
        };
    }
}
