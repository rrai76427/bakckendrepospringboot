package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.messages.NmsNeTypesPojo;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.specification.NmsEventSpecification;
import com.crl.nms.specification.NmsNeTypeSpecification;
import com.crl.nms.specification.NmsProcessSpecification;
import com.crl.nms.utility.DeviceStatus;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

/**
 *
 * @author Sneha Prajapati
 */
@Service
@Transactional
public class ReportService {

    @Autowired
    NmsAlarmsRepo alarmRepo;

    @Autowired
    NmsInfoEventRepo nmsInfoEventRepo;

    @Autowired
    NmsNeDetailRepo nmsNeDetailRepo;

    @Autowired
    NmsNeProcessesRepo nmsNeProcessesRepo;

    @Autowired
    NmsNeTypesRepo nmsNeTypesRepo;

    public AlarmReportVO getAllAlarmReport(ReportModel obj) throws ParseException {

        System.out.println("Data");
        DateFormat formatter1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date1 = formatter1.parse(obj.getFromdatetime());
        Date date2 = formatter1.parse(obj.getTodatetime());
        NmsNeDetail type = new NmsNeDetail("%_" + obj.getDevicetype());
        NmsNeDetail neKey = new NmsNeDetail(obj.getDevicename());
        List<NmsAlarms> lst;
        if (obj.getNename().equals("ALL")) {
            lst = alarmRepo.findByNekeyLikeAndReceivingDateTimeBetweenOrderByReceivingDateTimeDesc(type, date1, date2);
        } else {
            lst = alarmRepo.findByNekeyAndReceivingDateTimeBetweenOrderByReceivingDateTimeDesc(neKey, date1, date2);
        }
        List<AlarmReport> result = new ArrayList<>();
        for (NmsAlarms nmsAlarms : lst) {
            AlarmReport alr = new AlarmReport();
            alr.setNeKey(Global.neKey_nmsNeDetail_map.get(nmsAlarms.getNekey()));
            DateFormat clearDt = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
            try {
                String cdt = clearDt.format(nmsAlarms.getClearingDateTime());
                System.out.println("cdt" + cdt);
                String[] arr = cdt.split("-");
                String[] arr2 = arr[2].split(" ");
                if (arr2[0].equals("9999")) {
                    alr.setCleardate("");
                } else {
                    alr.setCleardate(new SimpleDateFormat("dd-MM-yyyy hh:mm:ss").format(nmsAlarms.getClearingDateTime()));
                }
            } catch (NullPointerException e) {
                alr.setCleardate("");
                System.out.println(e.getMessage());
            }
            if (obj.getNename().equals("ALL")) {
                NmsNeDetailModel obj1 = Global.neDetailsViewInfo.get(nmsAlarms.getNekey());
                if (obj1 != null) {
                    alr.setDevicename(obj1.getNeDesc());
                } else {
                    continue;
                }
            } else {
                alr.setDevicename(obj.getNename());
            }
            alr.setRecvdate(new SimpleDateFormat("dd-MM-yyyy hh:mm:ss").format(nmsAlarms.getReceivingDateTime()));
            System.out.println(alr.getRecvdate());
            alr.setNeStatus(Short.toString(nmsAlarms.getFaultStatus()));
            switch (nmsAlarms.getFaultStatus()) {
                case 0:
                    alr.setNeStatus("ALL");
                    break;
                case 1:
                    alr.setNeStatus("OPEN");
                    break;
                case 2:
                    alr.setNeStatus("AUTO-ESCLATION");
                    break;
                case 3:
                    alr.setNeStatus("MANUAL-ESCLATION");
                    break;
                case 4:
                    alr.setNeStatus("AUTO-CLOSE");
                    break;
                default:
                    alr.setNeStatus("MANUAL-CLOSE");
                    break;
            }
            switch (nmsAlarms.getSeverity()) {
                case 1:
                    alr.setSeverity("CRITICAL");
                    break;
                case 2:
                    alr.setSeverity("NON-CRITICAL");
                    break;
                case 3:
                    alr.setSeverity("INFORMATIVE");
                    break;
                default:
                    alr.setSeverity("NA");
                    break;
            }
            alr.setAlarmdesc(nmsAlarms.getAlarmDesc());
            if (nmsAlarms.getRemark() == null || "null".equals(nmsAlarms.getRemark()) || " ".equals(nmsAlarms.getRemark())) {
                alr.setRemarks("NA");
            } else {
                alr.setRemarks(nmsAlarms.getRemark());
            }
            result.add(alr);
        }
        AlarmReportVO alarmReport = new AlarmReportVO();
        alarmReport.setData(result);
        return alarmReport;
    }

    public ProcessViewDataVO getFilteredProcessReport(FilterProcessModel message) {

        ProcessViewDataVO processViewDataVO = new ProcessViewDataVO();
        try{
            PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));

            Page<NmsNeProcesses> nmsNeProcessesList = nmsNeProcessesRepo.findAll(NmsProcessSpecification.filterBy(message.getDeviceType(), message.getFromDatetime(), message.getToDatetime(),
                    message.getProState(), message.getProName(),
                    message.getDeviceName(), message.getSortBy(), message.getSortOrder()), pageable);
            List<ProcessViewVO> processViewVOList = new ArrayList<>();
            for(NmsNeProcesses processes : nmsNeProcessesList.getContent()){
                ProcessViewVO processViewVO = new ProcessViewVO();
                processViewVO.setNeName(processes.getNmsNeDetail().getNeDesc());
                processViewVO.setName(processes.getNmsNeProcessesPK().getProcname());
                if(processes.getProcstatus() != null){
                    processViewVO.setStatus(processes.getProcstatus().toString());
                    processViewVO.setStatusStr(Global.id_processStatusMap.get(processes.getProcstatus().toString()).getDescription());
                    processViewVO.setStatusClr(Global.id_processStatusMap.get(processes.getProcstatus().toString()).getColor());
                } else {
                    processViewVO.setStatus("NA");
                    processViewVO.setStatusStr("NA");
                    processViewVO.setStatusClr("NA");
                }
                if(processes.getProcno() != null){
                    processViewVO.setProcNo(processes.getProcno().toString());
                } else {
                    processViewVO.setProcNo("NA");
                }
                processViewVO.setProcPath(processes.getProcpath());
                processViewVO.setProcSize(processes.getProcsize());
                processViewVO.setProcChksum(processes.getProccksum());
                processViewVO.setRunDuration(processes.getRunDuration());
                if(processes.getCpuPercent() != null){
                    processViewVO.setCpuUtilPercent(processes.getCpuPercent().toString());
                } else {
                    processViewVO.setCpuUtilPercent("NA");
                }
                if(processes.getMemPercent() != null){
                    processViewVO.setMemUtilPercent(processes.getMemPercent().toString());
                } else {
                    processViewVO.setMemUtilPercent("NA");
                }
                processViewVO.setIoreadBytes(processes.getIoreadBytes());
                processViewVO.setIowriteBytes(processes.getIowriteBytes());
                if(processes.getProcstate() != null){
                    processViewVO.setProState(processes.getProcstate().toString());
                    processViewVO.setProStateStr(Global.id_processStateMap.get(processes.getProcstate().toString()).getDescription());
                    processViewVO.setProStateClr(Global.id_processStateMap.get(processes.getProcstate().toString()).getColor());
                } else {
                    processViewVO.setProState("NA");
                    processViewVO.setProStateStr("NA");
                    processViewVO.setProStateClr("NA");
                }
                processViewVO.setNeKey(processes.getNmsNeDetail().getNekey());
                processViewVO.setDeviceType(processes.getNmsNeDetail().getNeType().getNeType().toString());
                processViewVO.setDeviceTypeStr(processes.getNmsNeDetail().getNeType().getNeDesc());
                processViewVOList.add(processViewVO);
            }
            processViewDataVO.setData(processViewVOList);
            long count = nmsNeProcessesRepo.count(NmsProcessSpecification.filterBy(message.getDeviceType(), message.getFromDatetime(), message.getToDatetime(),
                    message.getProState(), message.getProName(), message.getDeviceName(), message.getSortBy(), message.getSortOrder()));
            processViewDataVO.setTotal(String.valueOf(count));
            processViewDataVO.setType("SUCCESS");
            processViewDataVO.setRemarks("SUCCESSFULLY SENT");
            return processViewDataVO;
        } catch(Exception ex){
            processViewDataVO.setData(null);
            processViewDataVO.setTotal("0");
            processViewDataVO.setType("ERROR");
            processViewDataVO.setRemarks(ex.getMessage());
            return processViewDataVO;
        }

    }

    public FetchingTemplateModel<?> getUserLoginReport(UserActivityReportRequestModel message) {

        var fetchingTemplateModel = new FetchingTemplateModel<ActivityReport>();
        try {
            PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));

            Page<NmsInfoEvents> nmsInfoEventsList = nmsInfoEventRepo.findAll(NmsEventSpecification.filterUserLogIn(message.getFromDate(), message.getToDate(), message.getFirstName(), message.getLastName(), message.getEmail(), message.getSortBy(), message.getSortOrder()), pageable);
            var activityReportList = new ArrayList<ActivityReport>();
            for (NmsInfoEvents nmsInfoEvents : nmsInfoEventsList.getContent()) {
                ActivityReport activityReport = new ActivityReport();
                activityReport.setFirstname(nmsInfoEvents.getFirstname());
                activityReport.setLastname(nmsInfoEvents.getLastname());
                activityReport.setEmail(nmsInfoEvents.getNmsInfoEventsPK().getEmail());
                activityReport.setActivitydesc(nmsInfoEvents.getActivityDesc());
                activityReport.setRecvdate(nmsInfoEvents.getNmsInfoEventsPK().getRecvDatetime().toString());
                activityReportList.add(activityReport);
            }
            fetchingTemplateModel.setData(activityReportList);
            long count = nmsInfoEventRepo.count(NmsEventSpecification.filterUserLogIn(message.getFromDate(), message.getToDate(), message.getFirstName(), message.getLastName(), message.getEmail(), message.getSortBy(), message.getSortOrder()));
            fetchingTemplateModel.setTotal(String.valueOf(count));
            fetchingTemplateModel.setType("SUCCESS");
            fetchingTemplateModel.setRemarks("SUCCESSFULLY SENT");
            return fetchingTemplateModel;
        } catch (Exception ex) {
            fetchingTemplateModel.setData(null);
            fetchingTemplateModel.setTotal("0");
            fetchingTemplateModel.setType("ERROR");
            fetchingTemplateModel.setRemarks("INCORRECT API");
            return fetchingTemplateModel;
        }
    }

    public FetchingTemplateModel<?> getFilteredDeviceType(DeviceTypeFilterRequestModel message) {

        var fetchingTemplateModel = new FetchingTemplateModel<NmsNeTypesPojo>();
        try {
            PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));

            Page<NmsNeTypes> nmsNeTypesPage = nmsNeTypesRepo.findAll(NmsNeTypeSpecification.filterBy(message.getNeType(), message.getGroupNo(), message.getIpFlg(), message.getIsSnmpDevice(), message.getSortBy(), message.getSortOrder()), pageable);
            var nmsNeTypesList = new ArrayList<NmsNeTypesPojo>();
            for(NmsNeTypes nmsNeTypes : nmsNeTypesPage.getContent()){
                nmsNeTypesList.add(convertNeTypeToNeTypePojo(nmsNeTypes));
            }
            fetchingTemplateModel.setData(nmsNeTypesList);
            long count = nmsNeTypesRepo.count(NmsNeTypeSpecification.filterBy(message.getNeType(), message.getGroupNo(), message.getIpFlg(), message.getIsSnmpDevice(), message.getSortBy(), message.getSortOrder()));
            fetchingTemplateModel.setTotal(String.valueOf(count));
            fetchingTemplateModel.setType("SUCCESS");
            fetchingTemplateModel.setRemarks("SUCCESSFULLY SENT");
            return fetchingTemplateModel;
        } catch (Exception ex) {
            fetchingTemplateModel.setData(null);
            fetchingTemplateModel.setTotal("0");
            fetchingTemplateModel.setType("ERROR");
            fetchingTemplateModel.setRemarks("INCORRECT API");
            return fetchingTemplateModel;
        }
    }

    private NmsNeTypesPojo convertNeTypeToNeTypePojo(NmsNeTypes nmsNeTypes){

        NmsNeTypesPojo nmsNeTypesPojo = new NmsNeTypesPojo();
        nmsNeTypesPojo.setNeType(nmsNeTypes.getNeType());
        nmsNeTypesPojo.setNeDesc(nmsNeTypes.getNeDesc());
        nmsNeTypesPojo.setNeIcon(nmsNeTypes.getNeIcon());
        nmsNeTypesPojo.setSpecificHw(nmsNeTypes.getSpecificHw());
        nmsNeTypesPojo.setPollType(nmsNeTypes.getPollType());
        nmsNeTypesPojo.setIpFlg(nmsNeTypes.getIpFlg());
        nmsNeTypesPojo.setPollingInterval(nmsNeTypes.getPollingInterval());
        nmsNeTypesPojo.setGroupNo(nmsNeTypes.getGroupNo());
        nmsNeTypesPojo.setSnmpPort(nmsNeTypes.getSnmpPort());
        nmsNeTypesPojo.setIsSnmpDevice(nmsNeTypes.getIsSnmpDevice());
        nmsNeTypesPojo.setIsRamApplicable(nmsNeTypes.getIsRamApplicable());
        nmsNeTypesPojo.setIsCpuApplicable(nmsNeTypes.getIsCpuApplicable());
        nmsNeTypesPojo.setIsHddApplicable(nmsNeTypes.getIsHddApplicable());
        nmsNeTypesPojo.setIsPortApplicable(nmsNeTypes.getIsPortApplicable());
        return nmsNeTypesPojo;
    }

    public EventReportResponseModel getFilteredEventList(EventReportModel message) {

        PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));
        Page<NmsInfoEvents> nmsInfoEventsList = nmsInfoEventRepo.findAll(NmsEventSpecification.filterBy(message.getFromDate(), message.getToDate(),
                message.getUserName()), pageable);
        List<ActivityReport> activityReportList = new ArrayList<>();
        EventReportResponseModel eventReportResponseModel = new EventReportResponseModel();
        for(NmsInfoEvents nmsInfoEvents : nmsInfoEventsList.getContent()){
            ActivityReport activityReport = new ActivityReport();
            activityReport.setActivitydesc(nmsInfoEvents.getActivityDesc());
            activityReport.setRecvdate(nmsInfoEvents.getNmsInfoEventsPK().getRecvDatetime().toString());
            activityReport.setFirstname(nmsInfoEvents.getFirstname());
            activityReport.setLastname(nmsInfoEvents.getLastname());
            activityReport.setEmail(nmsInfoEvents.getNmsInfoEventsPK().getEmail());
            activityReportList.add(activityReport);
        }
        eventReportResponseModel.setData(activityReportList);
        long count = nmsInfoEventRepo.count(NmsEventSpecification.filterBy(message.getFromDate(), message.getToDate(), message.getUserName()));
        eventReportResponseModel.setTotalCount(String.valueOf(count));
        return eventReportResponseModel;
    }

    public FetchingTemplateModel<?> getUserActivityReport(UserActivityReportRequestModel message) {

        var fetchingTemplateModel = new FetchingTemplateModel<ActivityReport>();
        try {
            PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));

            Page<NmsInfoEvents> nmsInfoEventsList = nmsInfoEventRepo.findAll(NmsEventSpecification.filterUserActivity(message.getFromDate(), message.getToDate(), message.getFirstName(), message.getLastName(), message.getEmail(), message.getSortBy(), message.getSortOrder()), pageable);
            var activityReportList = new ArrayList<ActivityReport>();
            for (NmsInfoEvents nmsInfoEvents : nmsInfoEventsList.getContent()) {
                ActivityReport activityReport = new ActivityReport();
                activityReport.setFirstname(nmsInfoEvents.getFirstname());
                activityReport.setLastname(nmsInfoEvents.getLastname());
                activityReport.setEmail(nmsInfoEvents.getNmsInfoEventsPK().getEmail());
                activityReport.setActivitydesc(nmsInfoEvents.getActivityDesc());
                activityReport.setRecvdate(nmsInfoEvents.getNmsInfoEventsPK().getRecvDatetime().toString());
                activityReportList.add(activityReport);
            }
            fetchingTemplateModel.setData(activityReportList);
            long count = nmsInfoEventRepo.count(NmsEventSpecification.filterUserActivity(message.getFromDate(), message.getToDate(), message.getFirstName(), message.getLastName(), message.getEmail(), message.getSortBy(), message.getSortOrder()));
            fetchingTemplateModel.setTotal(String.valueOf(count));
            fetchingTemplateModel.setType("SUCCESS");
            fetchingTemplateModel.setRemarks("SUCCESSFULLY SENT");
            return fetchingTemplateModel;
        } catch (Exception ex) {
            fetchingTemplateModel.setData(null);
            fetchingTemplateModel.setTotal("0");
            fetchingTemplateModel.setType("ERROR");
            fetchingTemplateModel.setRemarks("INCORRECT API");
            return fetchingTemplateModel;
        }
    }

    public static double calculatePercentage(Object numerator, Object denominator) throws IllegalArgumentException {
        // Check if values are instances of Number
        if (numerator instanceof Number && denominator instanceof Number) {
            // Cast to double for calculation
            double val4 = ((Number) numerator).doubleValue();
            double val2 = ((Number) denominator).doubleValue();

            // Check for division by zero
            if (val2 == 0) {
                throw new IllegalArgumentException("Division by zero is not allowed.");
            }

            // Calculate percentage
            double percentage = (val4 * 100) / val2;

            // Round to one decimal place using BigDecimal
            BigDecimal bd = new BigDecimal(Double.toString(percentage));
            bd = bd.setScale(1, RoundingMode.HALF_UP);

            // Return rounded percentage as double
            return bd.doubleValue();
        } else {
            throw new IllegalArgumentException("Both values must be instances of Number.");
        }
    }

    public FetchingTemplateModel<?> getOverallStatusByDeviceType() {
        var res = new FetchingTemplateModel<DeviceStatusByDeviceTypeModal>();
        try {
            var resFromDb = nmsNeDetailRepo.getNeTypeStatusCount();

            var data = new ArrayList<DeviceStatusByDeviceTypeModal>();
            for (var row : resFromDb) {
                try {
                    var deviceStatus = new DeviceStatusByDeviceTypeModal();
                    deviceStatus.setDeviceType(row.get(0).toString());
                    deviceStatus.setDeviceTypeDesc(row.get(1).toString());

                    var deviceData = new ArrayList<DeviceStatusModal>();

                    deviceData.add(new DeviceStatusModal(
                            DeviceStatus.getDeviceStatusByKey((short) 1), (Long) row.get(3), calculatePercentage(row.get(3), row.get(2))));
                    deviceData.add(new DeviceStatusModal(
                            DeviceStatus.getDeviceStatusByKey((short) 2), (Long) row.get(4), calculatePercentage(row.get(4), row.get(2))));
                    deviceData.add(new DeviceStatusModal(
                            DeviceStatus.getDeviceStatusByKey((short) 3), (Long) row.get(5), calculatePercentage(row.get(5), row.get(2))));
                    deviceStatus.setDeviceData(deviceData);

                    data.add(deviceStatus);
                } catch (Exception ex) {
                    System.out.println("[getOverallStatusByDeviceType] " + ex.getMessage());
                }
            }
            res.setType(MessageStringConstants.SUCCESS);
            res.setRemarks(MessageStringConstants.DATA_FETCHED);
            res.setData(data);
        } catch (Exception ex) {
            res.setType(MessageStringConstants.FAILED);
            res.setRemarks(MessageStringConstants.ERROR_OCCURRED + ex.getMessage());
        }
        return res;
    }
}
