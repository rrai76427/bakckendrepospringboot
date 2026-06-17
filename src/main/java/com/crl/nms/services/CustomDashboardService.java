package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.utility.AppConstant;
import com.crl.nms.utility.CustomDashboardConstant;
import com.crl.nms.vo.LineChartVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import java.text.DateFormat;
import java.sql.Timestamp;
import java.util.stream.Collectors;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;


/**
 *
 * @author Sneha Prajapati
 */
@Service
@Transactional
@RequiredArgsConstructor
public class CustomDashboardService {

    private final ObjectMapper objectMapper;

    @Autowired
    CustomDashboardRepo customDashboardRepo;

    @Autowired
    WidgetConfigRepo widgetConfigRepo;

    @Autowired
    NmsNeDetailRepo neDetailRepo;

    @Autowired
    NmsDurationConfigRepo nmsDurationConfigRepo;

    @Autowired
    NmsRefreshConfigRepo nmsRefreshConfigRepo;

    @Autowired
    WidgetMetaDataRepo widgetMetaDataRepo;

    @Autowired
    CustomDashboardQueryRepo customNmsNeCpuRepo;

    @Autowired
    ComputationalSubjectConfigRepo computationalSubjectConfigRepo;

    @Autowired
    ParameterConfigRepo parameterConfigRepo;

    @Autowired
    DeviceDashboardService deviceDashboardService;

    private static final Logger logger = LoggerFactory.getLogger(CustomDashboardService.class);

    public void initializeCustomDashboard() {

        if (customDashboardRepo.findById(1).isEmpty()) {
            CustomDashboard customDashboard = new CustomDashboard();
            customDashboard.setDashboardId(1);
            customDashboard.setDashboardName("Network Device Summary");
            customDashboard.setUserName("Admin");
            customDashboard.setDefaultFlag(1);
            customDashboard.setWidgetSize(0);
            customDashboardRepo.save(customDashboard);
        }
    }

    public ResponseModel createCustomDashboard(WidgetConfigModel widgetConfigModel) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<CustomDashboard> customDashboardList = customDashboardRepo.findAll();
            for (CustomDashboard customDashboardObj : customDashboardList) {
                if (customDashboardObj.getDashboardName().equalsIgnoreCase(widgetConfigModel.getDashboardName())) {
                    responseModel.setType("ERROR");
                    responseModel.setRemarks("DASHBOARD TITLE IS ALREADY USED. PLEASE PROVIDE THE DIFFERENT TITLE!!");
                    responseModel.setData(null);
                    return responseModel;
                }
            }
            CustomDashboard customDashboard = new CustomDashboard();
            customDashboard.setDashboardName(widgetConfigModel.getDashboardName());
            customDashboard.setUserName(widgetConfigModel.getUserName());
            customDashboard.setDescription(widgetConfigModel.getDashboardDescription());
            Integer dashboardId = maxDashboardId();
            customDashboard.setDashboardId(dashboardId);
            customDashboard.setWidgetSize(0);
            customDashboard.setDefaultFlag(0);
            customDashboardRepo.save(customDashboard);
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

        List<CustomDashboard> customDashboardList = customDashboardRepo.findAll();
        int returnData = 0;
        for (CustomDashboard customDashboard : customDashboardList) {
            if (customDashboard.getDashboardId() > returnData) {
                returnData = customDashboard.getDashboardId();
            }
        }
        returnData++;
        return returnData;
    }

    public ResponseModel updateCustomDashboard(WidgetConfigModel widgetConfigModel) {

        ResponseModel responseModel = new ResponseModel();
        try {
            if(widgetConfigModel.getDashboardId() == null || widgetConfigModel.getDashboardId().isEmpty()){
                responseModel.setType("ERROR");
                responseModel.setRemarks("PLEASE PROVIDE THE DASHBOARD ID!!");
                responseModel.setData(null);
                return responseModel;
            }
            Optional<CustomDashboard> customDashboard = customDashboardRepo.findById(Integer.parseInt(widgetConfigModel.getDashboardId()));
            if (customDashboard.isPresent()) {
                if(widgetConfigModel.getDashboardName() != null && !widgetConfigModel.getDashboardName().isEmpty()){
                    customDashboard.get().setDashboardName(widgetConfigModel.getDashboardName());
                }
                if(widgetConfigModel.getDefaultFlag() != null && !widgetConfigModel.getDefaultFlag().isEmpty()){
                    customDashboard.get().setDefaultFlag(Integer.parseInt(widgetConfigModel.getDefaultFlag()));
                }
                if(widgetConfigModel.getDashboardDescription() != null && !widgetConfigModel.getDashboardDescription().isEmpty()){
                    customDashboard.get().setDescription(widgetConfigModel.getDashboardDescription());
                }
                if (widgetConfigModel.getUserName() != null && !widgetConfigModel.getUserName().isEmpty()) {
                    customDashboard.get().setUserName(widgetConfigModel.getUserName());
                }
                List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                if(widgetConfigModel.getDashboardData() != null){
                    List<WidgetInfoModel> widgetList = widgetConfigModel.getDashboardData();
                    customDashboard.get().setWidgetSize(widgetList.size());
                    customDashboard.get().setDashboardData(objectMapper.readTree(objectMapper.writeValueAsString(widgetConfigModel.getDashboardData())));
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
                customDashboardRepo.save(customDashboard.get());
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

    public ResponseModel getOnGoWidgetData(WidgetInfoModel message) throws NullPointerException, ClassCastException {

        ResponseModel responseModel = new ResponseModel();
        try{
            Object widgetData = handleWidgetJSON(message);
            Widget widgetObj = new Widget();
            widgetObj.setWidgetData(new WidgetReturnResultModel(widgetData));
            widgetObj.setWidgetConfigId(message.getWidgetConfigId());
            widgetObj.setWidgetId(message.getWidgetId());
            widgetObj.setWidgetTitle(message.getWidgetTitle());
            widgetObj.setParameterId(message.getParameterId());
            widgetObj.setComputationalSubjectId(message.getComputationalSubjectId());
            widgetObj.setNeType(message.getNeType());
            widgetObj.setNeKey(message.getNeKey());
            if(message.getWidgetId().equals(CustomDashboardConstant.TABLE.toString())){
                widgetObj.setLimit(message.getLimit());
                widgetObj.setOffset(message.getOffset());
            }
            widgetObj.setX(message.getX());
            widgetObj.setY(message.getY());
            widgetObj.setW(message.getW());
            widgetObj.setH(message.getH());
            widgetObj.setRefreshRate(message.getRefreshRate());
            if(message.getDurationId() != null){
                if(message.getDurationId().equals("-1")){
                    widgetObj.setFromDate(message.getFromDate());
                    widgetObj.setToDate(message.getToDate());
                } else {
                    widgetObj.setDurationId(message.getDurationId());
                }
            }
            List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
            ResponseInfoModel responseInfoModel = new ResponseInfoModel();
            responseInfoModel.setValue(widgetObj);
            responseInfoModel.setId("-1");
            responseInfoModelList.add(responseInfoModel);
            responseModel.setData(responseInfoModelList);
            responseModel.setType("SUCCESS");
            responseModel.setRemarks("THE WIDGET DATA IS SUCCESSFULLY LOADED!!");
            return responseModel;
        } catch(Exception ex){
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    private Object handleWidgetJSON(WidgetInfoModel widget) throws NullPointerException, ClassCastException {

        return switch (Integer.parseInt(widget.getWidgetConfigId())) {
            case 1 -> handleTableJSON(widget);
            case 2 -> handleLineJSON(widget);
            case 3 -> handleCountCard(widget);
            case 4 -> handleBarJSON(widget);
            case 5 -> handleClockJSON(widget);
            case 7 -> handleScatterJSON(widget);
            case 8 -> handleGaugeJSON(widget);
            case 12 -> handleTop10JSON(widget);
            case 16 -> handleSummaryTable(widget);
            default -> null;
        };
    }

    private static String getCurrentDateTime() {

        DateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date currentDate = new Date();
        return formatter.format(currentDate);
    }

    private Date calculateStartDate(WidgetInfoModel widget) {

        Date startDate = null;
        Calendar today = Calendar.getInstance();
        today.setTime(new Date());
        String duration = Global.duration_map.get(widget.getDurationId());
        switch (duration) {
            case "Last 2 days" -> {
                Calendar dayBeforeYesterday = Calendar.getInstance();
                dayBeforeYesterday.setTime(today.getTime());
                dayBeforeYesterday.add(Calendar.DAY_OF_YEAR, -2);
                dayBeforeYesterday.set(Calendar.HOUR_OF_DAY, 0);
                dayBeforeYesterday.set(Calendar.MINUTE, 0);
                dayBeforeYesterday.set(Calendar.SECOND, 0);
                dayBeforeYesterday.set(Calendar.MILLISECOND, 0);
                startDate = dayBeforeYesterday.getTime();
            }
            case "Last 7 days" -> {
                Calendar dayBeforeYesterday = Calendar.getInstance();
                dayBeforeYesterday.setTime(today.getTime());
                dayBeforeYesterday.add(Calendar.DAY_OF_YEAR, -7);
                dayBeforeYesterday.set(Calendar.HOUR_OF_DAY, 0);
                dayBeforeYesterday.set(Calendar.MINUTE, 0);
                dayBeforeYesterday.set(Calendar.SECOND, 0);
                dayBeforeYesterday.set(Calendar.MILLISECOND, 0);
                startDate = dayBeforeYesterday.getTime();
            }
            case "Last 30 days" -> {
                Calendar dayBeforeYesterday = Calendar.getInstance();
                dayBeforeYesterday.setTime(today.getTime());
                dayBeforeYesterday.add(Calendar.DAY_OF_YEAR, -30);
                dayBeforeYesterday.set(Calendar.HOUR_OF_DAY, 0);
                dayBeforeYesterday.set(Calendar.MINUTE, 0);
                dayBeforeYesterday.set(Calendar.SECOND, 0);
                dayBeforeYesterday.set(Calendar.MILLISECOND, 0);
                startDate = dayBeforeYesterday.getTime();
            }
            case "Last 3 months" -> {
                Calendar threeMonthsBack = Calendar.getInstance();
                threeMonthsBack.setTime(today.getTime());
                threeMonthsBack.add(Calendar.MONTH, -3);
                threeMonthsBack.set(Calendar.HOUR_OF_DAY, 0);
                threeMonthsBack.set(Calendar.MINUTE, 0);
                threeMonthsBack.set(Calendar.SECOND, 0);
                threeMonthsBack.set(Calendar.MILLISECOND, 0);
                startDate = threeMonthsBack.getTime();
            }
            case "Last 6 months" -> {
                Calendar threeMonthsBack = Calendar.getInstance();
                threeMonthsBack.setTime(today.getTime());
                threeMonthsBack.add(Calendar.MONTH, -6);
                threeMonthsBack.set(Calendar.HOUR_OF_DAY, 0);
                threeMonthsBack.set(Calendar.MINUTE, 0);
                threeMonthsBack.set(Calendar.SECOND, 0);
                threeMonthsBack.set(Calendar.MILLISECOND, 0);
                startDate = threeMonthsBack.getTime();
            }
            case "Last 1 year" -> {
                Calendar threeMonthsBack = Calendar.getInstance();
                threeMonthsBack.setTime(today.getTime());
                threeMonthsBack.add(Calendar.YEAR, -1);
                threeMonthsBack.set(Calendar.HOUR_OF_DAY, 0);
                threeMonthsBack.set(Calendar.MINUTE, 0);
                threeMonthsBack.set(Calendar.SECOND, 0);
                threeMonthsBack.set(Calendar.MILLISECOND, 0);
                startDate = threeMonthsBack.getTime();
            }
            case "Last 2 years" -> {
                Calendar threeMonthsBack = Calendar.getInstance();
                threeMonthsBack.setTime(today.getTime());
                threeMonthsBack.add(Calendar.YEAR, -2);
                threeMonthsBack.set(Calendar.HOUR_OF_DAY, 0);
                threeMonthsBack.set(Calendar.MINUTE, 0);
                threeMonthsBack.set(Calendar.SECOND, 0);
                threeMonthsBack.set(Calendar.MILLISECOND, 0);
                startDate = threeMonthsBack.getTime();
            }
        }
        return startDate;
    }

    private Object handleTableJSON(WidgetInfoModel widget) {

        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            String fromDate;
            String toDate;
            if (widget.getDurationId().equals("-1")) {
                fromDate = widget.getFromDate();
                toDate = widget.getToDate();
            } else {
                fromDate = formatter.format(calculateStartDate(widget));
                toDate = getCurrentDateTime();
            }
            Optional<ComputationalSubjectConfig> computationalSubjectConfig = computationalSubjectConfigRepo.findById(Integer.parseInt(widget.getComputationalSubjectId()));
            if (computationalSubjectConfig.isEmpty()) {
                return null;
            }
            List<String> neTypeConfigList = objectMapper.readValue(computationalSubjectConfig.get().getNeTypeList().traverse(), new TypeReference<>() {
            });
            HashSet<String> neTypeConfigSet = new HashSet<>(neTypeConfigList);
            for (String neTypeTest : widget.getNeType()) {
                if (!neTypeConfigSet.contains(neTypeTest)) {
                    return null;
                }
            }
            List<Map<String, Object>> dynamicObjectRow = new ArrayList<>();
            Map<String, List<String>> neKeyMap = new HashMap<>();
            for (String neType : widget.getNeType()) {
                List<String> neTypeKeys = Global.neType_neKey_map.get(neType);
                if (neTypeKeys != null) {
                    List<String> userNeKeys = new ArrayList<>();
                    for (String neKey : widget.getNeKey()) {
                        if (neTypeKeys.contains(neKey)) {
                            userNeKeys.add(neKey);
                        }
                    }
                    neKeyMap.put(neType, userNeKeys);
                }
            }
            List<TableColumnModel> columnModelList = null;
            for (String neType : widget.getNeType()) {
                List<String> neKeyQueryList = neKeyMap.get(neType);
                if (neKeyQueryList == null || neKeyQueryList.isEmpty()) {
                    return null;
                }
                WidgetMetaDataPK widgetMetaDataPK = new WidgetMetaDataPK(Integer.parseInt(neType), Integer.parseInt(widget.getWidgetConfigId()), Integer.parseInt(widget.getComputationalSubjectId()));
                Optional<WidgetMetaData> widgetMetaData = widgetMetaDataRepo.findById(widgetMetaDataPK);
                if (widgetMetaData.isPresent()) {
                    List<String> columnList = objectMapper.readValue(widgetMetaData.get().getReturnColumns().traverse(), new TypeReference<>() {
                    });
                    columnModelList = columnList.stream().map(columnName -> new TableColumnModel(columnName, columnName)).collect(Collectors.toList());
                    StringJoiner neKeyListJoiner = new StringJoiner(",", "(", ")");
                    neKeyQueryList.forEach(neKey -> neKeyListJoiner.add("'" + neKey + "'"));
                    String sqlQuery = buildSqlQueryForTable(widgetMetaData.get().getWidgetMetaDataPK().getComputationalSubjectId(), columnList, neKeyListJoiner.toString(), widget.getLimit(), widget.getOffset(), fromDate, toDate);
                    List<Object[]> resultList = customNmsNeCpuRepo.findDynamicTable(sqlQuery);
                    for (Object[] result : resultList) {
                        Map<String, Object> dynamicObject = new HashMap<>();
                        for (int i = 0; i < columnList.size(); i++) {
                            String columnName = columnList.get(i);
                            Object columnValue;
                            if (columnName.equals("updatetime") || columnName.equals("updated_on")) {
                                columnValue = formatter.format(((Timestamp) result[i]));
                            } else {
                                columnValue = result[i];
                            }
                            dynamicObject.put(columnName, columnValue);
                        }
                        dynamicObjectRow.add(dynamicObject);
                    }
                }
            }
            return new CustomDashboardTableModel(columnModelList, dynamicObjectRow);
        } catch (Exception e) {
            ResponseModel responseModel = new ResponseModel();
            responseModel.setType("ERROR");
            responseModel.setRemarks(e.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    private String buildSqlQueryForTable(int computationalSubjectId, List<String> columnList, String neKeyListJoiner, String limit, String offset, String fromDate, String toDate) {

        String tableName;
        String timeColumn;
        if (computationalSubjectId == CustomDashboardConstant.CPU) {
            tableName = "nms_ne_cpu";
            timeColumn = "updatetime";
        } else if (computationalSubjectId == CustomDashboardConstant.RAM) {
            tableName = "nms_ne_ram";
            timeColumn = "updatetime";
        } else if (computationalSubjectId == CustomDashboardConstant.ADMINSTATUS) {
            tableName = "nms_snmp_ifadminstatus";
            timeColumn = "updated_on";
        } else if (computationalSubjectId == CustomDashboardConstant.INERRORPACKETS) {
            tableName = "nms_snmp_iferrors";
            timeColumn = "updated_on";
        } else if (computationalSubjectId == CustomDashboardConstant.INUNICASTPACKETS) {
            tableName = "nms_snmp_ifinucastpkts";
            timeColumn = "updated_on";
        } else if (computationalSubjectId == CustomDashboardConstant.OPERATIONALSTATUS) {
            tableName = "nms_snmp_ifoper_status";
            timeColumn = "updated_on";
        } else if (computationalSubjectId == CustomDashboardConstant.OUTERRORPACKETS) {
            tableName = "nms_snmp_ifouterrors";
            timeColumn = "updated_on";
        } else if (computationalSubjectId == CustomDashboardConstant.OUTUNICASTPACKETS) {
            tableName = "nms_snmp_ifoutucastpkts";
            timeColumn = "updated_on";
        } else {
            throw new IllegalArgumentException("Invalid computational subject ID: " + computationalSubjectId);
        }
        String whereClause = " WHERE nekey IN " + neKeyListJoiner;
        whereClause += " AND " + timeColumn + " BETWEEN '" + fromDate + "' AND '" + toDate + "'";
        return "SELECT " + String.join(",", columnList) + " FROM " + tableName + whereClause + " ORDER BY " + timeColumn + " DESC LIMIT " + limit + " OFFSET " + offset;
    }

    public Object handleClockJSON(WidgetInfoModel widget) {

        DateFormat formatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        Date currentDate = new Date();
        Map<String, Object> response = new HashMap<>();
        response.put("startTimestamp", formatter.format(currentDate));
        return response;
    }

    private Object handleLineJSON(WidgetInfoModel widget) throws NullPointerException, ClassCastException {

        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try{
            String fromDate;
            String toDate;
            String jsonFormat = null;
            if (widget.getDurationId().equals("-1")) {
                fromDate = widget.getFromDate();
                toDate = widget.getToDate();
            } else {
                fromDate = formatter.format(calculateStartDate(widget));
                toDate = getCurrentDateTime();
            }
            Optional<WidgetConfig> widgetConfig = widgetConfigRepo.findById(Integer.parseInt(widget.getWidgetConfigId()));
            if(widgetConfig.isPresent()){
                jsonFormat = objectMapper.writeValueAsString(widgetConfig.get().getOption());
            }
            Map<String, Object> responseJSON = objectMapper.readValue(jsonFormat, new TypeReference<Map<String,Object>>(){});
            Optional<ComputationalSubjectConfig> computationalSubjectConfig = computationalSubjectConfigRepo.findById(Integer.parseInt(widget.getComputationalSubjectId()));
            if (computationalSubjectConfig.isEmpty()) {
                return null;
            }
            List<String> neTypeConfigList = objectMapper.readValue(computationalSubjectConfig.get().getNeTypeList().traverse(), new TypeReference<>() {
            });
            HashSet<String> neTypeConfigSet = new HashSet<>(neTypeConfigList);
            for (String neTypeTest : widget.getNeType()) {
                if (!neTypeConfigSet.contains(neTypeTest)) {
                    return null;
                }
            }
            LineChartVO lineChartVO = null;
            if(widget.getNeType().get(0).equals(String.valueOf(AppConstant.WORKSTATION)) || widget.getNeType().get(0).equals(String.valueOf(AppConstant.SERVER))){
                DateModel dateModel = new DateModel();
                dateModel.setNekey(widget.getNeKey().get(0));
                dateModel.setFromDate(fromDate);
                dateModel.setToDate(toDate);
                if(widget.getComputationalSubjectId().equals(CustomDashboardConstant.CPU.toString())){
                    lineChartVO = deviceDashboardService.getCPULineChartBetweenDate(dateModel);
                } else if (widget.getComputationalSubjectId().equals(CustomDashboardConstant.RAM.toString())){
                    lineChartVO = deviceDashboardService.getRAMLineChartBetweenDate(dateModel);
                }
            } else if (widget.getNeType().get(0).equals(String.valueOf(AppConstant.SWITCH))) {
                InterfaceChart interfaceChart = new InterfaceChart();
                interfaceChart.setNekey(widget.getNeKey().get(0));
                interfaceChart.setFromDate(fromDate);
                interfaceChart.setToDate(toDate);
                if(widget.getIfIndex() != null){
                    interfaceChart.setIfIndex(widget.getIfIndex());
                } else {
                    interfaceChart.setIfIndex("");
                }
                interfaceChart.setIfTableType(widget.getComputationalSubjectId());
                lineChartVO = deviceDashboardService.getInterfaceChartDetail(interfaceChart);
            }
            if (lineChartVO != null) {
                ((Map<String, Object>)responseJSON.get("xAxis")).put("data", lineChartVO.getTimeListX());
                List<Map<String, Object>> seriesList = (List<Map<String, Object>>)responseJSON.get("series");
                for (Map<String, Object> stringObjectMap : seriesList) {
                    stringObjectMap.put("data", lineChartVO.getDataListY());
                }
                return responseJSON;
            } else {
                return null;
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("type", "ERROR");
            response.put("remarks", e.getMessage());
            response.put("data", null);
            return response;
        }
    }

    private Object handleCountCard(WidgetInfoModel widget) throws NullPointerException, ClassCastException {

        Map<String, Object> returnMap = new HashMap<>();
        try{
            Optional<ComputationalSubjectConfig> computationalSubjectConfig = computationalSubjectConfigRepo.findById(Integer.parseInt(widget.getComputationalSubjectId()));
            if (computationalSubjectConfig.isEmpty()) {
                return null;
            }
            List<String> neTypeConfigList = objectMapper.readValue(computationalSubjectConfig.get().getNeTypeList().traverse(), new TypeReference<>() {
            });
            HashSet<String> neTypeConfigSet = new HashSet<>(neTypeConfigList);
            for (String neTypeTest : widget.getNeType()) {
                if (!neTypeConfigSet.contains(neTypeTest)) {
                    return null;
                }
            }
            for(String neType : widget.getNeType()){
                List<DeviceSidebarHorizontalModel> deviceSidebarHorizontalModelList = cardSummaryByNeType(neType);
                returnMap.put("cards", deviceSidebarHorizontalModelList);
                returnMap.put("title", Global.neType_NmsNeType_map.get(neType).getNeDesc());
            }
            return returnMap;
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("type", "ERROR");
            response.put("remarks", e.getMessage());
            response.put("data", null);
            return response;
        }
    }

    private List<DeviceSidebarHorizontalModel> cardSummaryByNeType(String neType){

        List<DeviceSidebarHorizontalModel> deviceSidebarHorizontalModelList = new ArrayList<>();
        List<Object[]> typeStatusCountList = neDetailRepo.countStatusOfGivenType(Short.parseShort(neType));
        Map<String, Object> statusMap = new HashMap<>();
        for(String mapKey : Global.id_deviceStatusMap.keySet()){
            statusMap.put(mapKey, new DeviceSidebarHorizontalModel(Global.id_deviceStatusMap.get(mapKey).getDescription(), "0", Global.id_deviceStatusMap.get(mapKey).getColor()));
        }
        logger.info("ID -> DEVICE_STATUS map : " + statusMap);
        for(Object[] statusCount : typeStatusCountList) {
            String status = statusCount[1].toString();
            if(Global.neType_NmsNeType_map.get(neType).getNeType() == statusCount[0]){
                if (statusMap.containsKey(statusCount[1].toString())) {
                    DeviceSidebarHorizontalModel model = (DeviceSidebarHorizontalModel) statusMap.get(status);
                    model.setStatus(Global.id_deviceStatusMap.get(status).getDescription());
                    model.setPercentage(statusCount[2].toString());
                    model.setColor(Global.id_deviceStatusMap.get(status).getColor());
                }
            }
        }
        for(String mapKey : Global.id_deviceStatusMap.keySet()){
            deviceSidebarHorizontalModelList.add((DeviceSidebarHorizontalModel) statusMap.get(mapKey));
        }
        return deviceSidebarHorizontalModelList;
    }

    private Object handleBarJSON(WidgetInfoModel widget) throws NullPointerException, ClassCastException {

        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try{
            String fromDate;
            String toDate;
            String jsonFormat = null;
            if (widget.getDurationId().equals("-1")) {
                fromDate = widget.getFromDate();
                toDate = widget.getToDate();
            } else {
                fromDate = formatter.format(calculateStartDate(widget));
                toDate = getCurrentDateTime();
            }
            Optional<WidgetConfig> widgetConfig = widgetConfigRepo.findById(Integer.parseInt(widget.getWidgetConfigId()));
            if(widgetConfig.isPresent()){
                jsonFormat = objectMapper.writeValueAsString(widgetConfig.get().getOption());
            }
            Map<String, Object> responseJSON = objectMapper.readValue(jsonFormat, new TypeReference<Map<String,Object>>(){});
            Optional<ComputationalSubjectConfig> computationalSubjectConfig = computationalSubjectConfigRepo.findById(Integer.parseInt(widget.getComputationalSubjectId()));
            if (computationalSubjectConfig.isEmpty()) {
                return null;
            }
            List<String> neTypeConfigList = objectMapper.readValue(computationalSubjectConfig.get().getNeTypeList().traverse(), new TypeReference<>() {
            });
            HashSet<String> neTypeConfigSet = new HashSet<>(neTypeConfigList);
            for (String neTypeTest : widget.getNeType()) {
                if (!neTypeConfigSet.contains(neTypeTest)) {
                    return null;
                }
            }
            LineChartVO lineChartVO = null;
            if(widget.getNeType().get(0).equals(String.valueOf(AppConstant.WORKSTATION)) || widget.getNeType().get(0).equals(String.valueOf(AppConstant.SERVER))){
                DateModel dateModel = new DateModel();
                dateModel.setNekey(widget.getNeKey().get(0));
                dateModel.setFromDate(fromDate);
                dateModel.setToDate(toDate);
                if(widget.getComputationalSubjectId().equals(CustomDashboardConstant.CPU.toString())){
                    lineChartVO = deviceDashboardService.getCPULineChartBetweenDate(dateModel);
                } else if (widget.getComputationalSubjectId().equals(CustomDashboardConstant.RAM.toString())){
                    lineChartVO = deviceDashboardService.getRAMLineChartBetweenDate(dateModel);
                }
            } else if (widget.getNeType().get(0).equals(String.valueOf(AppConstant.SWITCH))) {
                InterfaceChart interfaceChart = new InterfaceChart();
                interfaceChart.setNekey(widget.getNeKey().get(0));
                interfaceChart.setFromDate(fromDate);
                interfaceChart.setToDate(toDate);
                interfaceChart.setIfIndex("");
                interfaceChart.setIfTableType(widget.getComputationalSubjectId());
                lineChartVO = deviceDashboardService.getInterfaceChartDetail(interfaceChart);
            }
            if (lineChartVO != null) {
                List<Map<String, Object>> xAxisList = (List<Map<String, Object>>)responseJSON.get("xAxis");
                for(Map<String, Object> xAxisObjectMap : xAxisList) {
                    xAxisObjectMap.put("data", lineChartVO.getTimeListX());
                }
                List<Map<String, Object>> seriesList = (List<Map<String, Object>>)responseJSON.get("series");
                for (Map<String, Object> stringObjectMap : seriesList) {
                    stringObjectMap.put("data", lineChartVO.getDataListY());
                }
                return responseJSON;
            } else {
                return null;
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("type", "ERROR");
            response.put("remarks", e.getMessage());
            response.put("data", null);
            return response;
        }
    }

    private Object handleScatterJSON(WidgetInfoModel widget) throws NullPointerException, ClassCastException {

        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try{
            String fromDate;
            String toDate;
            String jsonFormat = null;
            if (widget.getDurationId().equals("-1")) {
                fromDate = widget.getFromDate();
                toDate = widget.getToDate();
            } else {
                fromDate = formatter.format(calculateStartDate(widget));
                toDate = getCurrentDateTime();
            }
            Optional<WidgetConfig> widgetConfig = widgetConfigRepo.findById(Integer.parseInt(widget.getWidgetConfigId()));
            if(widgetConfig.isPresent()){
                jsonFormat = objectMapper.writeValueAsString(widgetConfig.get().getOption());
            }
            Map<String, Object> responseJSON = objectMapper.readValue(jsonFormat, new TypeReference<Map<String,Object>>(){});
            Optional<ComputationalSubjectConfig> computationalSubjectConfig = computationalSubjectConfigRepo.findById(Integer.parseInt(widget.getComputationalSubjectId()));
            if (computationalSubjectConfig.isEmpty()) {
                return null;
            }
            List<String> neTypeConfigList = objectMapper.readValue(computationalSubjectConfig.get().getNeTypeList().traverse(), new TypeReference<>() {
            });
            HashSet<String> neTypeConfigSet = new HashSet<>(neTypeConfigList);
            for (String neTypeTest : widget.getNeType()) {
                if (!neTypeConfigSet.contains(neTypeTest)) {
                    return null;
                }
            }
            LineChartVO lineChartVO = null;
            if(widget.getNeType().get(0).equals(String.valueOf(AppConstant.WORKSTATION)) || widget.getNeType().get(0).equals(String.valueOf(AppConstant.SERVER))){
                DateModel dateModel = new DateModel();
                dateModel.setNekey(widget.getNeKey().get(0));
                dateModel.setFromDate(fromDate);
                dateModel.setToDate(toDate);
                if(widget.getComputationalSubjectId().equals(CustomDashboardConstant.CPU.toString())){
                    lineChartVO = deviceDashboardService.getCPULineChartBetweenDate(dateModel);
                } else if (widget.getComputationalSubjectId().equals(CustomDashboardConstant.RAM.toString())){
                    lineChartVO = deviceDashboardService.getRAMLineChartBetweenDate(dateModel);
                }
            } else if (widget.getNeType().get(0).equals(String.valueOf(AppConstant.SWITCH))) {
                InterfaceChart interfaceChart = new InterfaceChart();
                interfaceChart.setNekey(widget.getNeKey().get(0));
                interfaceChart.setFromDate(fromDate);
                interfaceChart.setToDate(toDate);
                interfaceChart.setIfIndex("");
                interfaceChart.setIfTableType(widget.getComputationalSubjectId());
                lineChartVO = deviceDashboardService.getInterfaceChartDetail(interfaceChart);
            }
            if (lineChartVO != null) {
                List<Map<String, Object>> seriesList = (List<Map<String, Object>>) responseJSON.get("series");
                for (Map<String, Object> stringObjectMap : seriesList) {
                    List<List<Object>> dataList = new ArrayList<>();
                    List<String> timeListX = lineChartVO.getTimeListX();
                    List<String> dataListY = lineChartVO.getDataListY();
                    for (int i = 0; i < timeListX.size(); i++) {
                        List<Object> entry = new ArrayList<>();
                        entry.add(timeListX.get(i));
                        entry.add(dataListY.get(i));
                        dataList.add(entry);
                    }
                    stringObjectMap.put("data", dataList);
                }
                return responseJSON;
            } else {
                return null;
            }
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("type", "ERROR");
            response.put("remarks", e.getMessage());
            response.put("data", null);
            return response;
        }
    }

    private Object handleGaugeJSON(WidgetInfoModel widget) {

        try {
            Optional<ComputationalSubjectConfig> computationalSubjectConfig = computationalSubjectConfigRepo.findById(Integer.parseInt(widget.getComputationalSubjectId()));
            if (computationalSubjectConfig.isEmpty()) {
                return null;
            }
            List<String> neTypeConfigList = objectMapper.readValue(computationalSubjectConfig.get().getNeTypeList().traverse(), new TypeReference<>() {});
            HashSet<String> neTypeConfigSet = new HashSet<>(neTypeConfigList);
            for (String neTypeTest : widget.getNeType()) {
                if (!neTypeConfigSet.contains(neTypeTest)) {
                    return null;
                }
            }
            String columnName;
            Map<String, Object> response = new HashMap<>();
            List<Map<String, Object>> dynamicObjectRow = new ArrayList<>();
            WidgetMetaDataPK widgetMetaDataPK = new WidgetMetaDataPK(Integer.parseInt(widget.getNeType().get(0)), Integer.parseInt(widget.getWidgetConfigId()), Integer.parseInt(widget.getComputationalSubjectId()));
            Optional<WidgetMetaData> widgetMetaData = widgetMetaDataRepo.findById(widgetMetaDataPK);
            if (widgetMetaData.isPresent()) {
                List<String> columnList = objectMapper.readValue(widgetMetaData.get().getReturnColumns().traverse(), new TypeReference<>() {});
                columnName = columnList.get(0);
                String sqlQuery = buildSqlQueryForGauge(widgetMetaData.get().getWidgetMetaDataPK().getComputationalSubjectId(), columnName, widget.getNeKey().get(0));
                List<Object[]> resultList = customNmsNeCpuRepo.findDynamicTable(sqlQuery);
                if (!resultList.isEmpty()) {
                    Map<String, Object> dynamicObject = new HashMap<>();
                    dynamicObject.put("name", "%");
                    dynamicObject.put("value", resultList.get(0));
                    dynamicObjectRow.add(dynamicObject);
                    Map<String, Object> series = new HashMap<>();
                    series.put("data", dynamicObjectRow);
                    series.put("name", columnName);
                    series.put("type", "gauge");
                    List<Map<String, Object>> seriesList = Collections.singletonList(series);
                    response.put("series", seriesList);
                    return response;
                }
            }
            return null;
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("type", "ERROR");
            response.put("remarks", e.getMessage());
            response.put("data", null);
            return response;
        }
    }

    private String buildSqlQueryForGauge(int computationalSubjectId, String columnName, String neKey) {

        String tableName;
        String timeColumn;
        if (computationalSubjectId == CustomDashboardConstant.CPU) {
            tableName = "nms_ne_cpu";
            timeColumn = "updatetime";
        } else if (computationalSubjectId == CustomDashboardConstant.RAM) {
            tableName = "nms_ne_ram";
            timeColumn = "updatetime";
        }  else if (computationalSubjectId == CustomDashboardConstant.ADMINSTATUS) {
            tableName = "nms_snmp_ifadminstatus";
            timeColumn = "updated_on";
        } else if (computationalSubjectId == CustomDashboardConstant.INERRORPACKETS) {
            tableName = "nms_snmp_iferrors";
            timeColumn = "updated_on";
        } else if (computationalSubjectId == CustomDashboardConstant.INUNICASTPACKETS) {
            tableName = "nms_snmp_ifinucastpkts";
            timeColumn = "updated_on";
        } else if (computationalSubjectId == CustomDashboardConstant.OPERATIONALSTATUS) {
            tableName = "nms_snmp_ifoper_status";
            timeColumn = "updated_on";
        } else if (computationalSubjectId == CustomDashboardConstant.OUTERRORPACKETS) {
            tableName = "nms_snmp_ifouterrors";
            timeColumn = "updated_on";
        } else if (computationalSubjectId == CustomDashboardConstant.OUTUNICASTPACKETS) {
            tableName = "nms_snmp_ifoutucastpkts";
            timeColumn = "updated_on";
        } else {
            throw new IllegalArgumentException("Invalid computational subject ID: " + computationalSubjectId);
        }
        String whereClause = " WHERE nekey = '" + neKey + "'";
        whereClause += " ORDER BY " + timeColumn + " DESC LIMIT 1";
        return "SELECT " + columnName + " FROM " + tableName + whereClause;
    }

    private Object handleTop10JSON(WidgetInfoModel widget) {

        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            String fromDate;
            String toDate;
            int limit = 10;
            int offset = 0;
            if (widget.getDurationId().equals("-1")) {
                fromDate = widget.getFromDate();
                toDate = widget.getToDate();
            } else {
                fromDate = formatter.format(calculateStartDate(widget));
                toDate = getCurrentDateTime();
            }
            Optional<ComputationalSubjectConfig> computationalSubjectConfig = computationalSubjectConfigRepo.findById(Integer.parseInt(widget.getComputationalSubjectId()));
            if (computationalSubjectConfig.isEmpty()) {
                return null;
            }
            List<String> neTypeConfigList = objectMapper.readValue(computationalSubjectConfig.get().getNeTypeList().traverse(), new TypeReference<>() {
            });
            HashSet<String> neTypeConfigSet = new HashSet<>(neTypeConfigList);
            for (String neTypeTest : widget.getNeType()) {
                if (!neTypeConfigSet.contains(neTypeTest)) {
                    return null;
                }
            }
            List<Map<String, Object>> dynamicObjectRow = new ArrayList<>();
            Map<String, List<String>> neKeyMap = new HashMap<>();
            for (String neType : widget.getNeType()) {
                List<String> neTypeKeys = Global.neType_neKey_map.get(neType);
                if (neTypeKeys != null) {
                    List<String> userNeKeys = new ArrayList<>();
                    for (String neKey : widget.getNeKey()) {
                        if (neTypeKeys.contains(neKey)) {
                            userNeKeys.add(neKey);
                        }
                    }
                    neKeyMap.put(neType, userNeKeys);
                }
            }
            List<TableColumnModel> columnModelList = null;
            for (String neType : widget.getNeType()) {
                List<String> neKeyQueryList = neKeyMap.get(neType);
                if (neKeyQueryList == null || neKeyQueryList.isEmpty()) {
                    return null;
                }
                WidgetMetaDataPK widgetMetaDataPK = new WidgetMetaDataPK(Integer.parseInt(neType), Integer.parseInt(widget.getWidgetConfigId()), Integer.parseInt(widget.getComputationalSubjectId()));
                Optional<WidgetMetaData> widgetMetaData = widgetMetaDataRepo.findById(widgetMetaDataPK);
                if (widgetMetaData.isPresent()) {
                    List<String> columnList = objectMapper.readValue(widgetMetaData.get().getReturnColumns().traverse(), new TypeReference<>() {
                    });
                    columnModelList = columnList.stream().map(columnName -> new TableColumnModel(columnName, columnName)).collect(Collectors.toList());
                    StringJoiner neKeyListJoiner = new StringJoiner(",", "(", ")");
                    neKeyQueryList.forEach(neKey -> neKeyListJoiner.add("'" + neKey + "'"));
                    String sqlQuery = buildSqlQueryForTable(widgetMetaData.get().getWidgetMetaDataPK().getComputationalSubjectId(), columnList, neKeyListJoiner.toString(), String.valueOf(limit), String.valueOf(offset), fromDate, toDate);
                    List<Object[]> resultList = customNmsNeCpuRepo.findDynamicTable(sqlQuery);
                    for (Object[] result : resultList) {
                        Map<String, Object> dynamicObject = new HashMap<>();
                        for (int i = 0; i < columnList.size(); i++) {
                            String columnName = columnList.get(i);
                            Object columnValue;
                            if (columnName.equals("updatetime") || columnName.equals("updated_on")) {
                                columnValue = formatter.format(((Timestamp) result[i]));
                            } else {
                                columnValue = result[i];
                            }
                            dynamicObject.put(columnName, columnValue);
                        }
                        dynamicObjectRow.add(dynamicObject);
                    }
                }
            }
            return new CustomDashboardTableModel(columnModelList, dynamicObjectRow);
        } catch (Exception e) {
            ResponseModel responseModel = new ResponseModel();
            responseModel.setType("ERROR");
            responseModel.setRemarks(e.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public Object handleSummaryTable(WidgetInfoModel widget) {

        try {
            Optional<ComputationalSubjectConfig> computationalSubjectConfig = computationalSubjectConfigRepo.findById(Integer.parseInt(widget.getComputationalSubjectId()));
            if (computationalSubjectConfig.isEmpty()) {
                return null;
            }
            List<String> neTypeConfigList = objectMapper.readValue(computationalSubjectConfig.get().getNeTypeList().traverse(), new TypeReference<>() {});
            HashSet<String> neTypeConfigSet = new HashSet<>(neTypeConfigList);
            for (String neTypeTest : widget.getNeType()) {
                if (!neTypeConfigSet.contains(neTypeTest)) {
                    return null;
                }
            }
            Map<String, DeviceStatusEnum> globalDeviceStatusMap = Global.id_deviceStatusMap;
            List<String> columnList = new ArrayList<>();
            columnList.add("DEVICE TYPE");
            columnList.addAll(globalDeviceStatusMap.values().stream().map(DeviceStatusEnum::getDescription).toList());
            columnList.add("TOTAL");
            List<TableColumnModel> columnModelList = columnList.stream()
                    .map(columnName -> new TableColumnModel(columnName, columnName))
                    .collect(Collectors.toList());
            List<Map<String, Object>> dynamicObjectRow = new ArrayList<>();
            for (String neType : widget.getNeType()) {
                List<DeviceSidebarHorizontalModel> deviceSidebarHorizontalModelList = cardSummaryCountList(neType);
                Map<String, Object> dynamicObject = new HashMap<>();
                dynamicObject.put("DEVICE TYPE", Global.neType_NmsNeType_map.get(neType).getNeDesc());
                int total = 0;
                for (DeviceSidebarHorizontalModel model : deviceSidebarHorizontalModelList) {
                    int count = Integer.parseInt(model.getPercentage());
                    dynamicObject.put(model.getStatus(), count);
                    total += count;
                }
                dynamicObject.put("TOTAL", total);
                dynamicObjectRow.add(dynamicObject);
            }
            return new CustomDashboardTableModel(columnModelList, dynamicObjectRow);
        } catch (Exception e) {
            ResponseModel responseModel = new ResponseModel();
            responseModel.setType("ERROR");
            responseModel.setRemarks(e.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    private List<DeviceSidebarHorizontalModel> cardSummaryCountList(String neType) {

        List<Object[]> typeStatusCountList = neDetailRepo.countStatusOfGivenType(Short.parseShort(neType));
        Map<String, DeviceSidebarHorizontalModel> statusMap = new HashMap<>();
        for (String mapKey : Global.id_deviceStatusMap.keySet()) {
            statusMap.put(mapKey, new DeviceSidebarHorizontalModel(Global.id_deviceStatusMap.get(mapKey).getDescription(), "0", Global.id_deviceStatusMap.get(mapKey).getColor()));
        }
        for (Object[] statusCount : typeStatusCountList) {
            String status = statusCount[1].toString();
            if (Global.neType_NmsNeType_map.get(neType).getNeType() == statusCount[0]) {
                if (statusMap.containsKey(statusCount[1].toString())) {
                    DeviceSidebarHorizontalModel model = statusMap.get(status);
                    model.setStatus(Global.id_deviceStatusMap.get(status).getDescription());
                    model.setPercentage(statusCount[2].toString());
                    model.setColor(Global.id_deviceStatusMap.get(status).getColor());
                }
            }
        }
        return new ArrayList<>(statusMap.values());
    }

    public Object getCustomDashboardChartData(String dashboardId, String widgetId) throws IOException, NullPointerException, ClassCastException {

        Optional<CustomDashboard> customDashboard = customDashboardRepo.findById(Integer.parseInt(dashboardId));
        List<Widget> widgetArrayList = new ArrayList<>();
        Object widgetData = null;
        ResponseModel responseModel = new ResponseModel();
        if (customDashboard.isPresent()) {
            List<WidgetInfoModel> widgetList = objectMapper.readValue(customDashboard.get().getDashboardData().traverse(), new TypeReference<>() {
            });
            if (widgetId.equals("-1")) {
                for (WidgetInfoModel widget : widgetList) {
                    logger.info("WIDGET : " + widget);
                    widgetData = handleWidgetJSON(widget);
                    Widget widgetObj = new Widget();
                    widgetObj.setWidgetData(new WidgetReturnResultModel(widgetData));
                    widgetObj.setWidgetConfigId(widget.getWidgetConfigId());
                    widgetObj.setWidgetId(widget.getWidgetId());
                    widgetObj.setWidgetTitle(widget.getWidgetTitle());
                    widgetObj.setParameterId(widget.getParameterId());
                    widgetObj.setComputationalSubjectId(widget.getComputationalSubjectId());
                    widgetObj.setNeType(widget.getNeType());
                    widgetObj.setNeKey(widget.getNeKey());
                    widgetObj.setLimit(widget.getLimit());
                    widgetObj.setOffset(widget.getOffset());
                    widgetObj.setX(widget.getX());
                    widgetObj.setY(widget.getY());
                    widgetObj.setW(widget.getW());
                    widgetObj.setH(widget.getH());
                    widgetObj.setRefreshRate(widget.getRefreshRate());
                    widgetArrayList.add(widgetObj);
                }
            } else {
                int flag = 0;
                for (WidgetInfoModel widget : widgetList) {
                    if (widget.getWidgetId().equals(widgetId)) {
                        flag = 1;
                        logger.info("WIDGET : " + widget);
                        widgetData = handleWidgetJSON(widget);
                        Widget widgetObj = new Widget();
                        widgetObj.setWidgetData(new WidgetReturnResultModel(widgetData));
                        widgetObj.setWidgetConfigId(widget.getWidgetConfigId());
                        widgetObj.setWidgetId(widget.getWidgetId());
                        widgetObj.setWidgetTitle(widget.getWidgetTitle());
                        widgetObj.setParameterId(widget.getParameterId());
                        widgetObj.setComputationalSubjectId(widget.getComputationalSubjectId());
                        widgetObj.setNeType(widget.getNeType());
                        widgetObj.setNeKey(widget.getNeKey());
                        widgetObj.setLimit(widget.getLimit());
                        widgetObj.setOffset(widget.getOffset());
                        widgetObj.setX(widget.getX());
                        widgetObj.setY(widget.getY());
                        widgetObj.setW(widget.getW());
                        widgetObj.setH(widget.getH());
                        widgetObj.setRefreshRate(widget.getRefreshRate());
                        widgetArrayList.add(widgetObj);
                    }
                }
                if (flag == 0) {
                    responseModel.setType("ERROR");
                    responseModel.setRemarks("WIDGET ID DO NOT EXIST. PLEASE ENTER THE CORRECT WIDGET ID!!");
                    responseModel.setData(null);
                    return responseModel;
                }
            }
        } else {
            responseModel.setType("ERROR");
            responseModel.setRemarks("DASHBOARD ID DO NOT EXIST. PLEASE ENTER THE CORRECT DASHBOARD ID!!");
            responseModel.setData(null);
            return responseModel;
        }
        return widgetArrayList;
    }

    public List<WidgetResponseInfoModel> getWidgetConfigList() {

        List<WidgetResponseInfoModel> responseInfoModelList = new ArrayList<>();
        List<WidgetConfig> widgetConfigList = widgetConfigRepo.findAll();
        for (WidgetConfig widgetConfig : widgetConfigList) {
            List<WidgetMetaData> widgetMetaDataList = widgetMetaDataRepo.findByWidgetMetaDataPKWidgetConfigId(widgetConfig.getWidgetConfigId());
            if(!widgetMetaDataList.isEmpty()){
                WidgetResponseInfoModel responseInfoModel = new WidgetResponseInfoModel(widgetConfig.getWidgetConfigId().toString(), widgetConfig.getWidgetName());
                responseInfoModelList.add(responseInfoModel);
            }
        }
        return responseInfoModelList;
    }

    public List<ParameterResponseModel> getParameterListByWidgetConfig(String widgetConfigId) {
        List<ParameterResponseModel> parameterResponseModel = new ArrayList<>();
        List<ParameterConfig> parameterConfigList = parameterConfigRepo.findByParameterConfigPKWidgetConfigId(Integer.parseInt(widgetConfigId));
        for (ParameterConfig parameterConfig : parameterConfigList) {
            ParameterResponseModel responseModel = new ParameterResponseModel(parameterConfig.getParameterConfigPK().getParameterId().toString(), parameterConfig.getParameter());
            parameterResponseModel.add(responseModel);
        }
        return parameterResponseModel;
    }

    public List<ComputationalSubjectResponseModel> getComputationalSubjectList(String parameterId, List<String> neTypeList) throws IOException {

        List<ComputationalSubjectResponseModel> computationalSubjectResponseModelList = new ArrayList<>();
        List<ComputationalSubjectConfig> computationalSubjectConfigList = computationalSubjectConfigRepo.findByParameterId(Integer.parseInt(parameterId));
        for (ComputationalSubjectConfig computationalSubjectConfig : computationalSubjectConfigList) {
            List<String> neTypeConfigList = objectMapper.readValue(computationalSubjectConfig.getNeTypeList().traverse(), new TypeReference<>() {
            });
            if(new HashSet<>(neTypeConfigList).containsAll(neTypeList)){
                ComputationalSubjectResponseModel responseModel = new ComputationalSubjectResponseModel(computationalSubjectConfig.getComputationalSubjectId().toString(), computationalSubjectConfig.getComputationalSubject());
                computationalSubjectResponseModelList.add(responseModel);
            }
        }
        return computationalSubjectResponseModelList;
    }

    public List<NeDetailResponseInfoModel> getDeviceDetailByMultipleNeType(List<String> neTypeList) {

        List<NeDetailResponseInfoModel> responseInfoModelList = new ArrayList<>();
        for (String neType : neTypeList) {
            List<NmsNeDetail> nmsNeDetailList = neDetailRepo.findByneTypeNeType(Short.parseShort(neType));
            for (NmsNeDetail nmsNeDetail : nmsNeDetailList) {
                NeDetailResponseInfoModel responseInfoModel = new NeDetailResponseInfoModel(nmsNeDetail.getNekey(), nmsNeDetail.getNeIp(), nmsNeDetail.getNeDesc(), nmsNeDetail.getNeType().getNeType().toString(), nmsNeDetail.getNeType().getNeDesc());
                responseInfoModelList.add(responseInfoModel);
            }
        }
        return responseInfoModelList;
    }

    public List<ResponseInfoModel> updateWidgetRefreshRate(@PathVariable String dashboardId, @PathVariable String widgetId, @PathVariable String refreshRate) throws IOException {

        List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
        Optional<CustomDashboard> customDashboard = customDashboardRepo.findById(Integer.parseInt(dashboardId));
        if (customDashboard.isPresent()) {
            List<WidgetInfoModel> widgetList = objectMapper.readValue(customDashboard.get().getDashboardData().traverse(), new TypeReference<>() {
            });
            for (WidgetInfoModel widget : widgetList) {
                if (widgetId.equals(widget.getWidgetId())) {
                    widget.setRefreshRate(refreshRate);
                    ResponseInfoModel responseInfoModel = new ResponseInfoModel(widget.getWidgetId(), widget);
                    responseInfoModelList.add(responseInfoModel);
                }
            }
            customDashboard.get().setDashboardData(objectMapper.readTree(objectMapper.writeValueAsString(widgetList)));
            customDashboardRepo.save(customDashboard.get());
        }
        return responseInfoModelList;
    }

    public Integer getDefaultDashboard() {

        List<CustomDashboard> customDashboardList = customDashboardRepo.findAll();
        for (CustomDashboard customDashboard : customDashboardList) {
            if (customDashboard.getDefaultFlag() == 1) {
                return customDashboard.getDashboardId();
            }
        }
        return null;
    }

    public ResponseModel deleteCustomDashboard(String dashboardId) {

        ResponseModel responseModel = new ResponseModel();
        try {
            Optional<CustomDashboard> customDashboardObj = customDashboardRepo.findById(Integer.parseInt(dashboardId));
            if (customDashboardObj.isPresent()) {
                customDashboardRepo.deleteById(Integer.parseInt(dashboardId));
                responseModel.setType("SUCCESS");
                responseModel.setRemarks("THE DASHBOARD HAS BEEN SUCCESSFULLY DELETED!!");
                List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                ResponseInfoModel responseInfoModel = new ResponseInfoModel(customDashboardObj.get().getDashboardId(), customDashboardObj.get());
                responseInfoModelList.add(responseInfoModel);
                responseModel.setData(responseInfoModelList);
                return responseModel;
            } else {
                responseModel.setType("ERROR");
                responseModel.setRemarks("PLEASE ENTER CORRECT DASHBOARD ID!!");
                responseModel.setData(null);
                return responseModel;
            }
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public List<NmsDurationConfig> getDurationList() {

        return nmsDurationConfigRepo.findAll();
    }

    public List<NmsRefreshConfig> getRefreshRateList() {

        return nmsRefreshConfigRepo.findAll();
    }

    public List<CustomDashboard> getCustomDashboardList() {

        return customDashboardRepo.findAll();
    }

    public ResponseModel setDefaultCustomDashboard(String dashboardId) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<CustomDashboard> customDashboardList = customDashboardRepo.findAll();
            for (CustomDashboard customDashboard : customDashboardList) {
                if (customDashboard.getDashboardId() == Integer.parseInt(dashboardId)) {
                    customDashboard.setDefaultFlag(CustomDashboardConstant.DEFAULT_DASHBOARD);
                    responseModel.setType("SUCCESS");
                    responseModel.setRemarks("THE DASHBOARD HAS BEEN SET DEFAULT SUCCESSFULLY !!");
                    List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                    ResponseInfoModel responseInfoModel = new ResponseInfoModel(customDashboard.getDashboardId(), customDashboard);
                    responseInfoModelList.add(responseInfoModel);
                    responseModel.setData(responseInfoModelList);
                } else {
                    customDashboard.setDefaultFlag(CustomDashboardConstant.NON_DEFAULT_DASHBOARD);
                }
                customDashboardRepo.save(customDashboard);
            }
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }
}
