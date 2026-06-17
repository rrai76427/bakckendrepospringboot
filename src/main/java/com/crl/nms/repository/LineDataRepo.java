package com.crl.nms.repository;

import com.crl.nms.databases.LineData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LineDataRepo extends JpaRepository<LineData,String> {
}
