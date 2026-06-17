package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.utility.CustomDashboardConstant;
import com.crl.nms.utility.MessageStringConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Sneha Prajapati
 */
@Service
@Transactional
@RequiredArgsConstructor
public class StaticDashboardService {

    private final ObjectMapper objectMapper;

    private static final Logger logger = LoggerFactory.getLogger(StaticDashboardService.class);

    @Autowired
    NmsNeDetailRepo neDetailRepo;

    @Autowired
    NmsNeTypesRepo neTypesRepo;

    @Autowired
    NmsNeDeviceStatsRepo neDeviceStatsRepo;

    @Autowired
    NmsAlarmsRepo neAlarmsRepo;

    @Autowired
    AlarmSeverityEnumRepo alarmSeverityEnumRepo;

    @Autowired
    NmsNeProcessesRepo neNeProcessesRepo;

    @Autowired
    StaticDashboardRepo staticDashboardRepo;

    @Autowired
    NmsNeDeviceInterfaceDetailRepo nmsNeDeviceInterfaceDetailRepo;

    @Autowired
    TopologyDetailsRepo topologyDetailsRepo;

    public Integer getDefaultStaticDashboard() {

        List<StaticDashboard> staticDashboardList = staticDashboardRepo.findAll();
        for (StaticDashboard staticDashboard : staticDashboardList) {
            if (staticDashboard.getDefaultFlag() == 1) {
                return staticDashboard.getDashboardId();
            }
        }
        return null;
    }

    public ResponseModel createStaticDashboard(WidgetConfigModel widgetConfigModel) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<StaticDashboard> staticDashboardList = staticDashboardRepo.findAll();
            for (StaticDashboard staticDashboardObj : staticDashboardList) {
                if (staticDashboardObj.getDashboardName().equalsIgnoreCase(widgetConfigModel.getDashboardName())) {
                    responseModel.setType("ERROR");
                    responseModel.setRemarks("DASHBOARD TITLE IS ALREADY USED. PLEASE PROVIDE THE DIFFERENT TITLE!!");
                    responseModel.setData(null);
                    return responseModel;
                }
            }
            StaticDashboard staticDashboard = new StaticDashboard();
            staticDashboard.setDashboardName(widgetConfigModel.getDashboardName());
            staticDashboard.setUserName(widgetConfigModel.getUserName());
            staticDashboard.setDescription(widgetConfigModel.getDashboardDescription());
            Integer dashboardId = maxDashboardId();
            staticDashboard.setDashboardId(dashboardId);
            staticDashboard.setWidgetSize(0);
            staticDashboard.setDefaultFlag(0);
            staticDashboardRepo.save(staticDashboard);
            responseModel.setType("SUCCESS");
            responseModel.setRemarks("THE DASHBOARD HAS BEEN SUCCESSFULLY CREATED!!");
            List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
            ResponseInfoModel responseInfoModel = new ResponseInfoModel();
            responseInfoModel.setId(dashboardId.toString());
            responseInfoModel.setValue(widgetConfigModel.getDashboardDescription());
            responseInfoModelList.add(responseInfoModel);
            responseModel.setData(responseInfoModelList);
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    private Integer maxDashboardId() {

        List<StaticDashboard> staticDashboardList = staticDashboardRepo.findAll();
        int returnData = 0;
        for (StaticDashboard staticDashboard : staticDashboardList) {
            if (staticDashboard.getDashboardId() > returnData) {
                returnData = staticDashboard.getDashboardId();
            }
        }
        returnData++;
        return returnData;
    }

    public ResponseModel updateStaticDashboard(WidgetConfigModel widgetConfigModel) {

        ResponseModel responseModel = new ResponseModel();
        try {
            if (widgetConfigModel.getDashboardId() == null || widgetConfigModel.getDashboardId().isEmpty()) {
                responseModel.setType("ERROR");
                responseModel.setRemarks("PLEASE PROVIDE THE DASHBOARD ID!!");
                responseModel.setData(null);
                return responseModel;
            }
            Optional<StaticDashboard> staticDashboard = staticDashboardRepo.findById(Integer.parseInt(widgetConfigModel.getDashboardId()));
            if (staticDashboard.isPresent()) {
                if (widgetConfigModel.getDashboardName() != null && !widgetConfigModel.getDashboardName().isEmpty()) {
                    staticDashboard.get().setDashboardName(widgetConfigModel.getDashboardName());
                }
                if (widgetConfigModel.getDefaultFlag() != null && !widgetConfigModel.getDefaultFlag().isEmpty()) {
                    staticDashboard.get().setDefaultFlag(Integer.parseInt(widgetConfigModel.getDefaultFlag()));
                }
                if (widgetConfigModel.getDashboardDescription() != null && !widgetConfigModel.getDashboardDescription().isEmpty()) {
                    staticDashboard.get().setDescription(widgetConfigModel.getDashboardDescription());
                }
                if (widgetConfigModel.getUserName() != null && !widgetConfigModel.getUserName().isEmpty()) {
                    staticDashboard.get().setUserName(widgetConfigModel.getUserName());
                }
                List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                if (widgetConfigModel.getDashboardData() != null) {
                    List<WidgetInfoModel> widgetList = widgetConfigModel.getDashboardData();
                    staticDashboard.get().setWidgetSize(widgetList.size());
                    staticDashboard.get().setDashboardData(objectMapper.readTree(objectMapper.writeValueAsString(widgetConfigModel.getDashboardData())));
                    for (WidgetInfoModel widgetInfoModel : widgetConfigModel.getDashboardData()) {
                        ResponseInfoModel responseInfoModel = new ResponseInfoModel();
                        responseInfoModel.setId(widgetInfoModel.getWidgetId());
                        responseInfoModel.setValue(widgetInfoModel.getWidgetTitle());
                        responseInfoModelList.add(responseInfoModel);
                    }
                    responseModel.setData(responseInfoModelList);
                } else {
                    ResponseInfoModel responseInfoModel = new ResponseInfoModel();
                    responseInfoModel.setValue(widgetConfigModel.getDashboardName());
                    responseInfoModel.setId(widgetConfigModel.getDashboardId());
                    responseInfoModelList.add(responseInfoModel);
                    responseModel.setData(responseInfoModelList);
                }
                staticDashboardRepo.save(staticDashboard.get());
                responseModel.setType("SUCCESS");
                responseModel.setRemarks("THE DASHBOARD HAS BEEN SUCCESSFULLY UPDATED!!");

            } else {
                responseModel.setType("ERROR");
                responseModel.setRemarks("PLEASE ENTER THE CORRECT DASHBOARD ID!!");
                responseModel.setData(null);
            }
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public List<StaticDashboard> getStaticDashboardList() {

        return staticDashboardRepo.findAll();
    }

    public ResponseModel setDefaultStaticDashboard(String dashboardId) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<StaticDashboard> staticDashboardList = staticDashboardRepo.findAll();
            for (StaticDashboard staticDashboard : staticDashboardList) {
                if (staticDashboard.getDashboardId() == Integer.parseInt(dashboardId)) {
                    staticDashboard.setDefaultFlag(CustomDashboardConstant.DEFAULT_DASHBOARD);
                    responseModel.setType("SUCCESS");
                    responseModel.setRemarks("THE DASHBOARD HAS BEEN SET DEFAULT SUCCESSFULLY !!");
                    List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                    ResponseInfoModel responseInfoModel = new ResponseInfoModel(staticDashboard.getDashboardId(), staticDashboard);
                    responseInfoModelList.add(responseInfoModel);
                    responseModel.setData(responseInfoModelList);
                } else {
                    staticDashboard.setDefaultFlag(CustomDashboardConstant.NON_DEFAULT_DASHBOARD);
                }
                staticDashboardRepo.save(staticDashboard);
            }
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public FetchingTemplateModel<?> getProcessRamLoad(FilterDeviceModel message) {

        var response = new FetchingTemplateModel<DeviceRamLoadModel>();
        try {
            var dbDataList = neNeProcessesRepo.getPaginatedProcessLoad(Integer.parseInt(message.getLimit()), Integer.parseInt(message.getOffset()));
            var responseDataList = new ArrayList<DeviceRamLoadModel>();
            for (var nmsNeProcess : dbDataList) {
                try {
                    var ramLoadDetails = new DeviceRamLoadModel();

                    ramLoadDetails.setProcessName(nmsNeProcess.get(0) != null ? nmsNeProcess.get(0).toString() : null);
                    ramLoadDetails.setDevice(nmsNeProcess.get(1) != null ? nmsNeProcess.get(1).toString() : null);
                    ramLoadDetails.setDeviceType(nmsNeProcess.get(2) != null ? nmsNeProcess.get(2).toString() : null);
                    ramLoadDetails.setRamUtilization(nmsNeProcess.get(4) != null ? nmsNeProcess.get(4).toString() : null);
                    responseDataList.add(ramLoadDetails);
                } catch (Exception ex) {
                    logger.error("Incorrect Data");
                }
            }
            response.setData(responseDataList);
            long count = responseDataList.size();
            response.setTotal(String.valueOf(count));
            response.setType(MessageStringConstants.SUCCESS);
            response.setRemarks(MessageStringConstants.DATA_FETCHED);
            return response;
        } catch (Exception ex) {
            response.setData(null);
            response.setTotal("0");
            response.setType(MessageStringConstants.ERROR);
            response.setRemarks(MessageStringConstants.INCORRECT_API);
            return response;
        }
    }

    public FetchingTemplateModel<?> getProcessCpuLoad(FilterDeviceModel message) {

        var response = new FetchingTemplateModel<DeviceCpuLoadModel>();
        try {
            var dbDataList = neNeProcessesRepo.getPaginatedProcessLoad(Integer.parseInt(message.getLimit()), Integer.parseInt(message.getOffset()));
            var responseDataList = new ArrayList<DeviceCpuLoadModel>();
            for (var nmsNeProcess : dbDataList) {
                try {
                    var cpuLoadDetails = new DeviceCpuLoadModel();
                    cpuLoadDetails.setProcessName(nmsNeProcess.get(0) != null ? nmsNeProcess.get(0).toString() : null);
                    cpuLoadDetails.setDevice(nmsNeProcess.get(1) != null ? nmsNeProcess.get(1).toString() : null);
                    cpuLoadDetails.setDeviceType(nmsNeProcess.get(2) != null ? nmsNeProcess.get(2).toString() : null);
                    cpuLoadDetails.setCpuUtilization(nmsNeProcess.get(3) != null ? nmsNeProcess.get(3).toString() : null);
                    responseDataList.add(cpuLoadDetails);
                } catch (Exception ex) {
                    logger.error("Incorrect Data");
                }
            }
            response.setData(responseDataList);
            long count = responseDataList.size();
            response.setTotal(String.valueOf(count));
            response.setType(MessageStringConstants.SUCCESS);
            response.setRemarks(MessageStringConstants.DATA_FETCHED);
            return response;
        } catch (Exception ex) {
            response.setData(null);
            response.setTotal("0");
            response.setType(MessageStringConstants.ERROR);
            response.setRemarks(MessageStringConstants.INCORRECT_API);
            return response;
        }
    }

    private Boolean limitAndOffsetAreValid(FilterDeviceModel message) {

        return (message.getOffset() != null && message.getOffset().matches("-?\\d+")
                &&
                (message.getLimit() != null && message.getLimit().matches("-?\\d+")));
    }

    public FetchingTemplateModel<DeviceHddLoadModel> getPaginatedHDDLoad(FilterDeviceModel message) {

        var response = new FetchingTemplateModel<DeviceHddLoadModel>();
        try {
            if (!limitAndOffsetAreValid(message)) {
                throw new Exception(MessageStringConstants.PROVIDE_VALID_LIMIT_OFFSET);
            }
            var dbResponse = neDeviceStatsRepo.getPaginatedTopHddUsage(
                    Integer.parseInt(message.getLimit()), Integer.parseInt(message.getOffset()));
            var responseDataList = new ArrayList<DeviceHddLoadModel>();
            for (var row : dbResponse) {
                try {
                    var deviceDetails = new DeviceHddLoadModel();
                    deviceDetails.setHddUtilization(row.getFirst().toString());
                    deviceDetails.setDeviceType(row.get(1).toString());
                    deviceDetails.setDevice(row.get(2).toString());

                    responseDataList.add(deviceDetails);
                } catch (Exception ex) {
                    logger.error("Incorrect Data");
                }
            }
            response.setData(responseDataList);
            response.setTotal(String.valueOf(responseDataList.size()));
            response.setType(MessageStringConstants.SUCCESS);
            response.setRemarks(MessageStringConstants.DATA_FETCHED);
            return response;
        } catch (Exception ex) {
            response.setData(null);
            response.setTotal("0");
            response.setType(MessageStringConstants.FAILED);
            response.setRemarks(MessageStringConstants.ERROR_OCCURRED + ex.getMessage());
            return response;
        }
    }

    public FetchingTemplateModel<?> getPaginatedRamLoad(FilterDeviceModel message) {

        var response = new FetchingTemplateModel<DeviceRamLoadModel>();
        try {
            if (!limitAndOffsetAreValid(message)) {
                throw new Exception(MessageStringConstants.PROVIDE_VALID_LIMIT_OFFSET);
            }
            var dbResponse = neDeviceStatsRepo.getPaginatedTopRamUsage(
                    Integer.parseInt(message.getLimit()), Integer.parseInt(message.getOffset()));
            var responseDataList = new ArrayList<DeviceRamLoadModel>();
            for (var ramDetail : dbResponse) {
                try {
                    var deviceDetails = new DeviceRamLoadModel();

                    deviceDetails.setRamUtilization(ramDetail.getFirst().toString());
                    deviceDetails.setDeviceType(ramDetail.get(1).toString());
                    deviceDetails.setDevice(ramDetail.get(2).toString());

                    responseDataList.add(deviceDetails);
                } catch (Exception ex) {
                    logger.error("Incorrect Data");
                }
            }
            response.setData(responseDataList);
            response.setTotal(String.valueOf(responseDataList.size()));
            response.setType(MessageStringConstants.SUCCESS);
            response.setRemarks(MessageStringConstants.DATA_FETCHED);
            return response;
        } catch (Exception ex) {
            response.setData(null);
            response.setTotal("0");
            response.setType(MessageStringConstants.FAILED);
            response.setRemarks(MessageStringConstants.ERROR_OCCURRED + ex.getMessage());
            return response;
        }
    }

    public FetchingTemplateModel<?> getPaginatedCpuLoad(FilterDeviceModel message) {

        var response = new FetchingTemplateModel<DeviceCpuLoadModel>();
        try {
            if (!limitAndOffsetAreValid(message)) {
                throw new Exception(MessageStringConstants.PROVIDE_VALID_LIMIT_OFFSET);
            }
            var dbResponse = neDeviceStatsRepo.getPaginatedTopCpuUsage(
                    Integer.parseInt(message.getLimit()), Integer.parseInt(message.getOffset()));
            var responseDataList = new ArrayList<DeviceCpuLoadModel>();
            for (var row : dbResponse) {
                try {
                    var deviceDetails = new DeviceCpuLoadModel();

                    deviceDetails.setCpuUtilization(row.getFirst().toString());
                    deviceDetails.setDeviceType(row.get(1).toString());
                    deviceDetails.setDevice(row.get(2).toString());

                    responseDataList.add(deviceDetails);
                } catch (Exception ex) {
                    logger.error("Incorrect Data");
                }
            }
            response.setData(responseDataList);
            response.setTotal(String.valueOf(responseDataList.size()));
            response.setType(MessageStringConstants.SUCCESS);
            response.setRemarks(MessageStringConstants.DATA_FETCHED);
            return response;
        } catch (Exception ex) {
            response.setData(null);
            response.setTotal("0");
            response.setType(MessageStringConstants.FAILED);
            response.setRemarks(MessageStringConstants.ERROR_OCCURRED + ex.getMessage());
            return response;
        }
    }

    private Integer getDeviceTypeIndex(List<SeverityByDeviceTypeModel> dataList, String deviceType) {

        for (int i = 0; i < dataList.size(); i++) {
            if (dataList.get(i).getDeviceType().equals(deviceType)) {
                return i;
            }
        }
        return null;
    }

    public RecentAlarmsModel getRecentAlarms() {

        var response = new RecentAlarmsModel();
        try {
            var severitySummaryByDeviceType = neAlarmsRepo.getSeveritySummaryByDeviceType();
            var allDeviceTypes = neTypesRepo.findAll();
            var responseDataList = new ArrayList<SeverityByDeviceTypeModel>();
            for (var row : allDeviceTypes) {
                var device = new SeverityByDeviceTypeModel();
                device.setDeviceType(row.getNeDesc());
                device.setSeverityData(new ArrayList<>());
                var top10DBData = neAlarmsRepo.getTop10AlarmsDataByDeviceType(row.getNeType());
                var responseTop10DataList = new ArrayList<AlarmDataModel>();
                for (var top10DataRow : top10DBData) {
                    var data = new AlarmDataModel();
                    data.setSeverity((short) top10DataRow[0]);
                    data.setSeverityStr(Global.id_alarmSeverityMap.get(top10DataRow[0].toString()).getDescription());
                    data.setNeStatus(top10DataRow[1] != null ? (short) top10DataRow[1] : null);
                    data.setNeIp(top10DataRow[2] != null ? top10DataRow[2].toString() : null);
                    data.setNeName(top10DataRow[3] != null ? top10DataRow[3].toString() : null);
                    data.setNeType(top10DataRow[4] != null ? top10DataRow[4].toString() : null);
                    data.setNeTypeStr(top10DataRow[5] != null ? top10DataRow[5].toString() : null);
                    data.setAlarmDesc(top10DataRow[6] != null ? top10DataRow[6].toString() : null);
                    data.setRecvDateTime(top10DataRow[7] != null ? top10DataRow[7].toString() : null);
                    data.setClearingDateTime(top10DataRow[8] != null ? top10DataRow[8].toString() : null);
                    data.setNeKey(top10DataRow[9] != null ? top10DataRow[9].toString() : null);
                    data.setAlarmId(top10DataRow[10] != null ? top10DataRow[10].toString() : null);
                    data.setAckFlag(top10DataRow[11] != null ? top10DataRow[11].toString() : null);
                    responseTop10DataList.add(data);
                }
                device.setTop10Data(responseTop10DataList);
                responseDataList.add(device);
            }
            Set<String> existingSeverities = new HashSet<>();
            for (var row : severitySummaryByDeviceType) {
                var i = getDeviceTypeIndex(responseDataList, (String) row[1]);
                if (i == null) continue;
                var severityData = new AlarmSummaryModel(Global.id_alarmSeverityMap.get(row[0].toString()).getDescription(), (long) row[2]);
                var newList = responseDataList.get(i).getSeverityData();
                newList.add(severityData);
                responseDataList.get(i).setSeverityData(newList);
                existingSeverities.add(Global.id_alarmSeverityMap.get(row[0].toString()).getDescription() + "-" + row[1]);
            }
            for (var deviceTypeRow : responseDataList) {
                var severityList = deviceTypeRow.getSeverityData();
                for (var entry : Global.id_alarmSeverityMap.entrySet()) {
                    String severity = entry.getValue().getDescription() + "-" + deviceTypeRow.getDeviceType();
                    if (!existingSeverities.contains(severity)) {
                        severityList.add(new AlarmSummaryModel(entry.getValue().getDescription(), 0));
                    }
                }
                deviceTypeRow.setSeverityData(severityList);
            }
            response.setType(MessageStringConstants.SUCCESS);
            response.setRemarks(MessageStringConstants.DATA_FETCHED);
            response.setData(responseDataList);
            return response;
        } catch (Exception ex) {
            response.setData(null);
            response.setType(MessageStringConstants.FAILED);
            response.setRemarks(ex.getMessage());
            return response;
        }
    }

    public ResponseModel deleteStaticDashboard(String dashboardId) {

        ResponseModel responseModel = new ResponseModel();
        try {
            Optional<StaticDashboard> staticDashboardObj = staticDashboardRepo.findById(Integer.parseInt(dashboardId));
            if (staticDashboardObj.isPresent()) {
                staticDashboardRepo.deleteById(Integer.parseInt(dashboardId));
                responseModel.setType("SUCCESS");
                responseModel.setRemarks("THE DASHBOARD HAS BEEN SUCCESSFULLY DELETED!!");
                List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                ResponseInfoModel responseInfoModel = new ResponseInfoModel(staticDashboardObj.get().getDashboardId(), staticDashboardObj.get());
                responseInfoModelList.add(responseInfoModel);
                responseModel.setData(responseInfoModelList);
            } else {
                responseModel.setType("ERROR");
                responseModel.setRemarks("PLEASE ENTER CORRECT DASHBOARD ID!!");
                responseModel.setData(null);
            }
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public ResponseSeverityCount getSeverityCount() {

        ResponseSeverityCount responseSeverityCount = new ResponseSeverityCount();
        responseSeverityCount.setNodeCount((int) alarmSeverityEnumRepo.count());
        List<Object[]> result = neAlarmsRepo.countBySeverity();
        Map<String, Integer> severityMap = new HashMap<>();
        try {
            for (Object[] row : result) {
                Short severity = (Short) row[0];
                Optional<AlarmSeverityEnum> alarmSeverityEnum = alarmSeverityEnumRepo.findById(Integer.valueOf(severity));
                int count = ((Number) row[1]).intValue();
                severityMap.put(alarmSeverityEnum.get().getDescription().toLowerCase(), count);
            }
            responseSeverityCount.setType("SUCCESS");
            responseSeverityCount.setRemarks("THE DASHBOARD HAS BEEN SUCCESSFULLY DELETED!!");
            responseSeverityCount.setSeverityCounts(severityMap);
        } catch (Exception ex) {
            responseSeverityCount.setType("ERROR");
            responseSeverityCount.setRemarks(ex.getMessage());
            responseSeverityCount.setSeverityCounts(null);
        }
        return responseSeverityCount;
    }

    private String calculateDeviceStatusByAlarmCount(Long deviceCount, Long alarmCount, Long problematicDevices) {

        if (alarmCount == 0) {
            return MessageStringConstants.UP;
        } else if (alarmCount.equals(problematicDevices)) {
            return MessageStringConstants.DOWN;
        }
        return MessageStringConstants.MODERATE;
    }

    public FetchingTemplateModel<?> getInfrastructureSnapshot() {

        var response = new FetchingTemplateModel<InfrastructureSnapshot>();
        try {
            var dbRes = neAlarmsRepo.getAlarmStatusByDeviceType();
            var dataList = new ArrayList<InfrastructureSnapshot>();
            for (var row : dbRes) {
                var deviceType = row.getFirst().toString();
                var deviceCount = (Long) row.get(1);
                var alarmCount = (Long) row.get(2);
                var problematicDevices = (Long) row.get(2);
                var status = calculateDeviceStatusByAlarmCount(deviceCount, alarmCount, problematicDevices);
                dataList.add(new InfrastructureSnapshot(deviceType, alarmCount, deviceCount, status, problematicDevices));
            }
            response.setType(MessageStringConstants.SUCCESS);
            response.setRemarks(MessageStringConstants.DATA_FETCHED);
            response.setData(dataList);
            response.setTotal(String.valueOf(dataList.size()));
        } catch (Exception ex) {
            response.setType(MessageStringConstants.FAILED);
            response.setRemarks(ex.getMessage());
            response.setData(null);
        }
        return response;
    }

    public Map<String, Object> getDeviceTimeline() {

        Map<String, Object> deviceTimelineMap = new HashMap<>();
        try {
            List<NmsAlarms> nmsAlarmsList = neAlarmsRepo.deviceAlarmTimeline();
            List<DeviceTimelineInfoModel> deviceTimelineInfoModelList = new ArrayList<>();
            for (NmsAlarms nmsAlarms : nmsAlarmsList) {
                DeviceTimelineInfoModel deviceTimelineInfoModel = new DeviceTimelineInfoModel();
                deviceTimelineInfoModel.setReceivingDateTime(nmsAlarms.getReceivingDateTime().toString());
                deviceTimelineInfoModel.setDeviceName(Global.neKey_nmsNeDetail_map.get(nmsAlarms.getNekey()).getNeDesc());
                deviceTimelineInfoModel.setHealthStatus(Global.neKey_nmsNeDetail_map.get(nmsAlarms.getNekey()).getNeStatus().toString());
                deviceTimelineInfoModel.setHealthStatusStr(Global.id_deviceStatusMap.get(Global.neKey_nmsNeDetail_map.get(nmsAlarms.getNekey()).toString()).getDescription());
                deviceTimelineInfoModel.setDeviceType(nmsAlarms.getNeType().getNeType().toString());
                deviceTimelineInfoModel.setDeviceStr(nmsAlarms.getNeType().getNeDesc());
                deviceTimelineInfoModel.setDeviceDesc(nmsAlarms.getAlarmDesc());
                deviceTimelineInfoModelList.add(deviceTimelineInfoModel);
            }
            deviceTimelineMap.put(MessageStringConstants.DATA, deviceTimelineInfoModelList);
            deviceTimelineMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            deviceTimelineMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return deviceTimelineMap;
        } catch (Exception ex) {
            deviceTimelineMap.put(MessageStringConstants.DATA, null);
            deviceTimelineMap.put(MessageStringConstants.TYPE, MessageStringConstants.FAILED);
            deviceTimelineMap.put(MessageStringConstants.REMARK, ex);
            return deviceTimelineMap;
        }
    }

    public Map<String, Object> getDeviceHealthOverview() {

        Map<String, Object> returnMap = new HashMap<>();
        try {
            List<Object[]> typeStatusCountList = neDetailRepo.countByTypeAndItsStatus();
            List<DeviceSidebarHorizontalResponseModel> deviceSidebarHorizontalResponseModelList = new ArrayList<>();
            for (Map.Entry<String, NmsNeTypes> entry : Global.neType_NmsNeType_map.entrySet()) {
                List<DeviceSidebarPieModel> deviceSidebarPieModelList = new ArrayList<>();
                DeviceSidebarHorizontalResponseModel deviceSidebarHorizontalResponseModel = new DeviceSidebarHorizontalResponseModel();
                deviceSidebarHorizontalResponseModel.setDeviceTypeStr(entry.getValue().getNeDesc());
                deviceSidebarHorizontalResponseModel.setDeviceType(entry.getValue().getNeType().toString());
                Map<String, Object> statusMap = new HashMap<>();
                for (String mapKey : Global.id_deviceStatusMap.keySet()) {
                    statusMap.put(mapKey, new DeviceSidebarPieModel(Global.id_deviceStatusMap.get(mapKey).getDescription(), "0"));
                }
                logger.info("STATUS MAP : " + statusMap);
                for (Object[] statusCount : typeStatusCountList) {
                    logger.info("STATUS COUNT : " + statusCount[0]);
                    logger.info("STATUS DEVICE TYPE : " + entry.getValue().getNeType());
                    String status = statusCount[1].toString();
                    if (entry.getValue().getNeType() == statusCount[0]) {
                        if (statusMap.containsKey(statusCount[1].toString())) {
                            DeviceSidebarPieModel model = (DeviceSidebarPieModel) statusMap.get(status);
                            model.setStatus(Global.id_deviceStatusMap.get(status).getDescription());
                            model.setCount(statusCount[2].toString());
                        }
                    }
                }
                for (String mapKey : Global.id_deviceStatusMap.keySet()) {
                    deviceSidebarPieModelList.add((DeviceSidebarPieModel) statusMap.get(mapKey));
                }
                deviceSidebarHorizontalResponseModel.setData(deviceSidebarPieModelList);
                deviceSidebarHorizontalResponseModelList.add(deviceSidebarHorizontalResponseModel);
            }
            returnMap.put(MessageStringConstants.DATA, deviceSidebarHorizontalResponseModelList);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return returnMap;
        } catch (Exception ex) {
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex.getMessage());
            return returnMap;
        }
    }

    public Map<String, Object> getDeviceAvailability() {

        Map<String, Object> returnMap = new HashMap<>();
        try {
            List<NmsNeDetail> nmsNeDetailList = neDetailRepo.findAll();
            List<DeviceAvailabilityModel> deviceAvailabilityModelList = nmsNeDetailList.parallelStream()
                    .map(nmsNeDetail -> {
                        DeviceAvailabilityModel deviceAvailabilityModel = new DeviceAvailabilityModel();
                        deviceAvailabilityModel.setDeviceIp(nmsNeDetail.getNeIp());
                        deviceAvailabilityModel.setDevice(nmsNeDetail.getNeDesc());
                        deviceAvailabilityModel.setDeviceType(nmsNeDetail.getNeType().getNeDesc());
                        deviceAvailabilityModel.setDeviceAvailability(calculateAvailabilityPercentage(nmsNeDetail.getNekey()));
                        return deviceAvailabilityModel;
                    })
                    .sorted((a, b) -> Double.compare(Double.parseDouble(b.getDeviceAvailability()), Double.parseDouble(a.getDeviceAvailability())))
                    .collect(Collectors.toList());
            returnMap.put(MessageStringConstants.DATA, deviceAvailabilityModelList);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
        } catch (Exception ex) {
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return returnMap;
    }

    private String calculateAvailabilityPercentage(String neKey) {

        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusDays(7);
        Date startDate = convertToDate(startTime);
        Date endDate = convertToDate(endTime);
        List<NmsAlarms> alarms = neAlarmsRepo.findByNekeyAndReceivingDateTimeBetween(neKey, startDate, endDate);
        if (alarms.isEmpty()) {
            return "100.00";
        }
        long totalDuration = Duration.between(startTime, endTime).getSeconds();
        long downTimeDuration = 0;
        for (NmsAlarms alarm : alarms) {
            LocalDateTime downTime = convertToLocalDateTime(alarm.getReceivingDateTime());
            LocalDateTime upTime = alarm.getClearingDateTime() != null ? convertToLocalDateTime(alarm.getClearingDateTime()) : endTime;
            if (downTime.isBefore(endTime) && (upTime.isAfter(startTime) || upTime.isEqual(startTime))) {
                downTimeDuration += Math.min(
                        Duration.between(downTime, endTime).getSeconds(),
                        Duration.between(startTime, upTime).getSeconds()
                );
            }
        }
        long availableDuration = totalDuration - downTimeDuration;
        double availabilityPercentage = (double) availableDuration / totalDuration * 100;
        if (availabilityPercentage < 0) {
            availabilityPercentage = 0.0;
        }
        return String.format("%.2f", availabilityPercentage);
    }

    private LocalDateTime convertToLocalDateTime(Date date) {

        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    private Date convertToDate(LocalDateTime dateTime) {

        return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    public Map<String, Object> getInterfaceByUtilization() {

        Map<String, Object> returnMap = new HashMap<>();
        try {
            List<NmsNeDeviceInterfaceDetail> nmsNeDeviceInterfaceDetailList = nmsNeDeviceInterfaceDetailRepo.findAll();
            List<UtilizationInfoModel> utilizationInfoModelList = new ArrayList<>();
            for (NmsNeDeviceInterfaceDetail nmsNeDeviceInterfaceDetail : nmsNeDeviceInterfaceDetailList) {
                UtilizationInfoModel utilizationInfoModel = new UtilizationInfoModel();
                utilizationInfoModel.setDevice(Global.neKey_nmsNeDetail_map.get(nmsNeDeviceInterfaceDetail.getNmsNeDeviceInterfaceDetailPK().getNekey()).getNeDesc());
                utilizationInfoModel.setDeviceType(Global.neKey_nmsNeDetail_map.get(nmsNeDeviceInterfaceDetail.getNmsNeDeviceInterfaceDetailPK().getNekey()).getNeType().getNeDesc());
                utilizationInfoModel.setDeviceIp(Global.neKey_nmsNeDetail_map.get(nmsNeDeviceInterfaceDetail.getNmsNeDeviceInterfaceDetailPK().getNekey()).getNeIp());
                utilizationInfoModel.setDeviceHealth(Global.id_deviceStatusMap.get(nmsNeDeviceInterfaceDetail.getStatus().toString()).getDescription());
                utilizationInfoModel.setReceivedData(nmsNeDeviceInterfaceDetail.getRx());
                utilizationInfoModel.setTransmittedData(nmsNeDeviceInterfaceDetail.getTx());
                utilizationInfoModelList.add(utilizationInfoModel);
            }
            returnMap.put(MessageStringConstants.DATA, utilizationInfoModelList);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return returnMap;
        } catch (Exception ex) {
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex.getMessage());
            return returnMap;
        }
    }

    public Map<String, Object> getProcessTimeline() {

        Map<String, Object> deviceTimelineMap = new HashMap<>();
        try {
            List<NmsAlarms> nmsAlarmsList = neAlarmsRepo.processAlarmTimeline();
            List<ProcessTimelineInfoModel> processTimelineInfoModelList = new ArrayList<>();
            for (NmsAlarms nmsAlarms : nmsAlarmsList) {
                ProcessTimelineInfoModel processTimelineInfoModel = new ProcessTimelineInfoModel();
                processTimelineInfoModel.setReceivingDateTime(nmsAlarms.getReceivingDateTime().toString());
                processTimelineInfoModel.setSeverity(nmsAlarms.getSeverity().toString());
                processTimelineInfoModel.setDescription(Global.id_alarmSeverityMap.get(nmsAlarms.getSeverity().toString()).getDescription());
                processTimelineInfoModel.setProcessName("NA");
                processTimelineInfoModel.setDeviceType(nmsAlarms.getNeType().getNeType().toString());
                processTimelineInfoModel.setDeviceStr(nmsAlarms.getNeType().getNeDesc());
                processTimelineInfoModel.setDeviceName(Global.neKey_nmsNeDetail_map.get(nmsAlarms.getNekey()).getNeDesc());
                processTimelineInfoModel.setProcessDesc(nmsAlarms.getAlarmDesc());
                processTimelineInfoModelList.add(processTimelineInfoModel);
            }
            deviceTimelineMap.put(MessageStringConstants.DATA, processTimelineInfoModelList);
            deviceTimelineMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            deviceTimelineMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return deviceTimelineMap;
        } catch (Exception ex) {
            deviceTimelineMap.put(MessageStringConstants.DATA, null);
            deviceTimelineMap.put(MessageStringConstants.TYPE, MessageStringConstants.FAILED);
            deviceTimelineMap.put(MessageStringConstants.REMARK, ex);
            return deviceTimelineMap;
        }
    }

    public Map<String, Object> getTreeTableData() {

        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> deviceHealthOverviewMap = getDeviceHealthOverview();
            List<DeviceSidebarHorizontalResponseModel> allDeviceHealthList = (List<DeviceSidebarHorizontalResponseModel>) deviceHealthOverviewMap.get(MessageStringConstants.DATA);
            List<TreeTableResponseModel> treeTableResponseModelList = new ArrayList<>();
            for (DeviceSidebarHorizontalResponseModel deviceType : allDeviceHealthList) {
                int totalCount = neDetailRepo.getTotalDeviceByDeviceType(Short.parseShort(deviceType.getDeviceType()));
                List<DeviceSidebarPieModel> eachDeviceHealthList = (List<DeviceSidebarPieModel>) deviceType.getData();
                List<TreeChildrenResponseModel> treeChildrenResponseModelList = new ArrayList<>();
                for (DeviceSidebarPieModel deviceStatus : eachDeviceHealthList) {
                    short healthStatus = getStatusKey(deviceStatus.getStatus());
                    List<NmsNeDetail> deviceListByStatusAndType = neDetailRepo.getDeviceListByStatusAndType(Short.parseShort(deviceType.getDeviceType()), healthStatus);
                    List<TreeChildInfoModel> treeChildInfoModelList = new ArrayList<>();
                    for (NmsNeDetail nmsNeDetail : deviceListByStatusAndType) {
                        TreeChildInfoModel treeChildInfoModel = new TreeChildInfoModel();
                        treeChildInfoModel.setIsSubChild("true");
                        treeChildInfoModel.setKey(nmsNeDetail.getNekey());
                        treeChildInfoModel.setName(nmsNeDetail.getNeDesc());
                        treeChildInfoModelList.add(treeChildInfoModel);
                    }
                    TreeChildrenResponseModel treeChildrenResponseModel = new TreeChildrenResponseModel();
                    treeChildrenResponseModel.setKey(String.valueOf(healthStatus));
                    treeChildrenResponseModel.setName(deviceStatus.getStatus());
                    treeChildrenResponseModel.setValue(deviceStatus.getCount());
                    treeChildrenResponseModel.setIsChild("true");
                    treeChildrenResponseModel.setChildren(treeChildInfoModelList);
                    treeChildrenResponseModelList.add(treeChildrenResponseModel);
                }
                TreeTableResponseModel treeTableResponseModel = new TreeTableResponseModel();
                treeTableResponseModel.setKey(deviceType.getDeviceType());
                treeTableResponseModel.setName(deviceType.getDeviceTypeStr());
                treeTableResponseModel.setValue(String.valueOf(totalCount));
                treeTableResponseModel.setChildren(treeChildrenResponseModelList);
                treeTableResponseModelList.add(treeTableResponseModel);
            }

            response.put(MessageStringConstants.DATA, treeTableResponseModelList);
            response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            response.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return response;
        } catch (Exception ex) {
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.TYPE, MessageStringConstants.FAILED);
            response.put(MessageStringConstants.REMARK, ex);
            return response;
        }
    }

    private short getStatusKey(String statusString) {

        for (Map.Entry<String, DeviceStatusEnum> entry : Global.id_deviceStatusMap.entrySet()) {
            if (entry.getValue().getDescription().equalsIgnoreCase(statusString)) {
                return Short.parseShort(entry.getKey());
            }
        }
        return 0;
    }

    public Map<String, Object> getDeviceSummaryCountView() {

        Map<String, Object> returnMap = new HashMap<>();
        try {
            List<DeviceSummaryCountResponse> deviceSummaryCountResponseArrayList = new ArrayList<>();
            Map<String, List<DeviceInfoModel>> statusMap = new HashMap<>();
            for (String mapKey : Global.id_deviceStatusMap.keySet()) {
                statusMap.put(Global.id_deviceStatusMap.get(mapKey).getDescription(), new ArrayList<>());
            }
            List<NmsNeDetail> nmsNeDetailList = neDetailRepo.findAll();
            for (NmsNeDetail nmsNeDetail : nmsNeDetailList) {
                DeviceInfoModel deviceInfoModel = new DeviceInfoModel();
                deviceInfoModel.setId(nmsNeDetail.getNekey());
                deviceInfoModel.setNeName(nmsNeDetail.getNeDesc());
                deviceInfoModel.setNeIp(nmsNeDetail.getNeIp());
                deviceInfoModel.setNeType(nmsNeDetail.getNeType().getNeType().toString());
                deviceInfoModel.setNeTypeStr(nmsNeDetail.getNeType().getNeDesc());
                deviceInfoModel.setNeStatus(nmsNeDetail.getNeStatus().toString());
                deviceInfoModel.setNeStatusStr(Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()).getDescription());
                if (statusMap.containsKey(Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()).getDescription())) {
                    List<DeviceInfoModel> mapValue = statusMap.get(Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()).getDescription());
                    mapValue.add(deviceInfoModel);
                }
            }
            for (Map.Entry<String, List<DeviceInfoModel>> entry : statusMap.entrySet()) {
                DeviceSummaryCountResponse deviceSummaryCountResponse = new DeviceSummaryCountResponse();
                deviceSummaryCountResponse.setName(entry.getKey());
                deviceSummaryCountResponse.setStatusData(entry.getValue());
                deviceSummaryCountResponse.setValue(String.valueOf(entry.getValue().size()));
                deviceSummaryCountResponseArrayList.add(deviceSummaryCountResponse);
            }
            returnMap.put(MessageStringConstants.DATA, deviceSummaryCountResponseArrayList);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return returnMap;
        } catch (Exception ex) {
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            returnMap.put(MessageStringConstants.REMARK, ex.getMessage());
            return returnMap;
        }
    }

    public GenericResponse<?> getStaticGeomapMarkerData() {

        var res = new GenericResponse<List<GeoMapDataInfoModel>>();
        List<TopologyDetails> topologyDetailsList = topologyDetailsRepo.findAllCriticalNode();
        List<GeoMapDataInfoModel> geoMapDataInfoModelList = new ArrayList<>();
        for (TopologyDetails topologyDetails : topologyDetailsList) {
            GeoMapDataInfoModel geoMapDataInfoModel = new GeoMapDataInfoModel();
            geoMapDataInfoModel.setId(topologyDetails.getNodeId().toString());
            geoMapDataInfoModel.setNodeName(topologyDetails.getNodeName());
            geoMapDataInfoModel.setLongitude(topologyDetails.getLongitude());
            geoMapDataInfoModel.setLatitude(topologyDetails.getLat());
            geoMapDataInfoModelList.add(geoMapDataInfoModel);
        }
        res.setData(geoMapDataInfoModelList);
        res.setType(MessageStringConstants.SUCCESS);
        res.setRemarks(MessageStringConstants.SENT);
        return res;
    }

}

