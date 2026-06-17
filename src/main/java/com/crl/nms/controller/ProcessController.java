package com.crl.nms.controller;

import com.crl.nms.databases.NmsNeProcesses;
import com.crl.nms.global.Global;
import com.crl.nms.messages.ProcessInfo;
import com.crl.nms.model.AddProcess;
import com.crl.nms.model.Valid;
import com.crl.nms.services.KafkaMessage;
import com.crl.nms.services.ProcessService;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.EmsWebUserVO;
import com.crl.nms.vo.NeProcessDetailsDataVO;
import com.crl.nms.vo.NmsNeProcessesVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Sneha Prajapati
 */

@RestController
@RequestMapping("/NMS_UI_SERVICE/process")
public class ProcessController {

    @Autowired
    ProcessService processService;

    @Autowired
    KafkaMessage kafkaMessage;

    @GetMapping("/getProcessList")
    public ResponseEntity<?> getProcessList() {

        try {
            NeProcessDetailsDataVO returnData = processService.getProcessList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/addProcess", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> processMonitoringAdd(@RequestBody AddProcess message, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if(Global.token_user_map.containsKey(token)){
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            NmsNeProcesses returnData = processService.processMonitoringAdd(message);
            List<NmsNeProcessesVO> lst = new ArrayList<>();
            lst.add(getNmsNeProcess(returnData));
            var processInfo = ProcessInfo.builder()
                    .ipAddress(Global.neKey_nmsNeDetail_map.get(message.getNeKey()).getNeIp())
                    .message_type("ADD_PROCESS")
                    .processes_list(lst)
                    .build();
            kafkaMessage.sendMsgToKafkaAddProcess(processInfo);
            processService.userLogNEProcess(user, message, "Added");
            return ResponseEntity.ok(processInfo);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/editProcess", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> processMonitoring(@RequestBody AddProcess message, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if(Global.token_user_map.containsKey(token)){
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            NmsNeProcesses returnData = processService.processMonitoringEdit(message);
            List<NmsNeProcessesVO> lst = new ArrayList<>();
            lst.add(getNmsNeProcess(returnData));
            var processInfo = ProcessInfo.builder()
                    .ipAddress(Global.neKey_nmsNeDetail_map.get(message.getNeKey()).getNeIp())
                    .message_type("EDIT_PROCESS")
                    .processes_list(lst)
                    .build();
            kafkaMessage.sendMsgToKafkaEditProcess(processInfo);
            processService.userLogNEProcess(user, message, "Edited");
            return ResponseEntity.ok(processInfo);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/deleteProcess", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> processMonitoringDelete(@RequestBody AddProcess message, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if(Global.token_user_map.containsKey(token)){
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            NmsNeProcesses returnData = processService.processMonitoringDelete(message);
            List<NmsNeProcessesVO> lst = new ArrayList<>();
            lst.add(getNmsNeProcess(returnData));
            var processInfo = ProcessInfo.builder()
                    .ipAddress(Global.neKey_nmsNeDetail_map.get(message.getNeKey()).getNeIp())
                    .message_type("DELETE_PROCESS")
                    .processes_list(lst)
                    .build();
            kafkaMessage.sendMsgToKafkaDeleteProcess(processInfo);
            processService.userLogNEProcess(user, message, "Deleted");
            return ResponseEntity.ok(processInfo);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    private NmsNeProcessesVO getNmsNeProcess(NmsNeProcesses object) {

        NmsNeProcessesVO returnData = new NmsNeProcessesVO();
        returnData.setNmsNeProcessesPK(object.getNmsNeProcessesPK());
        returnData.setCpuPercent(object.getCpuPercent());
        returnData.setProcpath(object.getProcpath());
        returnData.setIoreadBytes(object.getIoreadBytes());
        returnData.setIowriteBytes(object.getIowriteBytes());
        returnData.setMemPercent(object.getMemPercent());
        returnData.setProccksum(object.getProccksum());
        returnData.setProcno(object.getProcno());
        returnData.setProcsize(object.getProcsize());
        returnData.setProcstate(object.getProcstate());
        returnData.setProcstatus(object.getProcstatus());
        returnData.setRunDuration(object.getRunDuration());
        return returnData;
    }

    @GetMapping("/validateProcessName/{processName}/{deviceName}")
    public ResponseEntity<?> validateProcessName(@PathVariable String processName, @PathVariable String deviceName) {

        try {
            Valid returnData = processService.validateProcessName(processName, deviceName);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
