package com.crl.nms.repository;

import com.crl.nms.databases.FaultStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface FaultStatusEnumRepo extends JpaRepository<FaultStatusEnum, Integer> {
}
