package com.crl.nms.repository;

import com.crl.nms.databases.Topology;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TopologyRepo extends JpaRepository<Topology, Integer> {
}
