package com.crl.nms.repository;

import com.crl.nms.databases.ProcessStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Sneha Prajapati
 */
public interface ProcessStatusEnumRepo extends JpaRepository<ProcessStatusEnum, Integer> {
}
