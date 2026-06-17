package com.crl.nms.repository;

import com.crl.nms.databases.PrivacyProtocolEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */

@Repository
public interface PrivacyProtocolEnumRepo extends JpaRepository<PrivacyProtocolEnum, Integer> {
}
