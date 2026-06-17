package com.crl.nms.controller;

import com.crl.nms.databases.NmsEnterpriseInfoPK;
import com.crl.nms.databases.NmsTrapConfigurationPK;
import com.crl.nms.databases.NmsTrapRepositoryPK;
import com.crl.nms.messages.TrapConfigurationPojo;
import com.crl.nms.model.FetchingTemplateModel;
import com.crl.nms.model.FilterTrapConfigurationRequestModel;
import com.crl.nms.model.NmsEnterpriseInfoPOJO;
import com.crl.nms.model.TrapAlarmIdModel;
import com.crl.nms.services.TrapService;
import com.crl.nms.utility.MessageStringConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 *
 * @author Sneha Prajapati
 */
@RestController
@RequestMapping("/NMS_UI_SERVICE/trap")
public class TrapController {

    @Autowired
    TrapService trapService;

    @PostMapping(value = "/getFilteredTrapConfigurationList", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getFilteredTrapConfigurationList(@RequestBody FilterTrapConfigurationRequestModel message) {

        try {
            FetchingTemplateModel<?> returnData = trapService.getFilteredTrapConfigurationList(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getTrapOid")
    public ResponseEntity<?> getTrapOid() {

        try {
            Map<String, Object> returnData = trapService.getTrapOid();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getAlarmId")
    public ResponseEntity<?> getAlarmId() {

        try {
            Map<String, Object> returnData = trapService.getAlarmId();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getTrapRepositoryByAlarmId", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getTrapRepositoryByAlarmId(@RequestBody TrapAlarmIdModel message) {

        try {
            Map<String, Object> returnData = trapService.getTrapRepositoryByAlarmId(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getTrapRepositoryByKey", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getTrapRepositoryByKey(@RequestBody NmsTrapRepositoryPK message) {

        try {
            Map<String, Object> returnData = trapService.getTrapRepositoryByKey(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/submitTrapConfiguration", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitTrapConfiguration(@RequestBody TrapConfigurationPojo message) {

        try {
            Map<String, Object> returnData = trapService.submitTrapConfiguration(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/editTrapConfiguration", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> editTrapConfiguration(@RequestBody TrapConfigurationPojo message) {

        try {
            Map<String, Object> returnData = trapService.editTrapConfiguration(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/deleteTrapConfiguration", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> deleteTrapConfiguration(@RequestBody NmsTrapConfigurationPK message) {

        try {
            Map<String, Object> returnData = trapService.deleteTrapConfiguration(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/submitEnterpriseInfo", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitEnterpriseInfo(@RequestBody NmsEnterpriseInfoPOJO message) {

        try {
            Map<String, Object> returnData = trapService.submitEnterpriseInfo(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/editEnterpriseInfo", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> editEnterpriseInfo(@RequestBody NmsEnterpriseInfoPOJO message) {

        try {
            Map<String, Object> returnData = trapService.editEnterpriseInfo(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/deleteEnterpriseInfo", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> deleteEnterpriseInfo(@RequestBody NmsEnterpriseInfoPK message) {

        try {
            Map<String, Object> returnData = trapService.deleteEnterpriseInfo(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getEnterpriseInfoList")
    public ResponseEntity<?> getEnterpriseInfoList() {

        try {
            Map<String, Object> returnData = trapService.getEnterpriseInfoList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
