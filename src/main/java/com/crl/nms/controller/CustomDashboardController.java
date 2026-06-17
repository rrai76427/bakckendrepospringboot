package com.crl.nms.controller;

import com.crl.nms.databases.CustomDashboard;
import com.crl.nms.databases.NmsDurationConfig;
import com.crl.nms.databases.NmsRefreshConfig;
import com.crl.nms.model.*;
import com.crl.nms.services.CustomDashboardService;
import com.crl.nms.utility.MessageStringConstants;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */
@RestController
@RequestMapping("/NMS_UI_SERVICE/customDashboard")
public class CustomDashboardController {

    @Autowired
    CustomDashboardService customDashboardService;

    private final ObjectMapper objectMapper=new ObjectMapper();

    @PostMapping(value = "/createCustomDashboard", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> createCustomDashboard(@RequestBody WidgetConfigModel message) {

        try {
            ResponseModel returnData = customDashboardService.createCustomDashboard(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/updateCustomDashboard", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateCustomDashboard(@RequestBody WidgetConfigModel message) {

        try {
            ResponseModel returnData = customDashboardService.updateCustomDashboard(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getOnGoWidgetData", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getOnGoWidgetData(@RequestBody WidgetInfoModel message) {

        try {
            ResponseModel returnData = customDashboardService.getOnGoWidgetData(message);
            ObjectNode jsonNodes = objectMapper.createObjectNode();
            jsonNodes.put(MessageStringConstants.REMARK, returnData.getRemarks());
            jsonNodes.put(MessageStringConstants.TYPE, returnData.getType());
            JsonNode Objectjsonnode = objectMapper.valueToTree(returnData.getData().get(0).getValue());
            jsonNodes.put(MessageStringConstants.DATA, Objectjsonnode);
            String responseString = objectMapper.writeValueAsString(jsonNodes);
            return ResponseEntity.ok(responseString);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }


    @GetMapping("/getCustomDashboardChartData/{dashboardId}/{widgetId}")
    public ResponseEntity<?> getCustomDashboardChartData(@PathVariable String dashboardId, @PathVariable String widgetId) {

        try {
            Object returnData = customDashboardService.getCustomDashboardChartData(dashboardId, widgetId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getWidgetConfigList")
    public ResponseEntity<?> getWidgetConfigList() {

        try {
            List<WidgetResponseInfoModel> returnData = customDashboardService.getWidgetConfigList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }


    @GetMapping("/getParameterListByWidgetConfig/{widgetConfigId}")
    public ResponseEntity<?> getParameterListByWidgetConfig(@PathVariable String widgetConfigId) {

        try {
            List<ParameterResponseModel> returnData = customDashboardService.getParameterListByWidgetConfig(widgetConfigId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }


    @PostMapping(value = "/getComputationalSubjectList", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getComputationalSubjectList(@RequestBody CustomDashboardNeTypeModel message) {

        try {
            List<ComputationalSubjectResponseModel> returnData = customDashboardService.getComputationalSubjectList(message.getParameterId(), message.getNeTypeList());
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }


    @PostMapping(value = "/getDeviceDetailByMultipleNeType", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getDeviceDetailByMultipleNeType(@RequestBody CustomDashboardNeTypeModel message) {

        try {
            List<NeDetailResponseInfoModel> returnData = customDashboardService.getDeviceDetailByMultipleNeType(message.getNeTypeList());
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/updateWidgetRefreshRate/{dashboardId}/{widgetId}/{refreshRate}")
    public ResponseEntity<?> updateWidgetRefreshRate(@PathVariable String dashboardId, @PathVariable String widgetId, @PathVariable String refreshRate) {

        try {
            List<ResponseInfoModel> returnData = customDashboardService.updateWidgetRefreshRate(dashboardId, widgetId, refreshRate);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/deleteCustomDashboard/{dashboardId}")
    public ResponseEntity<?> deleteCustomDashboard(@PathVariable String dashboardId) {

        try {
            ResponseModel responseModel = customDashboardService.deleteCustomDashboard(dashboardId);
            return ResponseEntity.ok(responseModel);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDurationList")
    public ResponseEntity<?> getDurationList() {

        try {
            List<NmsDurationConfig> returnData = customDashboardService.getDurationList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getRefreshRateList")
    public ResponseEntity<?> getRefreshRateList() {

        try {
            List<NmsRefreshConfig> returnData = customDashboardService.getRefreshRateList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCustomDashboardList")
    public ResponseEntity<?> getCustomDashboardList() {

        try {
            List<CustomDashboard> returnData = customDashboardService.getCustomDashboardList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/setDefaultCustomDashboard/{dashboardId}")
    public ResponseEntity<?> setDefaultCustomDashboard(@PathVariable String dashboardId) {

        try {
            ResponseModel returnData = customDashboardService.setDefaultCustomDashboard(dashboardId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
