package com.crl.nms.controller;

import com.crl.nms.databases.AlarmSeverityEnum;
import com.crl.nms.databases.FaultStatusEnum;
import com.crl.nms.databases.NmsAlarmClassification;
import com.crl.nms.messages.NmsAlarmClassificationPojo;
import com.crl.nms.model.*;
import com.crl.nms.services.AlarmService;
import com.crl.nms.services.KafkaMessage;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Sneha Prajapati
 */
@RestController
@RequestMapping("/NMS_UI_SERVICE/alarmEvent")
public class AlarmController {

    @Autowired
    AlarmService alarmService;

    @Autowired
    KafkaMessage kafkaMessage;

    @GetMapping("/getAlarmSeverityList")
    public ResponseEntity<?> getAlarmSeverityList() {

        try {
            List<AlarmSeverityEnum> returnData = alarmService.getAlarmSeverityList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getFaultStatusList")
    public ResponseEntity<?> getFaultStatusList() {

        try {
            List<FaultStatusEnum> returnData = alarmService.getFaultStatusList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getFilteredAlarmList", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getFilteredAlarmList(@RequestBody FilterAlarmModel message) {

        try {
            AlarmViewDataVO returnData = alarmService.getFilteredAlarmList(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getAlarmSidebarPie")
    public ResponseEntity<?> getAlarmSidebarPie() {

        try {
            Map<String, Object> returnData = alarmService.getAlarmSidebarPie();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getAllAlarmClassifications")
    public ResponseEntity<?> getAllAlarmClassifications() {

        try {

            List<NmsAlarmClassificationPojo> returnData = alarmService.getAllAlarmClassifications();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/updateSeverityBasedOnAlarmId", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?>updateSeverity(@RequestBody UpdateSeverityRequestPojo request) {
        try {
            NmsAlarmClassification returnData = alarmService.updateSeverity(request.getAlarmId(), request.getNewSeverity());
            kafkaMessage.sendAlarmClassificationEditedMsg(returnData);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getFilteredAlarmClassificationList", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getFilteredAlarmClassificationList(@RequestBody FilterAlarmClassificationModel message) {

        try {
            FetchingTemplateModel<?> returnData = alarmService.getFilteredAlarmClassificationList(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/createAlarmClassification", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> createAlarmClassification(@RequestBody NmsAlarmClassificationPojo message) {

        try {
            Map<String, Object> returnData = alarmService.createAlarmClassification(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/updateAlarmClassification", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateAlarmClassification(@RequestBody NmsAlarmClassificationPojo message) {

        try {
            Map<String, Object> returnData = alarmService.updateAlarmClassification(message);
            kafkaMessage.sendAlarmClassificationEditedMsg(returnData.get(MessageStringConstants.DATA));
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/deleteAlarmClassification/{alarmId}")
    public ResponseEntity<?> deleteAlarmClassification(@PathVariable String alarmId) {

        try {
            Map<String, Object> returnData = alarmService.deleteAlarmClassification(alarmId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
