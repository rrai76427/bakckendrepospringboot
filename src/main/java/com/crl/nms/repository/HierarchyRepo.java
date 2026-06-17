package com.crl.nms.repository;

import com.crl.nms.databases.Hierarchy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HierarchyRepo extends JpaRepository<Hierarchy, Integer> {
}
