package com.crl.nms.controller;

import com.crl.nms.databases.StaticDashboard;
import com.crl.nms.model.FilterDeviceModel;
import com.crl.nms.model.ResponseModel;
import com.crl.nms.model.ResponseSeverityCount;
import com.crl.nms.model.WidgetConfigModel;
import com.crl.nms.services.StaticDashboardService;
import com.crl.nms.utility.MessageStringConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author Sneha Prajapati
 */
@RestController
@RequestMapping("/NMS_UI_SERVICE/staticDashboard")
public class StaticDashboardController {

    @Autowired
    StaticDashboardService staticDashboardService;

    @PostMapping(value = "/createStaticDashboard", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> createStaticDashboard(@RequestBody WidgetConfigModel message) {

        try {
            ResponseModel returnData = staticDashboardService.createStaticDashboard(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/updateStaticDashboard", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateStaticDashboard(@RequestBody WidgetConfigModel message) {

        try {
            ResponseModel returnData = staticDashboardService.updateStaticDashboard(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getStaticDashboardList")
    public ResponseEntity<?> getStaticDashboardList() {

        try {
            List<StaticDashboard> returnData = staticDashboardService.getStaticDashboardList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/setDefaultStaticDashboard/{dashboardId}")
    public ResponseEntity<?> setDefaultStaticDashboard(@PathVariable String dashboardId) {

        try {
            ResponseModel returnData = staticDashboardService.setDefaultStaticDashboard(dashboardId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getProcessRamLoad", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getProcessRamLoad(@RequestBody FilterDeviceModel message) {
        try {
            var returnData = staticDashboardService.getProcessRamLoad(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getHDDLoad", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getHDDLoad(@RequestBody FilterDeviceModel message) {
        try {
            var returnData = staticDashboardService.getPaginatedHDDLoad(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getRamLoad", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getRamLoad(@RequestBody FilterDeviceModel message) {
        try {
            var returnData = staticDashboardService.getPaginatedRamLoad(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getCpuLoad", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getCpuLoad(@RequestBody FilterDeviceModel message) {
        try {
            var returnData = staticDashboardService.getPaginatedCpuLoad(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getProcessCpuLoad", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getProcessCpuLoad(@RequestBody FilterDeviceModel message) {
        try {
            var returnData = staticDashboardService.getProcessCpuLoad(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/getRecentAlarms", produces = "application/json")
    public ResponseEntity<?> getRecentAlarms() {
        try {
            var returnData = staticDashboardService.getRecentAlarms();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/deleteStaticDashboard/{dashboardId}")
    public ResponseEntity<?> deleteStaticDashboard(@PathVariable String dashboardId) {

        try {
            ResponseModel responseModel = staticDashboardService.deleteStaticDashboard(dashboardId);
            return ResponseEntity.ok(responseModel);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

//    @GetMapping("/getLatestPatchList")
//    public ResponseEntity<?> getLatestPatchList() {
//        try {
//            return ResponseEntity.ok(staticDashboardService.getLatestPatchList());
//        } catch (Exception ex) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.ERROR_OCCURRED + ex.getMessage());
//        }
//    }

    @GetMapping("/getSeverityCount")
    public ResponseEntity<?> getSeverityCount() {
        try {
            ResponseSeverityCount responseSeverityCount = staticDashboardService.getSeverityCount();
            return ResponseEntity.ok(responseSeverityCount);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceTimeline")
    public ResponseEntity<?> getDeviceTimeline() {
        try {
            Map<String, Object> responseSeverityCount = staticDashboardService.getDeviceTimeline();
            return ResponseEntity.ok(responseSeverityCount);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceHealthOverview")
    public ResponseEntity<?> getDeviceHealthOverview() {
        try {
            Map<String, Object> responseSeverityCount = staticDashboardService.getDeviceHealthOverview();
            return ResponseEntity.ok(responseSeverityCount);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceAvailability")
    public ResponseEntity<?> getDeviceAvailability() {
        try {
            Map<String, Object> responseSeverityCount = staticDashboardService.getDeviceAvailability();
            return ResponseEntity.ok(responseSeverityCount);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getInfrastructureSnapshot")
    public ResponseEntity<?> getInfrastructureSnapshot() {
        try {
            var response = staticDashboardService.getInfrastructureSnapshot();
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex;
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getInterfaceByUtilization")
    public ResponseEntity<?> getInterfaceByUtilization() {
        try {
            Map<String, Object> returnData = staticDashboardService.getInterfaceByUtilization();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex;
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getProcessTimeline")
    public ResponseEntity<?> getProcessTimeline() {
        try {
            Map<String, Object> returnData = staticDashboardService.getProcessTimeline();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getTreeTableData")
    public ResponseEntity<?> getTreeTableData() {
        try {
            Map<String, Object> returnData = staticDashboardService.getTreeTableData();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceSummaryCountView")
    public ResponseEntity<?> getDeviceSummaryCountView() {
        try {
            Map<String, Object> returnData = staticDashboardService.getDeviceSummaryCountView();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getStaticGeomapMarkerData")
    public ResponseEntity<?> getStaticGeomapMarkerData() {
        try {
            var returnData = staticDashboardService.getStaticGeomapMarkerData();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
