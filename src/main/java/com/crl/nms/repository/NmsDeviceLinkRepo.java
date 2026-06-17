package com.crl.nms.repository;

import com.crl.nms.databases.NmsDeviceLink;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsDeviceLinkRepo extends JpaRepository<NmsDeviceLink, String>{

    List<NmsDeviceLink> findBynmsNeDetailNekey(String nekey);
}
