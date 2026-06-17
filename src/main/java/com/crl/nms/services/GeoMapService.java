package com.crl.nms.services;

import com.crl.nms.databases.GeoMap;
import com.crl.nms.databases.LocationData;
import com.crl.nms.databases.TopologyDetails;
import com.crl.nms.global.Global;
import com.crl.nms.messages.DeviceTypeDataPojo;
import com.crl.nms.messages.DeviceTypeDetailsPojo;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.utility.GeoMapConstant;
import com.crl.nms.utility.MessageStringConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 *
 * @author Sneha Prajapati
 */
@Service
@Transactional
@RequiredArgsConstructor
public class GeoMapService {

    private final ObjectMapper objectMapper;

    @Autowired
    GeoMapRepo geoMapRepo;

    @Autowired
    TopologyDetailsRepo topologyDetailsRepo;

    @Autowired
    NmsNeDetailRepo nmsNeDetailRepo;

    @Autowired
    NmsAlarmsRepo nmsAlarmsRepo;

    @Autowired
    LocationDataRepo locationDataRepo;

    private static final Logger logger = LoggerFactory.getLogger(GeoMapService.class);

    public Integer getDefaultGeoMap() {

        List<GeoMap> geoMapList = geoMapRepo.findAll();
        for (GeoMap geoMap : geoMapList) {
            if (geoMap.getDefaultFlag() == 1) {
                return geoMap.getGeoMapId();
            }
        }
        return null;
    }

    public ResponseModel createGeoMap(GeoMapConfigModel geoMapConfigModel) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<GeoMap> geoMapList = geoMapRepo.findAll();
            for (GeoMap geoMapObj : geoMapList) {
                if (geoMapObj.getGeoMapName().equalsIgnoreCase(geoMapConfigModel.getGeoMapName())) {
                    responseModel.setType("ERROR");
                    responseModel.setRemarks("GEO-MAP TITLE IS ALREADY USED. PLEASE PROVIDE THE DIFFERENT TITLE!!");
                    responseModel.setData(null);
                    return responseModel;
                }
            }
            GeoMap geoMap = new GeoMap();
            geoMap.setGeoMapName(geoMapConfigModel.getGeoMapName());
            geoMap.setUserName(geoMapConfigModel.getUserName());
            geoMap.setDescription(geoMapConfigModel.getGeoMapDescription());
            Integer geoMapId = maxGeoMapId();
            geoMap.setGeoMapId(geoMapId);
            geoMap.setDefaultFlag(0);
            geoMapRepo.save(geoMap);
            responseModel.setType("SUCCESS");
            responseModel.setRemarks("THE GEO-MAP HAS BEEN SUCCESSFULLY CREATED!!");
            List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
            ResponseInfoModel responseInfoModel = new ResponseInfoModel();
            responseInfoModel.setId(geoMapId.toString());
            responseInfoModel.setValue(geoMapConfigModel.getGeoMapDescription());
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

    private Integer maxGeoMapId() {

        List<GeoMap> geoMapList = geoMapRepo.findAll();
        int returnData = 0;
        for (GeoMap geoMap : geoMapList) {
            if (geoMap.getGeoMapId() > returnData) {
                returnData = geoMap.getGeoMapId();
            }
        }
        returnData++;
        return returnData;
    }

    public GenericResponse<?> updateGeoMap(GeoMapConfigModel geoMapConfigModel) {

        var responseModel = new GenericResponse<Object>();
        try {
            if(geoMapConfigModel.getGeoMapId() == null || geoMapConfigModel.getGeoMapId().isEmpty()){
                throw new Exception(MessageStringConstants.PROVIDE_VALID_ID);
            }
            Optional<GeoMap> geoMap = geoMapRepo.findById(Integer.parseInt(geoMapConfigModel.getGeoMapId()));
            if (geoMap.isEmpty()) {
                throw new Exception(MessageStringConstants.ID_DOES_NOT_EXIST);
            }
            if(geoMapConfigModel.getGeoMapName() != null && !geoMapConfigModel.getGeoMapName().isEmpty()){
                geoMap.get().setGeoMapName(geoMapConfigModel.getGeoMapName());
            }
            if(geoMapConfigModel.getDefaultFlag() != null && !geoMapConfigModel.getDefaultFlag().isEmpty()){
                geoMap.get().setDefaultFlag(Integer.parseInt(geoMapConfigModel.getDefaultFlag()));
            }
            if(geoMapConfigModel.getGeoMapDescription() != null && !geoMapConfigModel.getGeoMapDescription().isEmpty()){
                geoMap.get().setDescription(geoMapConfigModel.getGeoMapDescription());
            }
            if (geoMapConfigModel.getUserName() != null && !geoMapConfigModel.getUserName().isEmpty()) {
                geoMap.get().setUserName(geoMapConfigModel.getUserName());
            }
            List<Object> responseInfoModelList = new ArrayList<>();
            if(geoMapConfigModel.getGeoMapData() != null){
                geoMap.get().setGeoMapData(objectMapper.readTree(objectMapper.writeValueAsString(geoMapConfigModel.getGeoMapData())));
                responseModel.setData(geoMapConfigModel.getGeoMapData());
            } else {
                ResponseInfoModel responseInfoModel = new ResponseInfoModel();
                responseInfoModel.setValue(geoMapConfigModel.getGeoMapName());
                responseInfoModel.setId(geoMapConfigModel.getGeoMapId());
                responseInfoModelList.add(responseInfoModel);
                responseModel.setData(responseInfoModelList);
            }
            geoMapRepo.save(geoMap.get());
            responseModel.setType(MessageStringConstants.SUCCESS);
            responseModel.setRemarks(MessageStringConstants.DATA_UPDATED);
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType(MessageStringConstants.FAILED);
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public List<GeoMap> getGeoMapList() {

        return geoMapRepo.findAll();
    }

    public ResponseModel setDefaultGeoMap(String geoMapId) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<GeoMap> geoMapList = geoMapRepo.findAll();
            for (GeoMap geoMap : geoMapList) {
                if (geoMap.getGeoMapId() == Integer.parseInt(geoMapId)) {
                    geoMap.setDefaultFlag(GeoMapConstant.DEFAULT_GEO_MAP);
                    responseModel.setType("SUCCESS");
                    responseModel.setRemarks("THE GEO-MAP HAS BEEN SET DEFAULT SUCCESSFULLY !!");
                    List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                    ResponseInfoModel responseInfoModel = new ResponseInfoModel(geoMap.getGeoMapId(), geoMap);
                    responseInfoModelList.add(responseInfoModel);
                    responseModel.setData(responseInfoModelList);
                } else {
                    geoMap.setDefaultFlag(GeoMapConstant.NON_DEFAULT_GEO_MAP);
                }
                geoMapRepo.save(geoMap);
            }
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }


    public GenericResponse<?> getMarkerDataList(){

        var res = new GenericResponse<List<GeoMapDataInfoModel>>();
        List<TopologyDetails> topologyDetailsList = topologyDetailsRepo.findAll();
        List<GeoMapDataInfoModel> geoMapDataInfoModelList = new ArrayList<>();
        for(TopologyDetails topologyDetails : topologyDetailsList){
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

    public GenericResponse<?> deleteGeoMap(String id) {

        var res = new GenericResponse<>();
        if (geoMapRepo.findById(Integer.parseInt(id)).isPresent()) {
            geoMapRepo.deleteById(Integer.parseInt(id));
            res.setRemarks(MessageStringConstants.DATA_DELETED);
            res.setType(MessageStringConstants.SUCCESS);
        } else {
            res.setRemarks(MessageStringConstants.ID_DOES_NOT_EXIST);
            res.setType(MessageStringConstants.FAILED);
        }
        return res;
    }

    public Map<String, Object> getConnectingLinesDataList(){

        Map<String, Object> response = new HashMap<>();
        try{
            List<TopologyDetails> topologyDetailsList = topologyDetailsRepo.findAll();
            Map<Integer, TopologyDetails> nodeId_topology_map = new HashMap<>();
            for(TopologyDetails topologyDetails : topologyDetailsList){
                if(!nodeId_topology_map.containsKey(topologyDetails.getNodeId())){
                    nodeId_topology_map.put(topologyDetails.getNodeId(), topologyDetails);
                }
            }
            List<List<List<String>>> coordinates = new ArrayList<>();
            for(Map.Entry<Integer, TopologyDetails> entry : nodeId_topology_map.entrySet()){
                List<List<String>> connectingLines = new ArrayList<>();
                List<String> parentCoordinate = new ArrayList<>();
                if(nodeId_topology_map.containsKey(entry.getValue().getParentNodeId())) {
                    parentCoordinate.add(nodeId_topology_map.get(entry.getValue().getParentNodeId()).getLongitude());
                    parentCoordinate.add(nodeId_topology_map.get(entry.getValue().getParentNodeId()).getLat());
                } else {
                    parentCoordinate.add("NA");
                    parentCoordinate.add("NA");
                }
                List<String> nodeCoordinate = new ArrayList<>();
                nodeCoordinate.add(entry.getValue().getLongitude());
                nodeCoordinate.add(entry.getValue().getLat());
                connectingLines.add(parentCoordinate);
                connectingLines.add(nodeCoordinate);
                coordinates.add(connectingLines);
            }
            response.put(MessageStringConstants.DATA, coordinates);
            response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            response.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return response;
        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            response.put(MessageStringConstants.REMARK, ex);
            return response;
        }
    }

    public GenericResponse<?> getGeomapNodeInfrastructureDetail(Map<String, String> req) {

        var response = new GenericResponse<List<DeviceTypeDetailsPojo>>();
        try {
            var stringNodeId = req.get("nodeId");
            if (stringNodeId == null || stringNodeId.isEmpty()) {
                throw new Exception(MessageStringConstants.PROVIDE_VALID_NODE_ID);
            }
            var resFromDb = nmsNeDetailRepo.getDeviceTypeDetails(Integer.parseInt(stringNodeId));
            var severityTypeCountByNodeId = nmsAlarmsRepo.getSeverityTypeCountByNodeId(Integer.parseInt(stringNodeId));
            var top10AlarmsByLocationCode = nmsAlarmsRepo.getTop10AlarmsDataByNodeId(Integer.parseInt(stringNodeId));
            var dataForRes = new ArrayList<DeviceTypeDetailsPojo>();
            var singleData = new DeviceTypeDetailsPojo();
            var deviceTypeList = new ArrayList<DeviceTypeDataPojo>();
            for (var row: resFromDb) {
                singleData.setLocationId(row.get(0).toString());
                singleData.setLocationName(row.get(1).toString()); // not ideal way to code this will improve another time
                var deviceType = new DeviceTypeDataPojo();
                deviceType.setDeviceType(row.get(2).toString());
                deviceType.setHealthy((Long) row.get(3));
                deviceType.setPartial_healthy((Long) row.get(4));
                deviceType.setNot_healthy((Long) row.get(5));
                deviceType.setTotal_devices((Long) row.get(6));
                deviceTypeList.add(deviceType);
            }
            var alarmTypeData = new ArrayList<Map<String, String>>();
            Set<String> existingSeverities = new HashSet<>();
            for (var row: severityTypeCountByNodeId) {
                var map = new HashMap<String, String>();
                map.put(MessageStringConstants.SEVERITY, Global.id_alarmSeverityMap.get(row.getFirst().toString()).getDescription());
                map.put(MessageStringConstants.COUNT, row.get(1).toString());
                alarmTypeData.add(map);

                existingSeverities.add(Global.id_alarmSeverityMap.get(row.getFirst().toString()).getDescription());
            }
            // Add missing severities with count 0
            for (var entry : Global.id_alarmSeverityMap.entrySet()) {
                String severity = entry.getValue().getDescription();
                if (!existingSeverities.contains(severity)) {
                    var map = new HashMap<String, String>();
                    map.put(MessageStringConstants.SEVERITY, severity);
                    map.put(MessageStringConstants.COUNT, "0");
                    alarmTypeData.add(map);
                }
            }
            var top10AlarmsData = new ArrayList<AlarmDataModel>();
            for (var row : top10AlarmsByLocationCode) {
                var data = new AlarmDataModel();
                data.setSeverity((short) row[0]);
                data.setSeverityStr(Global.id_alarmSeverityMap.get(row[0].toString()).getDescription());
                data.setNeStatus(row[1] != null ? (short) row[1] : null);
                data.setNeIp(row[2] != null ? row[2].toString() : null);
                data.setNeName(row[3] != null ? row[3].toString() : null);
                data.setNeType(row[4] != null ? row[4].toString() : null);
                data.setNeTypeStr(row[5] != null ? row[5].toString() : null);
                data.setAlarmDesc(row[6] != null ? row[6].toString() : null);
                data.setRecvDateTime(row[7] != null ? row[7].toString() : null);
                data.setClearingDateTime(row[8] != null ? row[8].toString() : null);
                data.setNeKey(row[9] != null ? row[9].toString() : null);
                data.setAlarmId(row[10] != null ? row[10].toString(): null);
                data.setAckFlag(row[11] != null ? row[11].toString(): null);
                top10AlarmsData.add(data);
            }
            singleData.setDeviceTypeData(deviceTypeList);
            singleData.setAlarmTypeData(alarmTypeData);
            singleData.setRecentAlarms(top10AlarmsData);
            dataForRes.add(singleData);
            response.setType(MessageStringConstants.SUCCESS);
            response.setRemarks(MessageStringConstants.DATA_FETCHED);
            response.setData(dataForRes);
            return response;
        } catch (Exception ex) {
            response.setType(MessageStringConstants.FAILED);
            response.setRemarks(ex.getMessage());
            logger.error("[getGeomapNodeInfrastructureDetail]: " + ex.getLocalizedMessage());
            return response;
        }
    }

    public GenericResponse<?> getMarkerDataListByGeomapType(String geomapType){

        var res = new GenericResponse<List<GeoMapDataInfoModel>>();
        List<GeoMapDataInfoModel> geoMapDataInfoModelList = new ArrayList<>();
        if(geomapType.equals("1")) {
            List<TopologyDetails> topologyDetailsList = topologyDetailsRepo.findNodeByGeomapType(Short.parseShort(geomapType));
            for(TopologyDetails topologyDetails : topologyDetailsList){
                GeoMapDataInfoModel geoMapDataInfoModel = new GeoMapDataInfoModel();
                geoMapDataInfoModel.setId(topologyDetails.getNodeId().toString());
                geoMapDataInfoModel.setNodeName(topologyDetails.getNodeName());
                if(topologyDetails.getLongitude() != null){
                        geoMapDataInfoModel.setLongitude(topologyDetails.getLongitude());
                    } else {
                        geoMapDataInfoModel.setLongitude("0.0");
                    }
                if(topologyDetails.getLat() != null){
                        geoMapDataInfoModel.setLatitude(topologyDetails.getLat());
                    } else {
                        geoMapDataInfoModel.setLatitude("0.0");
                    }
                geoMapDataInfoModelList.add(geoMapDataInfoModel);
            }
        } else if(geomapType.equals("2")) {
            return getMarkerDataList();
        } else {
            List<LocationData> locationDataList = locationDataRepo.findByGeomapType(Short.parseShort(geomapType));
            for(LocationData locationData : locationDataList){
                GeoMapDataInfoModel geoMapDataInfoModel = new GeoMapDataInfoModel();
                geoMapDataInfoModel.setId(locationData.getLocationCode());
                geoMapDataInfoModel.setNodeName(locationData.getLocationName());
                if(locationData.getLongitude() != null){
                        geoMapDataInfoModel.setLongitude(locationData.getLongitude());
                    } else {
                        geoMapDataInfoModel.setLongitude("0.0");
                }
                if(locationData.getLatitude() != null){
                        geoMapDataInfoModel.setLatitude(locationData.getLatitude());
                    } else {
                        geoMapDataInfoModel.setLatitude("0.0");
                }
                geoMapDataInfoModelList.add(geoMapDataInfoModel);
            }
        }
        res.setData(geoMapDataInfoModelList);
        res.setType(MessageStringConstants.SUCCESS);
        res.setRemarks(MessageStringConstants.SENT);
        return res;
    }

    public Map<String, Object> getConnectingLinesDataListByGeomapType(String geomapType){

        Map<String, Object> response = new HashMap<>();
        try{
            List<List<List<String>>> coordinates = new ArrayList<>();
            if(geomapType.equals("1")){
                List<TopologyDetails> topologyDetailsList = topologyDetailsRepo.findNodeByGeomapType(Short.parseShort(geomapType));
                Map<Integer, TopologyDetails> nodeId_topology_map = new HashMap<>();
                for(TopologyDetails topologyDetails : topologyDetailsList){
                    if(!nodeId_topology_map.containsKey(topologyDetails.getNodeId())){
                        nodeId_topology_map.put(topologyDetails.getNodeId(), topologyDetails);
                    }
                }
                for(Map.Entry<Integer, TopologyDetails> entry : nodeId_topology_map.entrySet()){
                    List<List<String>> connectingLines = new ArrayList<>();
                    List<String> parentCoordinate = new ArrayList<>();
                    if(nodeId_topology_map.containsKey(entry.getValue().getParentNodeId())) {
                        parentCoordinate.add(nodeId_topology_map.get(entry.getValue().getParentNodeId()).getLongitude());
                        parentCoordinate.add(nodeId_topology_map.get(entry.getValue().getParentNodeId()).getLat());
                    } else {
                        parentCoordinate.add("NA");
                        parentCoordinate.add("NA");
                    }
                    List<String> nodeCoordinate = new ArrayList<>();
                    nodeCoordinate.add(entry.getValue().getLongitude());
                    nodeCoordinate.add(entry.getValue().getLat());
                    connectingLines.add(parentCoordinate);
                    connectingLines.add(nodeCoordinate);
                    coordinates.add(connectingLines);
                }
            } else if(geomapType.equals("2")){
                return getConnectingLinesDataList();
            } else {
                List<LocationData> locationDataList = locationDataRepo.findByGeomapType(Short.parseShort(geomapType));
                Map<String, LocationData> nodeId_topology_map = new HashMap<>();
                for(LocationData locationData : locationDataList){
                    if(!nodeId_topology_map.containsKey(locationData.getLocationCode())){
                        nodeId_topology_map.put(locationData.getLocationCode(), locationData);
                    }
                }
                for(Map.Entry<String, LocationData> entry : nodeId_topology_map.entrySet()) {
                    List<List<String>> connectingLines = new ArrayList<>();
                    List<String> parentCoordinate = new ArrayList<>();
                    if (nodeId_topology_map.containsKey(entry.getValue().getParentLocationCode())){
                        parentCoordinate.add(nodeId_topology_map.get(entry.getValue().getParentLocationCode()).getLongitude());
                        parentCoordinate.add(nodeId_topology_map.get(entry.getValue().getParentLocationCode()).getLatitude());
                    } else {
                        parentCoordinate.add("NA");
                        parentCoordinate.add("NA");
                    }
                    List<String> nodeCoordinate = new ArrayList<>();
                    nodeCoordinate.add(entry.getValue().getLongitude());
                    nodeCoordinate.add(entry.getValue().getLatitude());
                    connectingLines.add(parentCoordinate);
                    connectingLines.add(nodeCoordinate);
                    coordinates.add(connectingLines);
                }
            }
            response.put(MessageStringConstants.DATA, coordinates);
            response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            response.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            return response;
        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            response.put(MessageStringConstants.REMARK, ex);
            return response;
        }
    }
}
