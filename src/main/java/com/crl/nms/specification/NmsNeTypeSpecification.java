package com.crl.nms.specification;

import com.crl.nms.databases.NmsNeTypes;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

/**
 *
 * @author Sneha Prajapati
 */
public class NmsNeTypeSpecification {

    public static Specification<NmsNeTypes> filterBy(
            String neType, String groupNo, String ipFlg,
            String isSnmpDevice, String sortBy, String orderBy
    ) {
        return (Root<NmsNeTypes> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            Predicate predicate = cb.conjunction();

            if (neType != null && !neType.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("neType"), neType));
            }
            if (groupNo != null && !groupNo.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("groupNo"), groupNo));
            }
            if (ipFlg != null && !ipFlg.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("ipFlg"), ipFlg));
            }
            if (isSnmpDevice != null && !isSnmpDevice.equals("-1")) {
                predicate = cb.and(predicate, cb.equal(root.get("isSnmpDevice"), isSnmpDevice));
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

        if(sortBy.equalsIgnoreCase("NETYPE")){
            return "neType";
        } else if(sortBy.equalsIgnoreCase("GROUPNO")){
            return "groupNo";
        } else {
            return "neType";
        }
    }
}
