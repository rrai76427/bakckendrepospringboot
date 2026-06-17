package com.crl.nms.controller;

import com.crl.nms.databases.LinkStatusEnum;
import com.crl.nms.databases.TopologyGroup;
import com.crl.nms.model.*;
import com.crl.nms.services.GeneralDashboardService;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.*;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Sneha Prajapati
 */
@RestController
@RequestMapping("/NMS_UI_SERVICE/generalDashboard")
public class GeneralDashboardController {

    @Autowired
    GeneralDashboardService dashboardService;


    @GetMapping("/getDeviceDownStatusAuto")
    public ResponseEntity<?> getDeviceDownStatusAuto() {

        try {
            List<NeTypeStatusCountVO> returnData = dashboardService.getDeviceDownStatusAuto();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceDownStatusAutoNodeDash/{nodeId}")
    public ResponseEntity<?> getDeviceDownStatusAutoNodeDash(@PathVariable String nodeId) {

        try {
            List<List<Object>> returnData = dashboardService.getDeviceDownStatusAutoNodeDash(nodeId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceStatusBarChart/{neType}")
    public ResponseEntity<?> getDeviceStatusBarChart(@PathVariable String neType) {

        try {
            BarChartDownVOList returnData = dashboardService.getDeviceStatusBarChart(neType);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceStatusBarChartNodeDash/{neType}/{nodeId}")
    public ResponseEntity<?> getDeviceStatusBarChartNodeDash(@PathVariable String neType, @PathVariable String nodeId) {

        try {
            BarChartDownVOList returnData = dashboardService.getDeviceStatusBarChartNodeDash(neType, nodeId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceStatusDashByStatus/{neType}/{status}")
    public ResponseEntity<?> getDeviceStatusDashByStatus(@PathVariable String neType, @PathVariable String status) {

        try {
            DeviceDashboardDataVO returnData = dashboardService.getDeviceStatusDashByStatus(neType, status);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceDownDetailedChartOthers")
    public ResponseEntity<?> getDeviceDownDetailedChartOthers() {

        try {
            BarChartDownVOList returnData = dashboardService.getDeviceDownDetailedChartOthers();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceStatusDashOthers/{status}")
    public ResponseEntity<?> getDeviceStatusDashOthers(@PathVariable String status) {

        try {
            DeviceDashboardDataVO returnData = dashboardService.getDeviceStatusDashOthers(status);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNodeId")
    public ResponseEntity<?> getNodeId() {

        try {
            Map<String, String> returnData = dashboardService.getNodeId();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/checkSwitchNekey/{destNeKey}/{destPort}")
    public ResponseEntity<?> checkSwitchNekey(@PathVariable String destNeKey, @PathVariable String destPort) {

        try {
            String returnData = dashboardService.checkSwitchNeKey(destNeKey, destPort);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDevicePorts/{neKey}")
    public ResponseEntity<?> getDevicePorts(@PathVariable String neKey) {

        try {
            Map<String, String> returnData = dashboardService.getDevicePorts(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceListDash")
    public ResponseEntity<?> getDeviceListDash() {

        try {
            DeviceDashboardDataVO returnData = dashboardService.getDeviceListDash();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceListNodeDashByNeType/{neType}/{nodeId}")
    public ResponseEntity<?> getDeviceListNodeDashByNeType(@PathVariable String neType, @PathVariable String nodeId) {

        try {
            DeviceDashboardDataVO returnData = dashboardService.getDeviceListNodeDashByNeType(neType, nodeId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceDownChart")
    public ResponseEntity<?> getDeviceDownChart() {

        try {
            List<DonutChartVO> returnData = dashboardService.getDeviceDownChart();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceDownDonut")
    public ResponseEntity<?> getDeviceDownDonut() {

        try {
            List<List<Object>> returnData = dashboardService.getDeviceDownDonut();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNodeStatusDonut")
    public ResponseEntity<?> getNodeStatusDonut() {

        try {
            List<List<Object>> returnData = dashboardService.getNodeStatusDonut();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCpuUtilGraph/{neKey}")
    public ResponseEntity<?> getCpuUtilGraph(@PathVariable String neKey) {

        try {
            List<float[]> returnData = dashboardService.getCpuUtilGraph(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getRamUtilGraph/{neKey}")
    public ResponseEntity<?> getRamUtilGraph(@PathVariable String neKey) {

        try {
            List<float[]> returnData = dashboardService.getRamUtilGraph(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceToolTip/{Id}")
    public ResponseEntity<?> getDeviceToolTip(@PathVariable String Id) {

        try {
            DashToolTipVO returnData = dashboardService.getDeviceToolTip(Id);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getTop10CpuUtil")
    public ResponseEntity<?> getTop10CpuUtil() {

        try {
            StackChartDataVO returnData = dashboardService.getTop10CpuUtil();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getTop10RamUtil")
    public ResponseEntity<?> getTop10RamUtil() {

        try {
            StackChartDataVO returnData = dashboardService.getTop10RamUtil();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getTop10DeviceDown")
    public ResponseEntity<?> getTop10DeviceDown() {

        try {
            DashboardDataVO returnData = dashboardService.getTop10DeviceDown();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getTop10AppDown")
    public ResponseEntity<?> getTop10AppDown() {

        try {
            List<List<Object>> returnData = dashboardService.getTop10AppDown();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getInformativeAlerts/{neKey}")
    public ResponseEntity<?> getInformativeAlerts(@PathVariable String neKey) {

        try {
            InformativeViewDataVO returnData = dashboardService.getInformativeAlerts(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getISSnmpStatusByType/{neType}/{neKey}")
    public ResponseEntity<?> getISSnmpStatusByType(@PathVariable String neType, @PathVariable String neKey) {

        try {
            InfoVO returnData = dashboardService.getISSnmpStatusByType(neType, neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/addLinkSubmit", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> addLinkSubmit(@RequestBody AddLink object) {

        try {
            dashboardService.addLinkSubmit(object);
            return new ResponseEntity<>(HttpStatus.CREATED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDestDevicePorts/{destNeKey}")
    public ResponseEntity<?> getDestDevicePorts(@PathVariable String destNeKey) {

        try {
            Map<String, String> returnData = dashboardService.getDestDevicePorts(destNeKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceListOthersDash")
    public ResponseEntity<?> getDeviceListOthersDash() {

        try {
            DeviceDashboardDataVO returnData = dashboardService.getDeviceListOthersDash();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNodeStatusDetailsbyHealth/{type}")
    public ResponseEntity<?> getNodeStatusDetailsbyHealth(@PathVariable String type) {

        try {
            NodeHealthDataVO returnData = dashboardService.getNodeStatusDetailsByHealth(type);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceListDashByNeTypebyStatus/{neType}")
    public ResponseEntity<?> getDeviceListDashByNeTypebyStatus(@PathVariable String neType) {

        try {
            DeviceDashboardDataVO returnData = dashboardService.getDeviceListDashByNeTypeByStatus(neType);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getDownProcessList", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getDownProcessList(@RequestBody AddProcess process) {

        try {
            NeProcessDetailsDataVO returnData = dashboardService.getDownProcessList(process);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceListDashbyStatus/{neStatus}")
    public ResponseEntity<?> getDeviceListDashbyStatus(@PathVariable String neStatus) {

        try {
            DeviceDashboardDataVO returnData = dashboardService.getDeviceListDashByStatus(neStatus);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getRamUtilLineChart/{neKey}")
    public ResponseEntity<?> getRamUtilLineChart(@PathVariable String neKey) {

        try {
            LineChartVO returnData = dashboardService.getRamUtilLineChart(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCPUUtilLineChart/{neKey}")
    public ResponseEntity<?> getCPUUtilLineChart(@PathVariable String neKey) {

        try {
            LineChartVO returnData = dashboardService.getCPUUtilLineChart(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/updateCPUUtilLineChart/{neKey}")
    public ResponseEntity<?> updateCPUUtilLineChart(@PathVariable String neKey) {

        try {
            LineChartVO returnData = dashboardService.updateCPUUtilLineChart(neKey);
            if (returnData != null) {
                return new ResponseEntity<>(returnData, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/updateRAMUtilLineChart/{neKey}")
    public ResponseEntity<?> updateRAMUtilLineChart(@PathVariable String neKey) {

        try {
            LineChartVO returnData = dashboardService.updateRAMUtilLineChart(neKey);
            if (returnData != null) {
                return new ResponseEntity<>(returnData, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getHDDStackChart/{neKey}")
    public ResponseEntity<?> getHDDStackChart(@PathVariable String neKey) {

        try {
            StackChart3DDataVO returnData = dashboardService.getHDDStackChart(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCriticalProcInfo/{neKey}")
    public ResponseEntity<?> getCriticalProcInfo(@PathVariable String neKey) {

        try {
            ProcInfoVO returnData = dashboardService.getCriticalProcessInfo(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getUserProcInfo/{neKey}")
    public ResponseEntity<?> getUserProcInfo(@PathVariable String neKey) {

        try {
            ProcInfoVO returnData = dashboardService.getUserProcessInfo(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNeDetailGroupName")
    public ResponseEntity<?> getNeDetailGroupName() {

        try {
            Map<Integer, String> returnData = dashboardService.getNeDetailGroupName();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/setNeDetailGroupName", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> setNeDetailGroupName(@RequestBody List<NeDetailGroupModel> neObj) {

        try {
            for(NeDetailGroupModel neDetailGroupModel : neObj) {
                dashboardService.setNeDetailGroupName(neDetailGroupModel);
            }
            return ResponseEntity.ok(MessageStringConstants.SUBMITTED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/updateNeDetailGroupName", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateNeDetailGroupName(@RequestBody List<NeDetailGroupModel> neObj) {

        try {
            for(NeDetailGroupModel neDetailGroupModel : neObj) {
                dashboardService.updateNeDetailGroupName(neDetailGroupModel);
            }
            return ResponseEntity.ok("SUBMITTED");
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getTopologyGroup/{groupName}")
    public ResponseEntity<?> getTopologyGroup(@PathVariable String groupName) {

        try {
            TopologyGroup returnData = dashboardService.getTopologyGroup(groupName);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getAllTopologyGroup")
    public ResponseEntity<?> getAllTopologyGroup() {

        try {
            List<TopologyGroup> returnData = dashboardService.getAllTopologyGroup();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }


    @GetMapping("/getDeviceType")
    public ResponseEntity<?> getDeviceType() {

        try {
            Map<String, String> returnData = dashboardService.getDeviceType();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceList")
    public ResponseEntity<?> getDeviceList() {

        try {
            DeviceDashboardDataVO returnData = dashboardService.getDeviceList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceDetails/{neKey}")
    public ResponseEntity<?> getDeviceDetails(@PathVariable String neKey) {

        try {
            AddDeviceModel returnData = dashboardService.getDeviceDetails(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceServerType")
    public ResponseEntity<?> getDeviceServerType() {

        try {
            Map<String, String> returnData = dashboardService.getDeviceServerType();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNMSStatus")
    public ResponseEntity<?> getNMSStatus() {

        try {
            String returnData = dashboardService.getNMSStatus();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNMSClientStatus/{neKey}")
    public ResponseEntity<?> getNMSClientStatus(@PathVariable String neKey) {

        try {
            String returnData = dashboardService.getNMSClientStatus(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCriticalServerList")
    public ResponseEntity<?> getCriticalServerList() {

        try {
            DeviceDashboardDataVO returnData = dashboardService.getCriticalServerList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCriticalServerExists/{neKey}")
    public ResponseEntity<?> getCriticalServerExists(@PathVariable String neKey) {

        try {
            String returnData = dashboardService.getCriticalServerExists(neKey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceNameByType/{deviceType}")
    public ResponseEntity<?> getDeviceNameByType(@PathVariable String deviceType) {

        try {
            Map<String, String> returnData = dashboardService.getDeviceNameByType(deviceType);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceNameByTypeEMS/{deviceType}")
    public ResponseEntity<?> getDeviceNameByTypeEMS(@PathVariable String deviceType) {

        try {
            Map<String, String> returnData = dashboardService.getDeviceNameByTypeEMS(deviceType);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDeviceDetailsByThreshold/{neKey}/{threshParam}")
    public ResponseEntity<?> getDeviceDetailsByThreshold(@PathVariable String neKey, @PathVariable String threshParam) {

        try {
            AddDeviceModel returnData = dashboardService.getDeviceDetailsByThreshold(neKey, threshParam);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNodeName")
    public ResponseEntity<?> getNodeName() {

        try {
            Map<String, String> returnData = dashboardService.getNodeName();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

//    @GetMapping("/getCSCIVersionDetails")
//    public ResponseEntity<?> getCSCIVersionDetails() {
//
//        try {
//            CSCIVersionDetailsDataVO returnData = dashboardService.getCSCIVersionDetails();
//            return ResponseEntity.ok(returnData);
//        } catch (Exception ex) {
//            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
//        }
//    }

    @GetMapping("/getTemplateType")
    public ResponseEntity<?> getTemplateType() {

        try {
            Map<String, String> returnData = dashboardService.getTemplateType();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNeTypeIndex")
    public ResponseEntity<?> getNeTypeIndex() {

        try {
            Integer index = dashboardService.getNeTypeIndex();
            return ResponseEntity.ok(index);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getLinkEnumList")
    public ResponseEntity<?> getLinkEnumList() {
        try {
            List<LinkStatusEnum> res = dashboardService.getLinkEnumList();
            return ResponseEntity.ok(res);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}