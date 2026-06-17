package com.crl.nms.controller;

import com.crl.nms.databases.SysLogMessages;
import com.crl.nms.model.*;
import com.crl.nms.services.SysLogMessageService;
import com.crl.nms.utility.MessageStringConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@CrossOrigin
@RestController
@RequestMapping("/NMS_UI_SERVICE/syslogmessages")
public class SysLogMessageController {


    @Autowired
    SysLogMessageService log_service;


    @GetMapping("/getAllLogs")
    public List<SysLogMessages> getAllLogMessages() {
        return log_service.getLogMessages ();
    }

    @GetMapping("/syslog-severity-count")
    public ResponseEntity<?> getSeverityCount() {
        try {
            ResponseSeverityCount responseSeverityCount = log_service.getSeverityCount ();
            return ResponseEntity.ok (responseSeverityCount);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status (HttpStatus.INTERNAL_SERVER_ERROR).body (errorMessage);
        }
    }


    @PostMapping(value = "/getFilteredSyslogList", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getFilteredDeviceList(@RequestBody FilterSyslogMessageModel message) {

        try {
            SyslogMessageResponseModel returnData = log_service.getFilteredSyslogList(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getSysLogTimeline")
    public ResponseEntity<?>  getSysLogTimeline() {
        try {
            Map<String, Object> responseSeverityCount = log_service.getSysLogTimeline();
            return ResponseEntity.ok(responseSeverityCount);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }


    @PostMapping(value = "/createSysLogMessage", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> createSysLogMessage(@RequestBody SysLogMessages syslogMessage) {
        try {
            SysLogMessages createdSysLogMessage = log_service.createSysLogMessage(syslogMessage);
            return new ResponseEntity<>(createdSysLogMessage, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(MessageStringConstants.ERROR_OCCURRED + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/getAllSysLogMessages")
    public ResponseEntity<?> getAllSysLogMessages() {
        try {
            List<SysLogMessages> sysLogMessagesList = log_service.getAllSysLogMessages();
            return new ResponseEntity<>(sysLogMessagesList, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(MessageStringConstants.ERROR_OCCURRED + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/getAllSysLogMessagesById/{id}")
    public ResponseEntity<?> getSysLogMessageById(@PathVariable Long id) {
        try {
            Optional<SysLogMessages> sysLogMessage = log_service.getSysLogMessageById(id);
            return sysLogMessage.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } catch (Exception e) {
            return new ResponseEntity<>(MessageStringConstants.ERROR_OCCURRED + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/updateSysLogMessage/{id}")
    public ResponseEntity<?> updateSysLogMessage(@PathVariable Long id, @RequestBody SysLogMessages syslogMessage) {
        try {
            SysLogMessages updatedSysLogMessage = log_service.updateSysLogMessage(id, syslogMessage);
            return new ResponseEntity<>(updatedSysLogMessage, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(MessageStringConstants.ERROR_OCCURRED + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/deleteSysLogMessage/{id}")
    public ResponseEntity<?> deleteSysLogMessage(@PathVariable Long id) {
        try {
            log_service.deleteSysLogMessage(id);
            return new ResponseEntity<>(MessageStringConstants.DATA_DELETED, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(MessageStringConstants.ERROR_OCCURRED + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}
