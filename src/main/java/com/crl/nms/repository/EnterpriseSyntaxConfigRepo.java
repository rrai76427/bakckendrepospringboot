package com.crl.nms.repository;

import com.crl.nms.databases.EnterpriseSyntaxConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EnterpriseSyntaxConfigRepo extends JpaRepository<EnterpriseSyntaxConfig, Integer> {
}
