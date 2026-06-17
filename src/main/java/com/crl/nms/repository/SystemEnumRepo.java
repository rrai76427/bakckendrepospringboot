package com.crl.nms.repository;

import com.crl.nms.databases.SystemEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface SystemEnumRepo extends JpaRepository<SystemEnum, Integer> {
}
