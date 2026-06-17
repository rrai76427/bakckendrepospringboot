package com.crl.nms.repository;

import com.crl.nms.databases.DeviceStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface DeviceStatusEnumRepo extends JpaRepository<DeviceStatusEnum, Integer> {
}
