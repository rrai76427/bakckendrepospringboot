package com.crl.nms.repository;

import com.crl.nms.databases.NmsNeDeviceInterfaceDetail;
import com.crl.nms.databases.NmsNeDeviceInterfaceDetailPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */

@Repository
public interface NmsNeDeviceInterfaceDetailRepo extends JpaRepository<NmsNeDeviceInterfaceDetail, NmsNeDeviceInterfaceDetailPK> {
}