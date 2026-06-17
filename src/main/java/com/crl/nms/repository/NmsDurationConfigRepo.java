package com.crl.nms.repository;

import com.crl.nms.databases.NmsDurationConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface NmsDurationConfigRepo extends JpaRepository<NmsDurationConfig, Integer> {
}
