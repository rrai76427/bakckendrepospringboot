package com.crl.nms.repository;

import com.crl.nms.databases.CPUConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CPUConfigRepository extends JpaRepository<CPUConfig,String> {
}
