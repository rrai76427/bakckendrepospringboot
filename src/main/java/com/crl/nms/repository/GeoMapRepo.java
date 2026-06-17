package com.crl.nms.repository;

import com.crl.nms.databases.GeoMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface GeoMapRepo extends JpaRepository<GeoMap, Integer> {
}
