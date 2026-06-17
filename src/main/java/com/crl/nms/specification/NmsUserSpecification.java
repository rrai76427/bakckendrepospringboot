package com.crl.nms.specification;

import com.crl.nms.user.EmsWebUser;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

/**
 *
 * @author Sneha Prajapati
 */
public class NmsUserSpecification {

    public static Specification<EmsWebUser> filterBy(
            String firstName, String lastName, String userRole,
            String userContact, String userEmail, String userStatus,
            String userId, String sortBy, String orderBy) {
        return (Root<EmsWebUser> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {


            Predicate predicate = cb.conjunction();
            if (firstName != null && !firstName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("firstname")), "%" + firstName.toLowerCase() + "%"));
            }
            if (lastName != null && !lastName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("lastname")), "%" + lastName.toLowerCase() + "%"));
            }
            if (userRole != null && !userRole.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("role").get("role"), userRole));
            }
            if (userContact != null && !userContact.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("contactNo"), userContact));
            }
            if (userEmail != null && !userEmail.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("email")), "%" + userEmail.toLowerCase() + "%"));
            }
            if (userId != null && !userId.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("id"), userId));
            }
            if (userStatus != null && !userStatus.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("userStatus"), userStatus));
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

        if(sortBy.equalsIgnoreCase("USERID")){
            return "id";
        } else if(sortBy.equalsIgnoreCase("EMAIL")){
            return "email";
        } else if(sortBy.equalsIgnoreCase("ROLE")){
            return "role";
        } else if(sortBy.equalsIgnoreCase("FIRSTNAME")){
            return "firstname";
        } else if(sortBy.equalsIgnoreCase("LASTNAME")) {
            return "lastname";
        } else {
            return "id";
        }
    }
}
