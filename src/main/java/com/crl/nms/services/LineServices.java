package com.crl.nms.services;

import com.crl.nms.databases.LineData;
import com.crl.nms.databases.LocationData;
import com.crl.nms.global.Global;
import com.crl.nms.messages.LineDetails;
import com.crl.nms.messages.ResponseData;
import com.crl.nms.messages.Station;
import com.crl.nms.messages.StationProblem;
import com.crl.nms.model.GenericResponse;
import com.crl.nms.repository.LineDataRepo;
import com.crl.nms.repository.LocationDataRepo;
import com.crl.nms.repository.NmsAlarmsRepo;
import com.crl.nms.utility.MessageStringConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;

@Service
public class LineServices {

    @Autowired
    LineDataRepo lineDataRepo;

    @Autowired
    LocationDataRepo locationDataRepo;

    @Autowired
    NmsAlarmsRepo nmsAlarmsRepo;

    public GenericResponse<?> getLineDetails() {
        var response = new GenericResponse<ResponseData>();
        try {
            List<LineData> linelist = lineDataRepo.findAll();
            Map<String, String> mapList = new LinkedHashMap<>();
            ResponseData responseData = new ResponseData();
            List<LineDetails> lineList = new ArrayList<>();
            for (LineData line : linelist) {
                List<LocationData> location = locationDataRepo.findByLineId(line.getLineId());
                LineDetails lineData = new LineDetails();
                lineData.setLineName(line.getLineName());
                lineData.setColor(line.getColor());
                lineData.setLineId(line.getLineId().toString());
                List<Station> stationList = new ArrayList<>();
                for (LocationData loc : location) {
                    var alarmsByLocationCode = nmsAlarmsRepo.getAlarmsDataByLocationCode(loc.getLocationCode());
                    mapList.put(line.getColor(), loc.getLocationName());
                    Station station = new Station();
                    station.setStationName(loc.getLocationName());
                    station.setColor(line.getColor());
                    station.setStationCode(loc.getMnemonics());
                    var problems = new ArrayList<StationProblem>();
                    for (var alarm : alarmsByLocationCode) {
                        var problem = new StationProblem();
                        problem.setAlarmId(((BigDecimal) alarm.getFirst()).toBigInteger());
                        problem.setReceivingDateTime(alarm.get(1).toString());
                        problem.setSeverity((Short) alarm.get(2));
                        problem.setSeverityStr(alarm.get(2) != null ? Global.id_alarmSeverityMap.get(alarm.get(2).toString()).getDescription() : null);
                        problem.setAlarmDescription(alarm.get(3).toString());
                        problem.setDeviceType(alarm.get(4).toString());
                        problem.setDeviceTypeStr(alarm.get(5).toString());
                        problem.setDeviceName(alarm.get(6).toString());
                        problem.setDeviceIp(alarm.get(7).toString());
                        problem.setDeviceStatusStr(Global.id_deviceStatusMap.get(alarm.get(8).toString()) != null ? Global.id_deviceStatusMap.get(alarm.get(8).toString()).getDescription() : Global.id_deviceStatusMap.get("-1").getDescription());
                        //problem.setDeviceStatusStr(nms_ne_status_string.get((Short) alarm.get(8)));
                        problem.setDeviceStatus(alarm.get(8).toString());
                        problems.add(problem);
                    }
                    station.setProblems(problems);
                    station.setProblemCount(problems.size());
                    stationList.add(station);
                }
                lineData.setStationList(stationList);
                lineList.add(lineData);
            }
            responseData.setLineDetailsList(lineList);
            response.setType(MessageStringConstants.SUCCESS);
            response.setRemarks(MessageStringConstants.DATA_FETCHED);
            response.setData(responseData);
            return response;
        }
        catch(Exception ex) {
                response.setType(MessageStringConstants.FAILED);
                response.setRemarks(ex.getMessage());
                return response;
        }
    }

    public Map<String, Object> getLineIdList() {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            List<LineData> lineDataList = lineDataRepo.findAll();
            responseMap.put(MessageStringConstants.DATA, lineDataList);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_FETCHED);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.FAILED);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }

    public Map<String, Object> getLocationCodeByLineId(Integer lineId) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            List<LocationData> locationList = locationDataRepo.findByLineId(lineId);
            responseMap.put(MessageStringConstants.DATA, locationList);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_FETCHED);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.FAILED);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }
}
