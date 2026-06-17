package com.crl.nms.controller;

import com.crl.nms.model.*;
import com.crl.nms.services.ReportService;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author Sneha Prajapati
 */

@RestController
@RequestMapping("/NMS_UI_SERVICE/report")
public class ReportController {

    @Autowired
    ReportService reportService;

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);

    @PostMapping(value = "/getAllAlarmReport", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getAllAlarmReport(@RequestBody ReportModel details) {

        try {
            logger.info("Date in reports" + details.getFromdatetime());
            logger.info("Device Type in reports" + details.getDevicetype());
            logger.info("Device Name in reports" + details.getDevicename());
            AlarmReportVO returnData = reportService.getAllAlarmReport(details);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getFilteredProcessReport", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getFilteredProcessReport (@RequestBody FilterProcessModel processInfo) {

        try {
            ProcessViewDataVO returnData = reportService.getFilteredProcessReport(processInfo);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getUserLoginReport", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getUserLoginReport(@RequestBody UserActivityReportRequestModel details) {

        try {
            FetchingTemplateModel<?> returnData = reportService.getUserLoginReport(details);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getFilteredDeviceType", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getFilteredDeviceType(@RequestBody DeviceTypeFilterRequestModel details) {

        try {
            FetchingTemplateModel<?> returnData = reportService.getFilteredDeviceType(details);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getUserActivityReport", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getUserActivityReport(@RequestBody UserActivityReportRequestModel details) {

        try {
            FetchingTemplateModel<?> returnData = reportService.getUserActivityReport(details);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getFilteredEventList", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getFilteredEventList(@RequestBody EventReportModel message) {

        try {
            EventReportResponseModel returnData = reportService.getFilteredEventList(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}