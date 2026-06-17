package com.crl.nms.repository;

import com.crl.nms.databases.SnmpStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface SnmpStatusEnumRepo extends JpaRepository<SnmpStatusEnum, Integer> {
}
