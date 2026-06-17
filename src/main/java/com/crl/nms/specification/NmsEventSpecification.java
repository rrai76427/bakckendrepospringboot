package com.crl.nms.specification;

import com.crl.nms.databases.NmsInfoEvents;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import java.text.ParseException;
import java.text.SimpleDateFormat;

/**
 *
 * @author Sneha Prajapati
 */
public class NmsEventSpecification {

    public static Specification<NmsInfoEvents> filterBy(
            String fromDate, String toDate,
            String userName) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return (Root<NmsInfoEvents> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();

            if (fromDate != null && !fromDate.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("nmsInfoEventsPK").get("recvDatetime"), format.parse(fromDate)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (toDate != null && !toDate.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("nmsInfoEventsPK").get("recvDatetime"), format.parse(toDate)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (userName != null && !userName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("firstname")), "%" + userName.toLowerCase() + "%"));
            }
            return predicate;
        };
    }

    public static Specification<NmsInfoEvents> filterUserActivity(
            String fromDate, String toDate,
            String firstName, String lastName, String email,
            String sortBy, String orderBy) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return (Root<NmsInfoEvents> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();

            if (fromDate != null && !fromDate.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("nmsInfoEventsPK").get("recvDatetime"), format.parse(fromDate)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (toDate != null && !toDate.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("nmsInfoEventsPK").get("recvDatetime"), format.parse(toDate)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (firstName != null && !firstName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("firstname")), "%" + firstName.toLowerCase() + "%"));
            }
            if (lastName != null && !lastName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("lastname")), "%" + lastName.toLowerCase() + "%"));
            }
            if (email != null && !email.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("nmsInfoEventsPK").get("email")), "%" + email.toLowerCase() + "%"));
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

    private static Path<?> getSortFieldPath(String sortBy, Root<NmsInfoEvents> root) {

        if (sortBy.equalsIgnoreCase("RECVDATETIME")) {
            return root.get("nmsInfoEventsPK").get("recvDatetime");
        } else if (sortBy.equalsIgnoreCase("EMAIL")) {
            return root.get("nmsInfoEventsPK").get("email");
        } else if (sortBy.equalsIgnoreCase("FIRSTNAME")) {
            return root.get("firstname");
        } else if (sortBy.equalsIgnoreCase("LASTNAME")) {
            return root.get("lastname");
        } else {
            return root.get("nmsInfoEventsPK").get("recvDatetime");
        }
    }

    public static Specification<NmsInfoEvents> filterUserLogIn(
            String fromDate, String toDate,
            String firstName, String lastName, String email,
            String sortBy, String orderBy) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return (Root<NmsInfoEvents> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();

            if (fromDate != null && !fromDate.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("nmsInfoEventsPK").get("recvDatetime"), format.parse(fromDate)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (toDate != null && !toDate.equals("-1")) {
                try {
                    predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("nmsInfoEventsPK").get("recvDatetime"), format.parse(toDate)));
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }
            }
            if (firstName != null && !firstName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("firstname")), "%" + firstName.toLowerCase() + "%"));
            }
            if (lastName != null && !lastName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("lastname")), "%" + lastName.toLowerCase() + "%"));
            }
            if (email != null && !email.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("nmsInfoEventsPK").get("email")), "%" + email.toLowerCase() + "%"));
            }
            predicate = cb.and(predicate, cb.like(cb.lower(root.get("activityDesc")), "%" + "LOGGED".toLowerCase() + "%"));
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
}
