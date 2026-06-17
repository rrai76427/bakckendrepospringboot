package com.crl.nms.repository;

import com.crl.nms.databases.NmsLevelEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsLevelEnumRepository extends JpaRepository<NmsLevelEnum, Integer> {
}
