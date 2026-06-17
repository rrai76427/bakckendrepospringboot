package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.messages.NmsAlarmClassificationPojo;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.specification.NmsAlarmClassificationSpecification;
import com.crl.nms.specification.NmsAlarmsSpecification;
import com.crl.nms.utility.AppNmsUtility;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.*;
import jakarta.transaction.Transactional;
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
public class AlarmService {

    @Autowired
    NmsAlarmsRepo nmsAlarmsRepo;

    @Autowired
    NmsAlarmClassificationRepo nmsAlarmClassificationRepo;

    @Autowired
    AlarmSeverityEnumRepo alarmSeverityEnumRepo;

    @Autowired
    FaultStatusEnumRepo faultStatusEnumRepo;

    public List<AlarmSeverityEnum> getAlarmSeverityList(){
        return alarmSeverityEnumRepo.findAll();
    }

    public List<FaultStatusEnum> getFaultStatusList(){
        return faultStatusEnumRepo.findAll();
    }

    public AlarmViewDataVO getFilteredAlarmList(FilterAlarmModel message) {

        AlarmViewDataVO alarmVO = new AlarmViewDataVO();
        try{
            PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));
            Page<NmsAlarms> nmsAlarmsList = nmsAlarmsRepo.findAll(NmsAlarmsSpecification.filterBy(message.getFromClearingDateTime(), message.getToClearingDateTime(),
                    message.getFromReceivingDateTime(), message.getToReceivingDateTime(),
                    message.getFaultStatus(), message.getSeverity(),
                    message.getDeviceType(), message.getAlarmDescription(),
                    message.getDeviceName(), message.getDeviceIp(), message.getSortBy(), message.getSortOrder()), pageable);
            List<AlarmViewVO> alarmViewVOList = new ArrayList<>();
            for(NmsAlarms nmsAlarms : nmsAlarmsList.getContent()){
                AlarmViewVO alarmViewVO = new AlarmViewVO();
                alarmViewVO.setAlarmDesc(nmsAlarms.getAlarmDesc());
                if(nmsAlarms.getTagno() != null){
                    alarmViewVO.setTagNo(nmsAlarms.getTagno().toString());
                } else {
                    alarmViewVO.setTagNo("NA");
                }
                alarmViewVO.setSeverity(nmsAlarms.getSeverity().toString());
                if (nmsAlarms.getClearingDateTime() == null) {
                    alarmViewVO.setClearingDateTime("NA");
                } else {
                    alarmViewVO.setClearingDateTime(nmsAlarms.getClearingDateTime().toString());
                }
                if(nmsAlarms.getReceivingDateTime() != null){
                    alarmViewVO.setRecvDateTime(nmsAlarms.getReceivingDateTime().toString());
                } else {
                    alarmViewVO.setRecvDateTime("NA");
                }
                if(nmsAlarms.getFaultStatus() != null){
                    alarmViewVO.setFaultStatus(nmsAlarms.getFaultStatus().toString());
                    alarmViewVO.setFaultStatusStr(AppNmsUtility.getFaultStatusStr(nmsAlarms.getFaultStatus()));
                } else {
                    alarmViewVO.setFaultStatus("NA");
                }
                alarmViewVO.setSeverityColor(Global.id_alarmSeverityMap.get(nmsAlarms.getSeverity().toString()).getColor());
                alarmViewVO.setSeverityStr(Global.id_alarmSeverityMap.get(nmsAlarms.getSeverity().toString()).getDescription());
                alarmViewVO.setNekey(nmsAlarms.getNekey());
                NmsNeDetail nmsNeDetail = Global.neKey_nmsNeDetail_map.get(nmsAlarms.getNekey());
                if(nmsNeDetail == null){
                    continue;
                }
                alarmViewVO.setNeIp(nmsNeDetail.getNeIp());
                alarmViewVO.setNeName(nmsNeDetail.getNeDesc());
                alarmViewVO.setNeType(nmsNeDetail.getNeType().getNeType().toString());
                alarmViewVO.setNeStatus(nmsNeDetail.getNeStatus().toString());
                alarmViewVO.setNeTypeStr(nmsNeDetail.getNeType().getNeDesc());
                if(nmsAlarms.getAlarmId() != null){
                    alarmViewVO.setAlarmId(nmsAlarms.getAlarmId().toString());
                } else {
                    alarmViewVO.setAlarmId("NA");
                }
                if(nmsAlarms.getAckFlg() != null){
                    alarmViewVO.setAckFlag(nmsAlarms.getAckFlg().toString());
                } else {
                    alarmViewVO.setAckFlag("NA");
                }
                alarmViewVOList.add(alarmViewVO);
            }
            alarmVO.setData(alarmViewVOList);
            long count = nmsAlarmsRepo.count(NmsAlarmsSpecification.filterBy(message.getFromClearingDateTime(), message.getToClearingDateTime(),
                    message.getFromReceivingDateTime(), message.getToReceivingDateTime(),
                    message.getFaultStatus(), message.getSeverity(),
                    message.getDeviceType(), message.getAlarmDescription(),
                    message.getDeviceName(), message.getDeviceIp(), message.getSortBy(), message.getSortOrder()));
            alarmVO.setTotal(String.valueOf(count));
            alarmVO.setType("SUCCESS");
            alarmVO.setRemarks("SUCCESSFULLY SENT");
            return alarmVO;

        } catch(Exception ex){
            alarmVO.setData(null);
            alarmVO.setTotal("0");
            alarmVO.setType("ERROR");
            alarmVO.setRemarks("INCORRECT API");
            return alarmVO;
        }
    }

    public Map<String, Object> getAlarmSidebarPie() {

        Map<String, Object> returnMap = new HashMap<>();
        try{
            List<AlarmSideBarPieModel> alarmSideBarPieModelList = new ArrayList<>();
            Map<String, Object> severityMap = new HashMap<>();
            List<Object[]> severityCountList = nmsAlarmsRepo.countBySeverity();
            for(String mapKey : Global.id_alarmSeverityMap.keySet()){
                severityMap.put(mapKey, null);
            }
            for(Object[] severityCount : severityCountList) {
                if (severityMap.containsKey(severityCount[0].toString())) {
                    AlarmSideBarPieModel alarmSideBarPieModel = new AlarmSideBarPieModel();
                    alarmSideBarPieModel.setSeverity(Global.id_alarmSeverityMap.get(severityCount[0].toString()).getDescription());
                    alarmSideBarPieModel.setCount(severityCount[1].toString());
                    severityMap.replace(severityCount[0].toString(), alarmSideBarPieModel);
                    alarmSideBarPieModelList.add(alarmSideBarPieModel);
                }
            }
            for(Map.Entry<String, Object> entry : severityMap.entrySet()){
                if(entry.getValue() == null){
                    AlarmSideBarPieModel alarmSideBarPieModel = new AlarmSideBarPieModel();
                    alarmSideBarPieModel.setSeverity(Global.id_alarmSeverityMap.get(entry.getKey()).getDescription());
                    alarmSideBarPieModel.setCount("0");
                    alarmSideBarPieModelList.add(alarmSideBarPieModel);
                }
            }
            returnMap.put(MessageStringConstants.DATA, alarmSideBarPieModelList);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return returnMap;
        } catch(Exception ex){
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex);
            return returnMap;
        }
    }

    public List<NmsAlarmClassificationPojo> getAllAlarmClassifications() {

        ArrayList<NmsAlarmClassificationPojo> returndata = new ArrayList<>();
        List<NmsAlarmClassification> obj = nmsAlarmClassificationRepo.findAll();
        NmsAlarmClassification details;
        Iterator<NmsAlarmClassification> it = obj.iterator();
        System.out.println("print : " + obj);

        while (it.hasNext()) {
            details = it.next();
            Optional<NmsAlarmClassification> keyValue = nmsAlarmClassificationRepo.findById(details.getAlarmId());
            NmsAlarmClassificationPojo setValues = new NmsAlarmClassificationPojo();
            setValues.setAlarmId(keyValue.get().getAlarmId());
            setValues.setCorrectiveAction(keyValue.get().getCorrectiveAction());
            setValues.setDescription(keyValue.get().getDescription());
            setValues.setInfoEventFlg(keyValue.get().getInfoEventFlg());
            setValues.setNotification(keyValue.get().getNotification());
            setValues.setSeverity(String.valueOf(keyValue.get().getSeverity()));
            returndata.add(setValues);
        }
        return returndata;
    }

    public NmsAlarmClassification updateSeverity(Short alarmId, Short newSeverity) {
        Optional<NmsAlarmClassification> alarmClassification = nmsAlarmClassificationRepo.findById(alarmId);
        if (alarmClassification.isPresent()) {
            NmsAlarmClassification nmsAlarmClassification = alarmClassification.get();
            nmsAlarmClassification.setSeverity(newSeverity);
            nmsAlarmClassificationRepo.save(nmsAlarmClassification);
            return nmsAlarmClassification;
        }
        return new NmsAlarmClassification();
    }

    public FetchingTemplateModel<?> getFilteredAlarmClassificationList(FilterAlarmClassificationModel message) {

        var fetchingTemplateModel = new FetchingTemplateModel<NmsAlarmClassificationPojo>();
        try {
            PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));

            Page<NmsAlarmClassification> nmsAlarmClassificationsPage = nmsAlarmClassificationRepo.findAll(NmsAlarmClassificationSpecification.filterBy(message.getSeverity(), message.getAudio(), message.getDescription()), pageable);
            var nmsAlarmClassificationList = new ArrayList<NmsAlarmClassificationPojo>();
            for(NmsAlarmClassification nmsAlarmClassification : nmsAlarmClassificationsPage.getContent()){
                NmsAlarmClassificationPojo nmsAlarmClassificationPojo = new NmsAlarmClassificationPojo();
                nmsAlarmClassificationPojo.setAlarmId(nmsAlarmClassification.getAlarmId());
                nmsAlarmClassificationPojo.setSeverityStr(Global.id_alarmSeverityMap.get(nmsAlarmClassification.getSeverity().toString()).getDescription());
                nmsAlarmClassificationPojo.setSeverity(nmsAlarmClassification.getSeverity().toString());
                nmsAlarmClassificationPojo.setDescription(nmsAlarmClassification.getDescription());
                nmsAlarmClassificationPojo.setInfoEventFlg(nmsAlarmClassification.getInfoEventFlg());
                nmsAlarmClassificationPojo.setNotification(nmsAlarmClassification.getNotification());
                nmsAlarmClassificationPojo.setCorrectiveAction(nmsAlarmClassification.getCorrectiveAction() != null ? nmsAlarmClassification.getCorrectiveAction():"NA");
                nmsAlarmClassificationPojo.setAudio(nmsAlarmClassification.getAudio() == 1 ? "ENABLE" : "DISABLE");
                nmsAlarmClassificationList.add(nmsAlarmClassificationPojo);
            }
            fetchingTemplateModel.setData(nmsAlarmClassificationList);
            long count = nmsAlarmClassificationRepo.count(NmsAlarmClassificationSpecification.filterBy(message.getSeverity(), message.getAudio(), message.getDescription()));
            fetchingTemplateModel.setTotal(String.valueOf(count));
            fetchingTemplateModel.setType("SUCCESS");
            fetchingTemplateModel.setRemarks("SUCCESSFULLY SENT");
            return fetchingTemplateModel;
        } catch (Exception ex) {
            fetchingTemplateModel.setData(null);
            fetchingTemplateModel.setTotal("0");
            fetchingTemplateModel.setType("ERROR");
            fetchingTemplateModel.setRemarks(ex.getMessage());
            return fetchingTemplateModel;
        }
    }

    public Map<String, Object> createAlarmClassification(NmsAlarmClassificationPojo message){

        Map<String, Object> response = new HashMap<>();
        try{
            NmsAlarmClassification nmsAlarmClassification = new NmsAlarmClassification();
            Integer alarmId = maxAlarmId();
            nmsAlarmClassification.setAlarmId(Short.parseShort(String.valueOf(alarmId)));
            nmsAlarmClassification.setSeverity(Short.parseShort(message.getSeverity()));
            nmsAlarmClassification.setDescription(message.getDescription());
            nmsAlarmClassification.setInfoEventFlg(message.getInfoEventFlg());
            nmsAlarmClassification.setNotification(message.getNotification());
            nmsAlarmClassification.setAudio(Short.parseShort(message.getAudio()));
            nmsAlarmClassification.setCorrectiveAction(message.getCorrectiveAction());
            nmsAlarmClassificationRepo.save(nmsAlarmClassification);
            response.put(MessageStringConstants.DATA, nmsAlarmClassification);
            response.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_ADDED);
            response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            return response;
        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.REMARK, ex.getMessage());
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            return response;
        }
    }

    private Integer maxAlarmId() {

        List<NmsAlarmClassification> nmsAlarmClassificationList = nmsAlarmClassificationRepo.findAll();
        int returnData = 0;
        for (NmsAlarmClassification nmsAlarmClassification : nmsAlarmClassificationList) {
            if (nmsAlarmClassification.getAlarmId() > returnData) {
                returnData = nmsAlarmClassification.getAlarmId();
            }
        }
        returnData++;
        return returnData;
    }

    public Map<String, Object> updateAlarmClassification(NmsAlarmClassificationPojo message){

        Map<String, Object> response = new HashMap<>();
        try{
            Optional<NmsAlarmClassification> nmsAlarmClassification = nmsAlarmClassificationRepo.findById(Short.parseShort(String.valueOf(message.getAlarmId())));
            if(nmsAlarmClassification.isPresent()){
                nmsAlarmClassification.get().setSeverity(Short.parseShort(message.getSeverity()));
                nmsAlarmClassification.get().setDescription(message.getDescription());
                nmsAlarmClassification.get().setInfoEventFlg(message.getInfoEventFlg());
                nmsAlarmClassification.get().setNotification(message.getNotification());
                nmsAlarmClassification.get().setAudio(Short.parseShort(message.getAudio()));
                nmsAlarmClassification.get().setCorrectiveAction(message.getCorrectiveAction());
                nmsAlarmClassificationRepo.save(nmsAlarmClassification.get());
                response.put(MessageStringConstants.DATA, nmsAlarmClassification.get());
                response.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_UPDATED);
                response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                return response;
            } else {
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, "ALARM ID IS INCORRECT !!!");
                response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
                return response;
            }
        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.REMARK, ex.getMessage());
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            return response;
        }
    }

    public Map<String, Object> deleteAlarmClassification(String alarmId){

        Map<String, Object> response = new HashMap<>();
        try{
            Optional<NmsAlarmClassification> nmsAlarmClassification = nmsAlarmClassificationRepo.findById(Short.parseShort(alarmId));
            if(nmsAlarmClassification.isPresent()){
                nmsAlarmClassificationRepo.deleteById(Short.parseShort(alarmId));
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_DELETED);
                response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                return response;
            } else {
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, "THE ALARM ID IS INCORRECT !!");
                response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
                return response;
            }
        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.REMARK, ex.getMessage());
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            return response;
        }
    }

}