package com.crl.nms.specification;

import com.crl.nms.databases.SysLogMessages;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

public class NmsSyslogSpecification {
        public static Specification<SysLogMessages> filterBy(
                String facility, String hostname, String message, String messageType, String severity, String timestamp
        ) {
            return (Root<SysLogMessages> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
                Predicate predicate = cb.conjunction();
                if (facility != null && !facility.isEmpty()) {
                    predicate = cb.and(predicate, cb.equal(root.get("facility"), facility));
                }
                if (severity != null && !severity.isEmpty()) {
                    predicate = cb.and(predicate, cb.equal(root.get("severity"), severity));
                }
                if (hostname != null && !hostname.isEmpty()) {
                    predicate = cb.and(predicate, cb.equal(root.get("hostname"), hostname));
                }
                if (message != null && !message.isEmpty()) {
                    predicate = cb.and(predicate, cb.equal(root.get("message"), message));
                }
                if (messageType != null && !messageType.isEmpty()) {
                    predicate = cb.and(predicate, cb.equal(root.get("messageType"), messageType));
                }
                return predicate;
            };
        }
    }

