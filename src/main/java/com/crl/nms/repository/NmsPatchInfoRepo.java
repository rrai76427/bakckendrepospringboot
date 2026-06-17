package com.crl.nms.repository;

import com.crl.nms.databases.NmsPatchInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
* @author satwik
*/
@Repository
public interface NmsPatchInfoRepo extends JpaRepository<NmsPatchInfo, Long> {
    public Optional<NmsPatchInfo> findByPatchNameAndVersionNoAndNodeId(String patchName, String versionNo, Integer nodeId);

    public List<NmsPatchInfo> findByPatchName(String patchName);
}
