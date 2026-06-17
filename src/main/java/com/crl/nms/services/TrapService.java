package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.messages.TrapConfigurationPojo;
import com.crl.nms.messages.TrapRepositoryPojo;
import com.crl.nms.model.*;
import com.crl.nms.repository.NmsEnterpriseInfoRepo;
import com.crl.nms.repository.NmsTrapConfigurationRepo;
import com.crl.nms.repository.NmsTrapRepositoryRepo;
import com.crl.nms.specification.NmsTrapConfigurationSpecification;
import com.crl.nms.utility.MessageStringConstants;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 *
 * @author Sneha Prajapati
 */
@Service
@Transactional
@RequiredArgsConstructor
public class TrapService {

    @Autowired
    NmsTrapConfigurationRepo nmsTrapConfigurationRepo;

    @Autowired
    NmsTrapRepositoryRepo nmsTrapRepositoryRepo;

    @Autowired
    NmsEnterpriseInfoRepo nmsEnterpriseInfoRepo;

    public FetchingTemplateModel<?> getFilteredTrapConfigurationList(FilterTrapConfigurationRequestModel message) {

        var fetchingTemplateModel = new FetchingTemplateModel<FilterTrapConfigurationResponseModel>();
        try {
            PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));

            Page<NmsTrapConfiguration> nmsTrapConfigurationPage = nmsTrapConfigurationRepo.findAll(NmsTrapConfigurationSpecification.filterBy(message.getDeviceName(), message.getTrapOid(), message.getAlarmId(),
                    message.getDescription(), message.getNeType(), message.getNodeId(), message.getSeverity(), message.getTrapType(), message.getSortBy(), message.getOrderBy()), pageable);
            var trapConfigurationResponseList = new ArrayList<FilterTrapConfigurationResponseModel>();
            for (NmsTrapConfiguration trapConfiguration : nmsTrapConfigurationPage.getContent()) {
                FilterTrapConfigurationResponseModel filterTrapConfigurationResponseModel = new FilterTrapConfigurationResponseModel();
                filterTrapConfigurationResponseModel.setNeKey(trapConfiguration.getNmsTrapConfigurationPK().getNekey());
                filterTrapConfigurationResponseModel.setNeName(trapConfiguration.getNmsNeDetail().getNeDesc());
                filterTrapConfigurationResponseModel.setNeIp(trapConfiguration.getNmsNeDetail().getNeIp());
                filterTrapConfigurationResponseModel.setTrapOid(trapConfiguration.getNmsTrapConfigurationPK().getTrapOid());
                filterTrapConfigurationResponseModel.setNeType(trapConfiguration.getNeType().toString());
                filterTrapConfigurationResponseModel.setNeTypeStr(Global.neType_NmsNeType_map.get(trapConfiguration.getNeType().toString()).getNeDesc());
                filterTrapConfigurationResponseModel.setTrapType(trapConfiguration.getTrapType().toString());
                filterTrapConfigurationResponseModel.setNotification(trapConfiguration.getNotify().toString());
                filterTrapConfigurationResponseModel.setNotificationStr(trapConfiguration.getNotify() == (short) 1 ? "ENABLE" : "DISABLE");
                filterTrapConfigurationResponseModel.setAudio(trapConfiguration.getAudio().toString());
                filterTrapConfigurationResponseModel.setAudioStr(trapConfiguration.getAudio() == (short) 1 ? "ENABLE" : "DISABLE");
                filterTrapConfigurationResponseModel.setDescription(trapConfiguration.getDescription());
                filterTrapConfigurationResponseModel.setLogMessage(trapConfiguration.getLogMesg());
                filterTrapConfigurationResponseModel.setAlarmId(String.valueOf(trapConfiguration.getAlarmId()));
                filterTrapConfigurationResponseModel.setNodeId(trapConfiguration.getNodeId().toString());
                filterTrapConfigurationResponseModel.setSeverity(trapConfiguration.getSeverity() != null ? String.valueOf(trapConfiguration.getSeverity()) : "-1");
                filterTrapConfigurationResponseModel.setSeverityStr(Global.id_alarmSeverityMap.get(String.valueOf(trapConfiguration.getSeverity())) != null ? Global.id_alarmSeverityMap.get(String.valueOf(trapConfiguration.getSeverity())).getDescription() : "UNKNOWN");
                trapConfigurationResponseList.add(filterTrapConfigurationResponseModel);
            }
            fetchingTemplateModel.setData(trapConfigurationResponseList);
            long count = nmsTrapConfigurationRepo.count(NmsTrapConfigurationSpecification.filterBy(message.getDeviceName(), message.getTrapOid(), message.getAlarmId(),
                    message.getDescription(), message.getNeType(), message.getNodeId(), message.getSeverity(), message.getTrapType(), message.getSortBy(), message.getOrderBy()));
            fetchingTemplateModel.setTotal(String.valueOf(count));
            fetchingTemplateModel.setType(MessageStringConstants.SUCCESS);
            fetchingTemplateModel.setRemarks(MessageStringConstants.SENT);
            return fetchingTemplateModel;
        } catch (Exception ex) {
            fetchingTemplateModel.setData(null);
            fetchingTemplateModel.setTotal("0");
            fetchingTemplateModel.setType(MessageStringConstants.ERROR);
            fetchingTemplateModel.setRemarks(ex.getMessage());
            return fetchingTemplateModel;
        }
    }

    public Map<String, Object> getTrapOid() {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            List<TrapOidKeyModel> trapOidList = new ArrayList<>();
            List<NmsTrapRepository> trapRepositoryList = nmsTrapRepositoryRepo.findAll();
            for (NmsTrapRepository nmsTrapRepository : trapRepositoryList) {
                TrapOidKeyModel trapOidKeyModel = new TrapOidKeyModel(nmsTrapRepository.getNmsTrapRepositoryPK(), nmsTrapRepository.getNmsTrapRepositoryPK().getOid());
                trapOidList.add(trapOidKeyModel);
            }
            responseMap.put(MessageStringConstants.DATA, trapOidList);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }

    public Map<String, Object> getAlarmId() {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            List<TrapAlarmIdModel> alarmIdList = new ArrayList<>();
            List<NmsTrapRepository> trapRepositoryList = nmsTrapRepositoryRepo.findAll();
            for (NmsTrapRepository nmsTrapRepository : trapRepositoryList) {
                TrapAlarmIdModel trapAlarmIdModel = new TrapAlarmIdModel(String.valueOf(nmsTrapRepository.getAlarmId()), nmsTrapRepository.getName(), String.valueOf(nmsTrapRepository.getType()));
                alarmIdList.add(trapAlarmIdModel);
            }
            responseMap.put(MessageStringConstants.DATA, alarmIdList);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }

    public Map<String, Object> getTrapRepositoryByAlarmId(TrapAlarmIdModel trapAlarmIdModel) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            List<NmsTrapRepository> trapRepositoryList = nmsTrapRepositoryRepo.findByAlarmIdAndNameAndType(Short.parseShort(trapAlarmIdModel.getAlarmId()), trapAlarmIdModel.getName(), Short.parseShort(trapAlarmIdModel.getType()));
            if (!trapRepositoryList.isEmpty()) {
                NmsTrapRepository trapRepository = trapRepositoryList.get(0);
                TrapRepositoryPojo trapRepositoryPojo = new TrapRepositoryPojo();
                trapRepositoryPojo.setOid(trapRepository.getNmsTrapRepositoryPK().getOid());
                trapRepositoryPojo.setGenericValue(String.valueOf(trapRepository.getNmsTrapRepositoryPK().getGenericValue()));
                trapRepositoryPojo.setSpecificValue(String.valueOf(trapRepository.getNmsTrapRepositoryPK().getSpecificValue()));
                trapRepositoryPojo.setType(String.valueOf(trapRepository.getType()));
                trapRepositoryPojo.setName(trapRepository.getName());
                trapRepositoryPojo.setSeverity(String.valueOf(trapRepository.getSeverity()));
                trapRepositoryPojo.setSeverityStr(Global.id_alarmSeverityMap.get(String.valueOf(trapRepository.getSeverity())) != null ? Global.id_alarmSeverityMap.get(String.valueOf(trapRepository.getSeverity())).getDescription() : "UNKNOWN");
                trapRepositoryPojo.setNotification(String.valueOf(trapRepository.getNotification()));
                trapRepositoryPojo.setNotificationStr(trapRepository.getNotification() == (short) 1 ? "ENABLE" : "DISABLE");
                trapRepositoryPojo.setDescription(trapRepository.getDescription());
                trapRepositoryPojo.setLogMsg(trapRepository.getLogMesg());
                trapRepositoryPojo.setFwdValue(String.valueOf(trapRepository.getFwdValue()));
                trapRepositoryPojo.setAlarmId(String.valueOf(trapRepository.getAlarmId()));
                trapRepositoryPojo.setNeType(String.valueOf(trapRepository.getNeType()));
                trapRepositoryPojo.setNeTypeStr(Global.neType_NmsNeType_map.get(String.valueOf(trapRepository.getNeType())) != null ? Global.neType_NmsNeType_map.get(String.valueOf(trapRepository.getNeType())).getNeDesc() : "UNKNOWN");
                responseMap.put(MessageStringConstants.DATA, trapRepositoryPojo);
                responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            } else {
                responseMap.put(MessageStringConstants.DATA, null);
                responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
                responseMap.put(MessageStringConstants.REMARK, "NO TRAP REPOSITORY AVAILABLE !!");
            }
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }

    public Map<String, Object> getTrapRepositoryByKey(NmsTrapRepositoryPK trapRepositoryPK) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Optional<NmsTrapRepository> trapRepositoryOptional = nmsTrapRepositoryRepo.findById(trapRepositoryPK);
            if (trapRepositoryOptional.isPresent()) {
                NmsTrapRepository trapRepository = trapRepositoryOptional.get();
                TrapRepositoryPojo trapRepositoryPojo = new TrapRepositoryPojo();
                trapRepositoryPojo.setOid(trapRepository.getNmsTrapRepositoryPK().getOid());
                trapRepositoryPojo.setGenericValue(String.valueOf(trapRepository.getNmsTrapRepositoryPK().getGenericValue()));
                trapRepositoryPojo.setSpecificValue(String.valueOf(trapRepository.getNmsTrapRepositoryPK().getSpecificValue()));
                trapRepositoryPojo.setType(String.valueOf(trapRepository.getType()));
                trapRepositoryPojo.setName(trapRepository.getName());
                trapRepositoryPojo.setSeverity(String.valueOf(trapRepository.getSeverity()));
                trapRepositoryPojo.setSeverityStr(Global.id_alarmSeverityMap.get(String.valueOf(trapRepository.getSeverity())) != null ? Global.id_alarmSeverityMap.get(String.valueOf(trapRepository.getSeverity())).getDescription() : "UNKNOWN");
                trapRepositoryPojo.setNotification(String.valueOf(trapRepository.getNotification()));
                trapRepositoryPojo.setNotificationStr(trapRepository.getNotification() == (short) 1 ? "ENABLE" : "DISABLE");
                trapRepositoryPojo.setDescription(trapRepository.getDescription());
                trapRepositoryPojo.setLogMsg(trapRepository.getLogMesg());
                trapRepositoryPojo.setFwdValue(String.valueOf(trapRepository.getFwdValue()));
                trapRepositoryPojo.setAlarmId(String.valueOf(trapRepository.getAlarmId()));
                trapRepositoryPojo.setNeType(String.valueOf(trapRepository.getNeType()));
                trapRepositoryPojo.setNeTypeStr(Global.neType_NmsNeType_map.get(String.valueOf(trapRepository.getNeType())) != null ? Global.neType_NmsNeType_map.get(String.valueOf(trapRepository.getNeType())).getNeDesc() : "UNKNOWN");
                responseMap.put(MessageStringConstants.DATA, trapRepositoryPojo);
                responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            } else {
                responseMap.put(MessageStringConstants.DATA, null);
                responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
                responseMap.put(MessageStringConstants.REMARK, "NO TRAP REPOSITORY AVAILABLE !!");
            }
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }

    public Map<String, Object> submitTrapConfiguration(TrapConfigurationPojo message) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            NmsTrapConfigurationPK key = new NmsTrapConfigurationPK();
            key.setTrapOid(message.getTrapOid());
            key.setNekey(message.getNeKey());
            NmsTrapConfiguration nmsTrapConfiguration = new NmsTrapConfiguration();
            nmsTrapConfiguration.setNmsTrapConfigurationPK(key);
            nmsTrapConfiguration.setNeType(Short.valueOf(message.getNeType()));
            nmsTrapConfiguration.setTrapType(Short.valueOf(message.getTrapType()));
            nmsTrapConfiguration.setNotify(Short.valueOf(message.getNotify()));
            nmsTrapConfiguration.setAudio(Short.valueOf(message.getAudio()));
            nmsTrapConfiguration.setDescription(message.getDescription());
            nmsTrapConfiguration.setLogMesg(message.getLogMsg());
            nmsTrapConfiguration.setAlarmId(Short.parseShort(message.getAlarmId()));
            nmsTrapConfiguration.setNodeId(Integer.valueOf(message.getNodeId()));
            nmsTrapConfiguration.setSeverity(Short.parseShort(message.getSeverity()));
            nmsTrapConfigurationRepo.save(nmsTrapConfiguration);
            responseMap.put(MessageStringConstants.DATA, nmsTrapConfiguration);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SUBMITTED);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }

    public Map<String, Object> editTrapConfiguration(TrapConfigurationPojo message) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            NmsTrapConfigurationPK key = new NmsTrapConfigurationPK();
            key.setTrapOid(message.getTrapOid());
            key.setNekey(message.getNeKey());
            Optional<NmsTrapConfiguration> nmsTrapConfigurationOptional = nmsTrapConfigurationRepo.findById(key);
            if (nmsTrapConfigurationOptional.isPresent()) {
                NmsTrapConfiguration nmsTrapConfiguration = nmsTrapConfigurationOptional.get();
                nmsTrapConfiguration.setNmsTrapConfigurationPK(key);
                nmsTrapConfiguration.setNeType(Short.valueOf(message.getNeType()));
                nmsTrapConfiguration.setTrapType(Short.valueOf(message.getTrapType()));
                nmsTrapConfiguration.setNotify(Short.valueOf(message.getNotify()));
                nmsTrapConfiguration.setAudio(Short.valueOf(message.getAudio()));
                nmsTrapConfiguration.setDescription(message.getDescription());
                nmsTrapConfiguration.setLogMesg(message.getLogMsg());
                nmsTrapConfiguration.setAlarmId(Short.parseShort(message.getAlarmId()));
                nmsTrapConfiguration.setNodeId(Integer.valueOf(message.getNodeId()));
                nmsTrapConfiguration.setSeverity(Short.parseShort(message.getSeverity()));
                nmsTrapConfiguration.setNmsNeDetail(null);
                nmsTrapConfigurationRepo.save(nmsTrapConfiguration);
                responseMap.put(MessageStringConstants.DATA, nmsTrapConfiguration);
                responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_UPDATED);
            } else {
                responseMap.put(MessageStringConstants.DATA, null);
                responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                responseMap.put(MessageStringConstants.REMARK, "NO TRAP OID OR NEKEY PRESENT !!");
            }
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }

    public Map<String, Object> deleteTrapConfiguration(NmsTrapConfigurationPK message) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            nmsTrapConfigurationRepo.deleteById(message);
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_DELETED);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }

    public Map<String, Object> submitEnterpriseInfo(NmsEnterpriseInfoPOJO message) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            NmsEnterpriseInfoPK key = new NmsEnterpriseInfoPK();
            key.setSystemId(message.getSystemId());
            key.setEnterpriseId(message.getEnterpriseId());
            NmsEnterpriseInfo nmsEnterpriseInfo = new NmsEnterpriseInfo();
            nmsEnterpriseInfo.setNmsEnterpriseInfoPK(key);
            nmsEnterpriseInfo.setCompanyName(message.getCompanyName());
            nmsEnterpriseInfo.setVendorName(message.getVendorName());
            nmsEnterpriseInfoRepo.save(nmsEnterpriseInfo);
            responseMap.put(MessageStringConstants.DATA, nmsEnterpriseInfo);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SUBMITTED);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }

    public Map<String, Object> editEnterpriseInfo(NmsEnterpriseInfoPOJO message) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            NmsEnterpriseInfoPK key = new NmsEnterpriseInfoPK();
            key.setSystemId(message.getSystemId());
            key.setEnterpriseId(message.getEnterpriseId());
            Optional<NmsEnterpriseInfo> nmsEnterpriseInfoOptional = nmsEnterpriseInfoRepo.findById(key);
            if (nmsEnterpriseInfoOptional.isPresent()) {
                NmsEnterpriseInfo nmsEnterpriseInfo = nmsEnterpriseInfoOptional.get();
                nmsEnterpriseInfo.setNmsEnterpriseInfoPK(key);
                nmsEnterpriseInfo.setCompanyName(message.getCompanyName());
                nmsEnterpriseInfo.setVendorName(message.getVendorName());
                nmsEnterpriseInfoRepo.save(nmsEnterpriseInfo);
                responseMap.put(MessageStringConstants.DATA, nmsEnterpriseInfo);
                responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_UPDATED);
            } else {
                responseMap.put(MessageStringConstants.DATA, null);
                responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                responseMap.put(MessageStringConstants.REMARK, "NO SYSTEM ID OR ENTERPRISE ID PRESENT !!");
            }
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }

    public Map<String, Object> deleteEnterpriseInfo(NmsEnterpriseInfoPK message) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            nmsEnterpriseInfoRepo.deleteById(message);
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_DELETED);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }

    public Map<String, Object> getEnterpriseInfoList() {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            List<NmsEnterpriseInfoPOJO> nmsEnterpriseInfoPOJOList = new ArrayList<>();
            List<NmsEnterpriseInfo> nmsEnterpriseInfoList = nmsEnterpriseInfoRepo.findAll();
            for (NmsEnterpriseInfo nmsEnterpriseInfo : nmsEnterpriseInfoList) {
                NmsEnterpriseInfoPOJO nmsEnterpriseInfoPOJO = new NmsEnterpriseInfoPOJO();
                nmsEnterpriseInfoPOJO.setEnterpriseId(nmsEnterpriseInfo.getNmsEnterpriseInfoPK().getEnterpriseId());
                nmsEnterpriseInfoPOJO.setSystemId(nmsEnterpriseInfo.getNmsEnterpriseInfoPK().getSystemId());
                nmsEnterpriseInfoPOJO.setCompanyName(nmsEnterpriseInfo.getCompanyName());
                nmsEnterpriseInfoPOJO.setVendorName(nmsEnterpriseInfo.getVendorName());
                nmsEnterpriseInfoPOJOList.add(nmsEnterpriseInfoPOJO);
            }
            responseMap.put(MessageStringConstants.DATA, nmsEnterpriseInfoPOJOList);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_FETCHED);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }
}
