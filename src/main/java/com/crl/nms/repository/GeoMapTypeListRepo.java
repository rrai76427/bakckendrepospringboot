package com.crl.nms.repository;

import com.crl.nms.databases.GeoMapTypeList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */
@Repository
public interface GeoMapTypeListRepo extends JpaRepository<GeoMapTypeList, Short> {
}
