package com.crl.nms.repository;

import com.crl.nms.databases.NmsPatchDeploymentInfo;
import com.crl.nms.databases.NmsPatchDeploymentInfoPK;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
* @author satwik
*/
@Repository
public interface NmsPatchDeploymentInfoRepo extends JpaRepository<NmsPatchDeploymentInfo, NmsPatchDeploymentInfoPK> {

    @Query(value = "SELECT npdi.patch_id, nnd.ne_desc, npdi.patch_name, npdi.patch_deploy_percentage, npdi.patch_current_status, npdi.updated_on, npdi.version_no\n" + //
                "FROM public.nms_patch_deployment_info npdi \n" + //
                "JOIN public.nms_ne_detail nnd \n" + //
                "ON nnd.nekey = npdi.nekey", nativeQuery = true)
    List<List<String>> findAllWithNeDetail();

    @Query(value = "SELECT npdi.patch_name, nnd.ne_ip, nnd.ne_desc\n" + //
                "FROM public.nms_patch_deployment_info npdi \n" + //
                "JOIN public.nms_ne_detail nnd \n" + //
                "ON nnd.nekey = npdi.nekey where npdi.patch_id = ?1", nativeQuery = true)
    List<List<String>> findByNmsPatchDeploymentInfoPKPatchId(Long patchId);
}
