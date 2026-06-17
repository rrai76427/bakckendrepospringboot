package com.crl.nms.controller;

import com.crl.nms.model.*;
import com.crl.nms.services.DeviceDashboardService;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * @author Sneha Prajapati
 */

@RestController
@RequestMapping("/NMS_UI_SERVICE/deviceDashboard")
public class DeviceDashboardController {

    @Autowired
    DeviceDashboardService deviceDashboardService;

    @PostMapping(value = "/getRAMLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getRAMLineChartBetweenDate(@RequestBody DateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getRAMLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getCPULineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getCPULineChartBetweenDate(@RequestBody DateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getCPULineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getCPULineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getCPULineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getCPULineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getRAMLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getRAMLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getRAMLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCpuUtilSwitchInfo/{neKey}")
    public ResponseEntity<?> getCpuUtilSwitchInfo(@PathVariable String neKey) {

        try {
            SwitchCpuAndRamModel returnData = deviceDashboardService.getCpuUtilSwitchInfo(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getRamUtilSwitchInfo/{neKey}")
    public ResponseEntity<?> getRamUtilSwitchInfo(@PathVariable String neKey) {

        try {
            SwitchCpuAndRamModel returnData = deviceDashboardService.getRamUtilSwitchInfo(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNeKeyPerfIfTable/{neKey}")
    public ResponseEntity<?> getNeKeyPerfIfTable(@PathVariable String neKey) {

        try {
            List<NmsperfIftableVO> returnData = deviceDashboardService.getNeKeyPerfIfTable(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getInterfaceChartDetail", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getInterfaceChartDetail(@RequestBody InterfaceChart neObj) {

        try {

            LineChartVO returnData = deviceDashboardService.getInterfaceChartDetail(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getInterfaceDetail/{neKey}")
    public ResponseEntity<?> getInterfaceDetail(@PathVariable String neKey) {

        try {
            List<InterfaceDetail> returnData = deviceDashboardService.getSNMPDetailType();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getPortDetail/{neKey}")
    public ResponseEntity<?> getPortDetail(@PathVariable String neKey) {

        try {
            List<SnmpTypeModel> returnData = deviceDashboardService.getPortDetail(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getSnmpDetails/{neKey}")
    public ResponseEntity<?> getSnmpDetails(@PathVariable String neKey) {

        try {
            InfoDataVO returnData = deviceDashboardService.getSnmpDetails(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCpuUtilInfoPage/{neKey}/{pageNo}/{totalItem}")
    public ResponseEntity<?> getCpuUtilInfo(@PathVariable String neKey, @PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            CPUDataVO returnData = deviceDashboardService.getCpuUtilInfoPage(neKey, pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getRamUtilInfoPage/{neKey}/{pageNo}/{totalItem}")
    public ResponseEntity<?> getRamUtilInfo(@PathVariable String neKey, @PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            RamDataVO returnData = deviceDashboardService.getRamUtilInfoPage(neKey, pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getHddUtilInfoPage/{neKey}/{pageNo}/{totalItem}")
    public ResponseEntity<?> getHddUtilInfoPage(@PathVariable String neKey, @PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            HddUtilInfoVO returnData = deviceDashboardService.getHddUtilInfoPage(neKey, pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCpuUtilInfo/{neKey}")
    public ResponseEntity<?> getCpuUtilInfo(@PathVariable String neKey) {

        try {
            CPUDataVO returnData = deviceDashboardService.getCpuUtilInfo(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }


    @GetMapping("/getCpuUtilInfo10Elements")
    public ResponseEntity<?> getCpuUtilInfo10Elements() {

        try {
            CPUDataVO returnData = deviceDashboardService.getCpuUtilInfo10Elements();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCurrentCpuUtilization/{neKey}")
    public ResponseEntity<?> getCurrentCpuUtilization(@PathVariable String neKey) {

        try {
            Map<String, Object> returnData = deviceDashboardService.getCurrentCpuUtilization(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCurrentRamUtilization/{neKey}")
    public ResponseEntity<?> getCurrentRamUtilization(@PathVariable String neKey) {

        try {
            Map<String, Object> returnData = deviceDashboardService.getCurrentRamUtilization(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getProcessInstalledListByDevice/{neKey}")
    public ResponseEntity<?> getProcessInstalledListByDevice(@PathVariable String neKey) {
        return deviceDashboardService.getProcessInstalledListByDevice(neKey);
    }

    @GetMapping("/getRamUtilInfo/{neKey}")
    public ResponseEntity<?> getRamUtilInfo(@PathVariable String neKey) {

        try {
            RamDataVO returnData = deviceDashboardService.getRamUtilInfo(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getRamUtilInfo10Elements")
    public ResponseEntity<?> getRamUtilInfo10Elements() {

        try {
            RamDataVO returnData = deviceDashboardService.getRamUtilInfo10Elements();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getHddUtilInfo/{neKey}")
    public ResponseEntity<?> getHddUtilInfo(@PathVariable String neKey) {

        try {
            HddUtilInfoVO returnData = deviceDashboardService.getHddUtilInfo(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getHddUtilInfo10Elements")
    public ResponseEntity<?> getHddUtilInfo10Elements() {

        try {
            HddUtilInfoVO returnData = deviceDashboardService.getHddUtilInfo10Elements();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceSidebarPieData")
    public ResponseEntity<?> getDeviceSidebarPieData() {

        try {
            Map<String, Object> returnData = deviceDashboardService.getDeviceSidebarPieData();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceSidebarHorizontalData")
    public ResponseEntity<?> getDeviceSidebarHorizontalData() {

        try {
            Map<String, Object> returnData = deviceDashboardService.getDeviceSidebarHorizontalData();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getAlarmPieChartDataByDevice/{neKey}")
    public ResponseEntity<?> getAlarmPieChartDataByDevice(@PathVariable String neKey) {

        try {
            Map<String, Object> returnData = deviceDashboardService.getAlarmPieChartDataByDevice(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfAdminStatusLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfAdminStatusLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfAdminStatusLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfAdminStatusLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfAdminStatusLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfAdminStatusLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfIndexLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfIndexLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfIndexLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfIndexLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfIndexLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfIndexLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfInDiscardsLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfInDiscardsLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfInDiscardsLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfInDiscardsLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfInDiscardsLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfInDiscardsLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfInErrorsLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfInErrorsLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfInErrorsLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfInErrorsLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfInErrorsLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfInErrorsLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfInNUcastPktsLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfInNUcastPktsLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfInNUcastPktsLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfInNUcastPktsLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfInNUcastPktsLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfInNUcastPktsLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfInOctetsLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfInOctetsLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfInOctetsLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfInOctetsLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfInOctetsLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfInOctetsLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfInUcastPktsLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfInUcastPktsLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfInUcastPktsLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfInUcastPktsLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfInUcastPktsLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfInUcastPktsLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfInUnknownProtosLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfInUnknownProtosLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfInUnknownProtosLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfInUnknownProtosLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfInUnknownProtosLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfInUnknownProtosLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfLastChangeLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfLastChangeLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfLastChangeLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfLastChangeLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfLastChangeLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfLastChangeLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfMtuLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfMtuLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfMtuLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfMtuLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfMtuLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfMtuLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOperStatusLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOperStatusLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOperStatusLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOperStatusLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOperStatusLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOperStatusLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOutDiscardsLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOutDiscardsLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOutDiscardsLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOutDiscardsLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOutDiscardsLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOutDiscardsLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOutErrorsLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOutErrorsLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOutErrorsLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOutErrorsLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOutErrorsLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOutErrorsLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOutNUcastPktsLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOutNUcastPktsLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOutNUcastPktsLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOutNUcastPktsLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOutNUcastPktsLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOutNUcastPktsLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOutOctetsLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOutOctetsLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOutOctetsLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOutOctetsLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOutOctetsLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOutOctetsLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOutQlenLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOutQlenLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOutQlenLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOutQlenLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOutQlenLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOutQlenLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOutUcastPktsLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOutUcastPktsLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOutUcastPktsLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfOutUcastPktsLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfOutUcastPktsLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfOutUcastPktsLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfSpeedLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfSpeedLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfSpeedLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfSpeedLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfSpeedLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfSpeedLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfTypeLineChartSpecificDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfTypeLineChartSpecificDate(@RequestBody SpecificDateModel neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfTypeLineChartSpecificDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getIfTypeLineChartBetweenDate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getIfTypeLineChartBetweenDate(@RequestBody InterfaceChart neObj) {

        try {
            LineChartVO returnData = deviceDashboardService.getIfTypeLineChartBetweenDate(neObj);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/getCurrentHddUtilization/{neKey}")
    public ResponseEntity<?> getDetailedCurrentHddUtilization(@PathVariable String neKey) {
        try {
            return ResponseEntity.ok(deviceDashboardService.getDetailedCurrentHddUtilization(neKey));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }
}
