package com.crl.nms.services;

import java.util.*;
import com.crl.nms.databases.AlarmSeverityEnum;
import com.crl.nms.databases.SysLogMessages;
import com.crl.nms.model.*;
import com.crl.nms.repository.AlarmSeverityEnumRepo;
import com.crl.nms.specification.NmsSyslogSpecification;
import com.crl.nms.utility.MessageStringConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import com.crl.nms.repository.SysLogMessageRepository;

@Service
public class SysLogMessageService {

    @Autowired
    SysLogMessageRepository logMessageRepository;

    @Autowired
    AlarmSeverityEnumRepo alarmSeverityEnumRepo;

    public List<SysLogMessages> getLogMessages() {
        return logMessageRepository.findAll();

    }

    public ResponseSeverityCount getSeverityCount() {

        ResponseSeverityCount responseSeverityCount = new ResponseSeverityCount();
        responseSeverityCount.setNodeCount((int) alarmSeverityEnumRepo.count());
        List<Object[]> result = logMessageRepository.countBySeverity();
        Map<String, Integer> severityMap = new HashMap<>();
        try {
            for (Object[] row : result) {
                Short severity = (Short) row[0];
                Optional<AlarmSeverityEnum> alarmSeverityEnum=alarmSeverityEnumRepo.findById(Integer.valueOf(severity));
                int count = ((Number) row[1]).intValue();
                severityMap.put(alarmSeverityEnum.get().getDescription().toLowerCase(), count);
            }
            responseSeverityCount.setSeverityCounts(severityMap);
            responseSeverityCount.setType("SUCCESS");
            responseSeverityCount.setRemarks("THE DASHBOARD HAS BEEN SUCCESSFULLY DELETED!!");
        }
        catch (Exception ex){
            responseSeverityCount.setType("ERROR");
            responseSeverityCount.setRemarks(ex.getMessage());
            responseSeverityCount.setSeverityCounts(null);
        }
        return responseSeverityCount;
    }
    public SyslogMessageResponseModel getFilteredSyslogList(FilterSyslogMessageModel message) {

        SyslogMessageResponseModel deviceResponseModel = new SyslogMessageResponseModel();
        try{
            PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));

            Page<SysLogMessages> sysLogMessagesList = logMessageRepository.findAll(NmsSyslogSpecification.filterBy(
                    message.getFacility (),message.getHostname (), message.getMessage (),message.getMessageType (), message.getSeverity (),message.getTimestamp ()
                     ),pageable);
            List<FilterSyslogMessageModel> filterSyslogMessageModelList = new ArrayList<> ();
            for(SysLogMessages nmsNeDetail : sysLogMessagesList.getContent()){
                FilterSyslogMessageModel filterSyslogMessageModel = new FilterSyslogMessageModel();
                filterSyslogMessageModel.setMessage (nmsNeDetail.getMessage ());
                filterSyslogMessageModel.setMessageType (nmsNeDetail.getMessageType ());
                filterSyslogMessageModel.setFacility (nmsNeDetail.getFacility ());
                filterSyslogMessageModel.setHostname (nmsNeDetail.getHostname ());
                filterSyslogMessageModel.setSeverity (nmsNeDetail.getSeverity ());
                filterSyslogMessageModelList.add(filterSyslogMessageModel);
            }
            deviceResponseModel.setData(filterSyslogMessageModelList);
            long count = logMessageRepository.count(NmsSyslogSpecification.filterBy( message.getFacility (),message.getHostname (), message.getMessage (),message.getMessageType (), message.getSeverity (), String.valueOf (message.getTimestamp ())
            ));
            deviceResponseModel.setTotal(String.valueOf(count));
            deviceResponseModel.setType("SUCCESS");
            deviceResponseModel.setRemarks("SUCCESSFULLY SENT");
            return deviceResponseModel;
        } catch(Exception ex){
            deviceResponseModel.setData(null);
            deviceResponseModel.setTotal("0");
            deviceResponseModel.setType("ERROR");
            deviceResponseModel.setRemarks("INCORRECT API");
            return deviceResponseModel;
        }
    }

    public Map<String, Object> getSysLogTimeline() {

        Map<String, Object> deviceTimelineMap = new HashMap<>();
        try{
            List<SysLogMessages> nmsAlarmsList = logMessageRepository.sysLogTimeline();
            List<SyslogTimelineInfoModel> deviceTimelineInfoModelList = new ArrayList<>();
            for(SysLogMessages nmsAlarms : nmsAlarmsList){
                SyslogTimelineInfoModel syslogTimelineInfoModel = new SyslogTimelineInfoModel();
                syslogTimelineInfoModel.setReceivingDateTime(String.valueOf (nmsAlarms.getTimestamp ()));
                syslogTimelineInfoModel.setFacility (nmsAlarms.getFacility ());
                syslogTimelineInfoModel.setHostname (nmsAlarms.getHostname ());
                syslogTimelineInfoModel.setMessage (nmsAlarms.getMessage ());
                syslogTimelineInfoModel.setMessageType (nmsAlarms.getMessageType ());
                syslogTimelineInfoModel.setSevirity (nmsAlarms.getSeverity ());
                syslogTimelineInfoModel.setReceivingDateTime (String.valueOf (nmsAlarms.getTimestamp ()));
                deviceTimelineInfoModelList.add(syslogTimelineInfoModel);
            }
            deviceTimelineMap.put(MessageStringConstants.DATA, deviceTimelineInfoModelList);
            deviceTimelineMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            deviceTimelineMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return deviceTimelineMap;
        } catch (Exception ex){
            deviceTimelineMap.put(MessageStringConstants.DATA, null);
            deviceTimelineMap.put(MessageStringConstants.TYPE, MessageStringConstants.FAILED);
            deviceTimelineMap.put(MessageStringConstants.REMARK, ex);
            return deviceTimelineMap;
        }
    }


    public SysLogMessages createSysLogMessage(SysLogMessages syslogMessage) {

        try {
            return logMessageRepository.save(syslogMessage);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create SysLogMessage", e);
        }
    }

    public List<SysLogMessages> getAllSysLogMessages() {

        try {
            return logMessageRepository.findAll();
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve all SysLogMessages", e);
        }
    }

    public Optional<SysLogMessages> getSysLogMessageById(Long id) {

        try {
            return logMessageRepository.findById(id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to retrieve SysLogMessage by ID: " + id, e);
        }
    }

    public SysLogMessages updateSysLogMessage(Long id, SysLogMessages syslogMessage) {

        try {
            Optional<SysLogMessages> existingMessage = logMessageRepository.findById(id);
            if (existingMessage.isPresent()) {
                syslogMessage.setId(id);
                return logMessageRepository.save(syslogMessage);
            } else {
                throw new RuntimeException("SysLogMessage with ID " + id + " not found in the database");
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to update SysLogMessage with ID: " + id, e);
        }
    }

    public void deleteSysLogMessage(Long id) {

        try {
            logMessageRepository.deleteById(id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete SysLogMessage with ID: " + id, e);
        }
    }

}
