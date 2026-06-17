package com.crl.nms.specification;

import com.crl.nms.databases.NmsAlarmClassification;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

/**
 *
 * @author Sneha Prajapati
 */
public class NmsAlarmClassificationSpecification {

    public static Specification<NmsAlarmClassification> filterBy(
            String severity, String audio, String description) {

        return (Root<NmsAlarmClassification> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();

            if (severity != null && !severity.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("severity"), severity));
            }
            if (audio != null && !audio.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("audio"), audio));
            }
            if (description != null && !description.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("description")), "%" + description.toLowerCase() + "%"));
            }
            return predicate;
        };
    }
}
