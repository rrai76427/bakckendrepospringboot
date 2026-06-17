package com.crl.nms.specification;

import com.crl.nms.databases.SnmpProfileTemplate;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

/**
 *
 * @author Sneha Prajapati
 */
public class NmsSnmpSpecification {

    public static Specification<SnmpProfileTemplate> filterBy(
            String profileName, String community,
            String version, String port,
            String sortBy, String orderBy) {

        return (Root<SnmpProfileTemplate> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();


            if (profileName != null && !profileName.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("profileName")), "%" + profileName.toLowerCase() + "%"));
            }
            if (community != null && !community.equals("-1")) {
                predicate = cb.and(predicate, cb.like(cb.lower(root.get("snmpCommunity")), "%" + community.toLowerCase() + "%"));
            }
            if (version != null && !version.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("snmpVersion"), version));
            }
            if (port != null && !port.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("snmpPort"), port));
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

        if(sortBy.equalsIgnoreCase("COMMUNITY")){
            return "snmpCommunity";
        } else if(sortBy.equalsIgnoreCase("PROFILENAME")){
            return "profileName";
        } else if(sortBy.equalsIgnoreCase("VERSION")){
            return "snmpVersion";
        } else if(sortBy.equalsIgnoreCase("PORT")){
            return "snmpPort";
        } else {
            return "profileName";
        }
    }
}
