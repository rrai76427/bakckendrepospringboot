package com.crl.nms.controller;

import com.crl.nms.databases.EnterpriseSyntaxConfig;
import com.crl.nms.global.Global;
import com.crl.nms.model.*;
import com.crl.nms.services.KafkaMessage;
import com.crl.nms.services.MIBService;
import com.crl.nms.utility.MessageStringConstants;
import com.fasterxml.jackson.databind.JsonNode;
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
@RequestMapping("/NMS_UI_SERVICE/mib")
public class MIBController {

    @Autowired
    MIBService mibService;

    @Autowired
    KafkaMessage kafkaMessage;

    @GetMapping("/getEnterpriseSyntax")
    public ResponseEntity<?> getEnterpriseSyntax() {

        try {
            List<EnterpriseSyntaxConfig> index = mibService.getEnterpriseSyntax();
            return ResponseEntity.ok(index);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/createMIBTemplate", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> createMIBTemplate(@RequestBody TemplateModel message) {

        try {
            ResponseModel returnData = mibService.createMIBTemplate(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getMIBTemplateList")
    public ResponseEntity<?> getMIBTemplateList() {

        try {
            List<TemplatedLinkedTable> index = mibService.getMIBTemplateList();
            return ResponseEntity.ok(index);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getNotLinkedDevice/{templateName}")
    public ResponseEntity<?> getNotLinkedDevice(@PathVariable String templateName) {

        try {
            List<NmsNeDetailModel> index = mibService.getNotLinkedDevice(templateName);
            return ResponseEntity.ok(index);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/submitDeviceToBeLinked", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitDeviceToBeLinked(@RequestBody TemplateDeviceLink message) {

        try {
            List<TemplatedLinkedTable> returnData = mibService.submitDeviceToBeLinked(message);
            kafkaMessage.sendMsgToBackendForLinkAddition(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getMIBDataType")
    public ResponseEntity<?> getMIBDataType() {

        try {
            List<String> mibDataTypeList = new ArrayList<>();
            mibDataTypeList.add(MessageStringConstants.LEAF);
            mibDataTypeList.add(MessageStringConstants.TABLE);
            return ResponseEntity.ok(mibDataTypeList);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @DeleteMapping("/deleteMIBTemplate")
    public ResponseEntity<?> deleteMibTemplateByTemplateName(@RequestBody TemplateModel req){

        var res = new GenericResponse<JsonNode>();
        try {
            if (req.getTemplateName().isEmpty()) {
                throw new Exception(MessageStringConstants.EMPTY_MIB);
            }
            List<Object> dbData =  mibService.deleteMibTemplateByTemplateName(req.getTemplateName());

            if (dbData.isEmpty()) {
                throw new Exception(MessageStringConstants.MIB_NOT_EXISTS);
            }
            res.setType(MessageStringConstants.SUCCESS);
            return ResponseEntity.ok(res);

        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            res.setType(MessageStringConstants.FAILED);
            res.setRemarks(errorMessage);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
        }
    }

    @PutMapping("/editMIBTemplate")
    public ResponseEntity<?> editMibTemplateByTemplateName(@RequestBody TemplateModel req){

        var res = new GenericResponse<JsonNode>();
        try {
            if (req.getTemplateName().isEmpty()) {
                throw new Exception(MessageStringConstants.EMPTY_MIB);
            }
            boolean dataEdited =  mibService.editMibTemplateByTemplateName(req);
            if (!dataEdited) {
                throw new Exception(MessageStringConstants.MIB_NOT_EXISTS);
            }
            kafkaMessage.sendMsgToBackendForMIBEdited(dataEdited);
            res.setType(MessageStringConstants.SUCCESS);
            return ResponseEntity.ok(res);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            res.setType(MessageStringConstants.FAILED);
            res.setRemarks(errorMessage);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
        }
    }

    @GetMapping("/setDefaultEnterprise/{templateName}/{trapOid}/{neType}")
    public ResponseEntity<?> setDefaultEnterprise(@PathVariable String templateName, @PathVariable String trapOid, @PathVariable String neType) {

        try {
            ResponseModel returnData = mibService.setDefaultEnterprise(templateName, trapOid, neType);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/deLinkDeviceMIB", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> deLinkDeviceMIB(@RequestBody TemplateDeviceDeLink message) {

        try {
            List<TemplatedLinkedTable> returnData = mibService.deLinkDeviceMIB(message);
            TemplateDeviceLink templateDeviceLink = new TemplateDeviceLink();
            templateDeviceLink.setTemplateName(message.getTemplateName());
            List<NmsNeDetailModel> neDetailsList = new ArrayList<>();
            for(String neKey : message.getNeKey()){
                NmsNeDetailModel neDetails = new NmsNeDetailModel();
                neDetails.setNeKey(neKey);
                neDetails.setNeIp(Global.neKey_nmsNeDetail_map.get(neKey).getNeIp());
                neDetailsList.add(neDetails);
            }
            templateDeviceLink.setNeDetailsList(neDetailsList);
            kafkaMessage.sendMsgToBackendForDeLinkMIB(templateDeviceLink);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
