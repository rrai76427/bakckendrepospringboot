package com.crl.nms.services;

import com.crl.nms.messages.PatchDevelopmentInfoResponse;
import com.crl.nms.messages.PatchInfoResponse;
import com.crl.nms.messages.PatchVersionInfoResponse;
import com.crl.nms.model.FetchingTemplateModel;
import com.crl.nms.model.GenericResponse;
import com.crl.nms.repository.NmsNeDetailRepo;
import com.crl.nms.repository.NmsPatchDeploymentInfoRepo;
import com.crl.nms.repository.NmsPatchInfoRepo;
import com.crl.nms.utility.MessageStringConstants;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

/**
 * @author satwik
 */
@Service
@Transactional
public class PatchService {

    @Autowired
    NmsPatchDeploymentInfoRepo nmsPatchDeploymentInfoRepo;

    @Autowired
    NmsPatchInfoRepo nmsPatchInfoRepo;

    final DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public GenericResponse<?> getPatchDeploymentInfoById(Long patchId) {
        try {
            var patchDeployedList = nmsPatchDeploymentInfoRepo.findByNmsPatchDeploymentInfoPKPatchId(patchId);

            if (patchDeployedList.isEmpty()) {
                throw new Exception("No patches found");
            }

            var patchName = patchDeployedList.getFirst().getFirst();

            var patchesWithSameName = nmsPatchInfoRepo.findByPatchName(patchName);

            var versionList = new HashSet<String>();
            var neIpNeDescMap = new HashMap<String, String>();

            patchesWithSameName.forEach(patch -> {
                versionList.add(patch.getVersionNo());
            });

            patchDeployedList.forEach(row -> {
                neIpNeDescMap.put(row.get(1), row.get(2));
            });
            return new GenericResponse<PatchVersionInfoResponse>(
                    MessageStringConstants.SUCCESS,
                    MessageStringConstants.DATA_FETCHED,
                    new PatchVersionInfoResponse(neIpNeDescMap, versionList.toArray()));
        } catch (Exception ex) {
            return new GenericResponse<String>(MessageStringConstants.FAILED, ex.getMessage(), null);
        }
    }

    public FetchingTemplateModel<?> getPatchDeploymentList() {
        try {
            var dbResponse = nmsPatchDeploymentInfoRepo.findAllWithNeDetail();

            var data = new ArrayList<PatchDevelopmentInfoResponse>();
            for (var row : dbResponse) {
                data.add(new PatchDevelopmentInfoResponse(row.get(0), row.get(1), row.get(2), row.get(3),
                        row.get(4), formatter.format(formatter.parse(row.get(5).toString()))));
            }
            return new FetchingTemplateModel<PatchDevelopmentInfoResponse>(data, String.valueOf(dbResponse.size()),
                    MessageStringConstants.SUCCESS, MessageStringConstants.DATA_FETCHED);
        } catch (Exception ex) {
            return new FetchingTemplateModel<PatchDevelopmentInfoResponse>(null, null,
                    MessageStringConstants.FAILED, MessageStringConstants.ERROR_OCCURRED + ex.getMessage());
        }
    }

    public FetchingTemplateModel<?> getPatchList() {
        try {
            var dbResponse = nmsPatchInfoRepo.findAll();

            var data = new ArrayList<PatchInfoResponse>();
            for (var row : dbResponse) {
                data.add(new PatchInfoResponse(row.getPatchId(), row.getPatchName(), row.getChecksum(),
                        row.getPatchSize(),
                        row.getVersionNo(), formatter.format(row.getUpdatedOn())));
            }
            return new FetchingTemplateModel<PatchInfoResponse>(data, String.valueOf(dbResponse.size()),
                    MessageStringConstants.SUCCESS, MessageStringConstants.DATA_FETCHED);
        } catch (Exception ex) {
            return new FetchingTemplateModel<PatchInfoResponse>(null, null,
                    MessageStringConstants.FAILED, MessageStringConstants.ERROR_OCCURRED + ex.getMessage());
        }
    }
}
