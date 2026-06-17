package com.crl.nms.controller;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.messages.DeviceConnectivityRequest;
import com.crl.nms.messages.NmsNeTypesPojo;
import com.crl.nms.model.*;
import com.crl.nms.services.ConfigurationService;
import com.crl.nms.services.KafkaMessage;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.DeviceDashboardDataVO;
import com.crl.nms.vo.EmsWebUserVO;
import com.crl.nms.vo.TopologyGroupVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @author Sneha Prajapati
 *
 */

@RestController
@RequestMapping("/NMS_UI_SERVICE/configuration")
public class ConfigurationController {

    @Autowired
    ConfigurationService service;

    @Autowired
    KafkaMessage kafkaMessage;

    @PostMapping(value = "/addDevice", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> addDevice(@RequestBody AddDeviceModel message, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if (Global.token_user_map.containsKey(token)) {
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            String neKey = service.addDevice(message, user);
            service.userLogDevice(user, message, "Added");
            message.setNeKey(neKey);
            kafkaMessage.sendMsgToKafkaAddDevice(message);
            return ResponseEntity.ok(MessageStringConstants.DATA_ADDED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/validateDeviceName/{deviceName}")
    public ResponseEntity<?> validateDeviceName(@PathVariable String deviceName) {

        try {
            Valid returnData = service.validateDeviceName(deviceName);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/validateDeviceIP")
    public ResponseEntity<?> validateDeviceIP(@RequestParam String deviceIP) {

        try {
            Valid returnData = service.validateDeviceIP(deviceIP);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/deleteDevice", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> deleteDevice(@RequestBody List<String> neKeyList, HttpServletRequest request) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if (Global.token_user_map.containsKey(token)) {
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            for (String neKey : neKeyList) {
                AddDeviceModel addDeviceModel = new AddDeviceModel();
                addDeviceModel.setNeKey(neKey);
                addDeviceModel.setDeviceName(Global.neKey_nmsNeDetail_map.get(neKey).getNeDesc());
                addDeviceModel.setDeviceIP(Global.neKey_nmsNeDetail_map.get(neKey).getNeIp());
                addDeviceModel.setDeviceType(Global.neKey_nmsNeDetail_map.get(neKey).getNeType().getNeType().toString());
                kafkaMessage.sendMsgToKafkaDeleteDeviceToAll(addDeviceModel);
                service.deleteDevice(addDeviceModel);
                service.userLogDevice(user, addDeviceModel, "DELETED !!");
                kafkaMessage.sendMsgToKafkaDeleteDevice(addDeviceModel);
            }
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_DELETED);
            return ResponseEntity.ok(responseMap);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, errorMessage);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseMap);
        }
    }

    @PostMapping(value = "/editDevice", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> editDevice(@RequestBody AddDeviceModel message, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if (Global.token_user_map.containsKey(token)) {
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            service.editDevice(message, user);
            service.userLogDevice(user, message, "Edited");
            kafkaMessage.sendMsgToKafkaEditDevice(message);
            return ResponseEntity.ok(MessageStringConstants.DATA_UPDATED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/checkNonIPNe/{neType}")
    public ResponseEntity<?> checkNonIPNe(@PathVariable String neType) {

        try {
            String validStr = service.checkNonIPNe(neType);
            return ResponseEntity.ok("neType " + neType + " return " + validStr);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/validateEditDeviceName", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> validateEditDeviceName(@RequestBody ValidateDeviceName message) {

        try {
            boolean returnData = service.validateEditDeviceName(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/validateEditDeviceIP", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> validateEditDeviceIP(@RequestBody ValidateDeviceIp message) {

        try {
            boolean returnData = service.validateEditDeviceIP(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/submitAlarmConfiguration", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitAlarmConfiguration(@RequestBody AlarmConfiguration alarmConfig, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if (Global.token_user_map.containsKey(token)) {
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            service.submitAlarmConfiguration(alarmConfig);
            service.userLogAlarmConfiguration(user, alarmConfig, "Added");
            kafkaMessage.sendMsgToNeHealthSubmitAlarmConfiguration(alarmConfig);
            return ResponseEntity.ok(MessageStringConstants.DATA_ADDED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/submitCriticalServerAlarms", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitCriticalServerAlarms(@RequestBody Alarms allAlarms, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if (Global.token_user_map.containsKey(token)) {
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            service.submitCriticalServerAlarms(allAlarms);
            service.userLogCriticalServerAlarms(user, allAlarms, "Added");
            kafkaMessage.sendMsgToNeHealthSubmitCriticalServerAlarms(allAlarms);
            return ResponseEntity.ok(MessageStringConstants.DATA_ADDED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/clearCriticalServer", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> clearCriticalServer() {

        try {
            service.clearCriticalServer();
            kafkaMessage.sendMsgToNeHealthClearCriticalServer();
            return ResponseEntity.ok(MessageStringConstants.CLEARED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/configureThreshold", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> configureThreshold(@RequestBody ThresholdDevice object, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if (Global.token_user_map.containsKey(token)) {
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            service.userLogSubmitNEThresholdConfig(user, object);
            return ResponseEntity.ok(MessageStringConstants.CONFIGURED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/submitDeviceLink", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitDeviceLink(@RequestBody AddProcess object, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if (Global.token_user_map.containsKey(token)) {
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            service.addDeviceLink(object);
            service.userLogDeviceLink(user, object);
            kafkaMessage.sendMsgToNeHealthSubmitDeviceLink(object);
            return ResponseEntity.ok(MessageStringConstants.DATA_ADDED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/validateDeviceLink/{neKey}")
    public ResponseEntity<?> validateDeviceLink(@PathVariable String neKey) {

        try {
            Valid returnData = service.validateDeviceLink(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/sendRemoteShutdown", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> sendRemoteShutdown(@RequestBody RemoteShutdown remote, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if (Global.token_user_map.containsKey(token)) {
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            service.userLogRemoteShutDown(user, remote);
            kafkaMessage.sendMsgToNeHealthSendRemoteShutdown(remote);
            return ResponseEntity.ok(MessageStringConstants.SENT);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNodeList")
    public ResponseEntity<?> configureNMS() {

        try {
            Map<Integer, String> returnData = service.getNodeList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/submitConfigureNode/{NodeName}")
    public ResponseEntity<?> submitConfigureNode(@PathVariable String NodeName) {

        try {
            String returnData = service.submitConfigureNode(NodeName);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/setCoordinate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> setCoordinate(@RequestBody List<CoordinateModel> message) {

        try {
            service.setCoordinate(message);
            return ResponseEntity.ok(MessageStringConstants.SUBMITTED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/addTopologyGroup", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> addTopologyGroup(@RequestBody List<TopologyGroupVO> message) {

        try {
            service.addTopologyGroup(message);
            return ResponseEntity.ok(MessageStringConstants.SUBMITTED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/updateTopologyGroup", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateTopologyGroup(@RequestBody List<TopologyGroupVO> message) {

        try {
            service.updateTopologyGroup(message);
            return ResponseEntity.ok(MessageStringConstants.SUBMITTED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/deleteTopologyGroup/{groupName}")
    public ResponseEntity<?> deleteTopologyGroup(@PathVariable String groupName) {

        try {
            service.deleteTopologyGroup(groupName);
            return ResponseEntity.ok(MessageStringConstants.DATA_DELETED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/editTopologyGroupName", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> editTopologyGroupName(@RequestBody GroupNameModel message) {

        try {
            boolean returnData = service.editTopologyGroupName(message);
            if (returnData) {
                return ResponseEntity.ok(MessageStringConstants.DATA_UPDATED);
            } else {
                return ResponseEntity.ok("Please give Valid Name for group!!!");
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getFilteredDeviceList", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getFilteredDeviceList(@RequestBody FilterDeviceModel message) {

        try {
            DeviceResponseModel returnData = service.getFilteredDeviceList(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNmsNeTypeImage")
    public ResponseEntity<?> getNmsNeTypeImage() {

        try {
            List<NmsNeTypeImage> returnData = service.getNmsNeTypeImage();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNeTypeList")
    public ResponseEntity<?> getNeTypeList() {

        try {
            List<NmsNeTypesPojo> returnData = service.getNeTypeList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceListByNeType/{neType}")
    public ResponseEntity<?> getDeviceListByNeType(@PathVariable String neType) {

        try {
            DeviceDashboardDataVO returnData = service.getDeviceListByNeType(neType);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceStatusList")
    public ResponseEntity<?> getDeviceStatusList() {

        try {
            List<DeviceStatusEnum> returnData = service.getDeviceStatusList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/configureNMS")
    public ResponseEntity<?> getNodeList() {

        try {
            ConcurrentHashMap<Integer, String> returnData = Global.rsDACInfo;
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getProcessStateEnum")
    public ResponseEntity<?> getProcessStateEnum() {

        try {
            List<ProcessStateEnum> returnData = service.getProcessStateEnum();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getSnmpProfileDeviceTypes")
    public ResponseEntity<?> getSnmpProfileDeviceTypes() {

        try {
            List<NmsNeTypesPojo> returnData = service.getSnmpProfileDeviceTypes();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/addDeviceType", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> addDeviceType(@RequestBody NmsNeTypesPojo message) {

        try {
            service.addDeviceType(message);
            return ResponseEntity.ok(MessageStringConstants.SUBMITTED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping("/addDeviceLinkConnectivity")
    public ResponseEntity<?> addDeviceLinkConnectivity(@RequestBody DeviceConnectivityRequest message) {
        try {
            GenericResponse<?> response = service.addDeviceLinkConnectivity(message);
            kafkaMessage.sendMsgToKafkaForNeConnectivity(message);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }

    @GetMapping("/getDeviceLinkConnectivity")
    public ResponseEntity<?> getDeviceLinkConnectivity() {
        try {
            return ResponseEntity.ok(service.getDeviceLinkConnectivity());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }

    @PostMapping("/deleteDeviceLinkConnectivity")
    public ResponseEntity<?> deleteDeviceLinkConnectivity(@RequestBody DeviceConnectivityRequest message) {
        try {
            return ResponseEntity.ok(service.deleteDeviceLinkConnectivity(message));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }

    @GetMapping("/getSnmpProfileByNeType/{neType}")
    public ResponseEntity<?> getSnmpProfileByNeType(@PathVariable String neType) {

        try {
            List<SnmpProfileTemplate> returnData = service.getSnmpProfileByNeType(neType);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/startBackup", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> startBackup(@RequestBody BackupRequestBody message) {

        Map<String, Object> returnMap = new HashMap<>();
        try {
            kafkaMessage.sendMsgForBackup(message);
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, "DATA PUBLISHED TO KAFKA !!");
            return ResponseEntity.ok(returnMap);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.FAILED);
            returnMap.put(MessageStringConstants.REMARK, errorMessage);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(returnMap);
        }
    }

    @GetMapping("/getBackupTypeList")
    public ResponseEntity<?> getBackupTypeList() {

        try {
            List<String> returnData = service.getBackupTypeList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/updateDeviceType", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateDeviceType(@RequestBody EditDeviceTypeModel message) {

        try {
            Map<String, Object> returnData = service.updateDeviceType(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getHDDListByDeviceKey/{neKey}")
    public ResponseEntity<?> getHDDListByDeviceKey(@PathVariable String neKey) {

        try {
            Map<String, Object> returnData = service.getHDDListByDeviceKey(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceListByIsConnectivityAvailable")
    public ResponseEntity<?> getDeviceListByIsConnectivityAvailable() {

        try {
            Map<String, Object> returnData = service.getDeviceListByIsConnectivityAvailable();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceListForDestination/{srcNeKey}")
    public ResponseEntity<?> getDeviceListForDestination(@PathVariable String srcNeKey) {

        try {
            Map<String, Object> returnData = service.getDeviceListForDestination(srcNeKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getPortListByNeKey/{neKey}")
    public ResponseEntity<?> getPortListByNeKey(@PathVariable String neKey) {

        try {
            Map<String, Object> returnData = service.getPortListByNeKey(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCPUThresholdTable")
    public ResponseEntity<?> getCPUThresholdTable() {

        try {
            Map<String, Object> returnData = service.getCPUThresholdTable();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getRAMThresholdTable")
    public ResponseEntity<?> getRAMThresholdTable() {

        try {
            Map<String, Object> returnData = service.getRAMThresholdTable();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getHDDThresholdTable")
    public ResponseEntity<?> getHDDThresholdTable() {

        try {
            Map<String, Object> returnData = service.getHDDThresholdTable();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/addGUIDashboardConfigurationData", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> addGUIDashboardConfigurationData(@RequestBody NmsGuiDashboardConfigurationData message) {

        try {
            Map<String, Object> returnData = service.addGUIDashboardConfigurationData(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getGUIDashboardConfigurationDataById/{key}")
    public ResponseEntity<?> getGUIDashboardConfigurationDataById(@PathVariable String key) {

        try {
            Map<String, Object> returnData = service.getGUIDashboardConfigurationDataById(key);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getGUIDashboardConfigurationDataByName/{name}")
    public ResponseEntity<?> getGUIDashboardConfigurationDataByName(@PathVariable String name) {

        try {
            Map<String, Object> returnData = service.getGUIDashboardConfigurationDataByName(name);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getGUIDashboardConfigurationDataByUserId/{userId}")
    public ResponseEntity<?> getGUIDashboardConfigurationDataByUserId(@PathVariable String userId) {

        try {
            Map<String, Object> returnData = service.getGUIDashboardConfigurationDataByUserId(userId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/deleteGUIDashboardConfigurationData/{key}")
    public ResponseEntity<?> deleteGUIDashboardConfigurationData(@PathVariable String key) {

        try {
            Map<String, Object> returnData = service.deleteGUIDashboardConfigurationData(key);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}

