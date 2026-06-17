package com.crl.nms.repository;

import com.crl.nms.databases.ProcessStateEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface ProcessStateEnumRepo extends JpaRepository<ProcessStateEnum, Integer> {
}
