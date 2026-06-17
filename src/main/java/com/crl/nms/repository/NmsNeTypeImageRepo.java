package com.crl.nms.repository;

import com.crl.nms.databases.NmsNeTypeImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author Sneha Prajapati
 */

@Repository
public interface NmsNeTypeImageRepo extends JpaRepository<NmsNeTypeImage, Integer> {
}
