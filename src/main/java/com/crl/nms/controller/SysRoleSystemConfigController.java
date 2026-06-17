package com.crl.nms.controller;

import com.crl.nms.model.*;
import com.crl.nms.services.SysRoleService;
import com.crl.nms.utility.MessageStringConstants;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author Satwik Anmol
 */

@RestController
@RequestMapping("/NMS_UI_SERVICE/user/system")
public class SysRoleSystemConfigController {

    @Autowired
    SysRoleService sysRoleService;

    @GetMapping("/getConfig/{userId}")
    public ResponseEntity<?> getConfigByUserId(@PathVariable Integer userId) {

        var res = new GenericResponse<JsonNode>();
        try {
            var returnData = sysRoleService.getSysRoleSystemByUserId(userId);
            if (returnData == null) {
                throw new Exception(MessageStringConstants.USER_ID_DOES_NOT_EXIST);
            }
            res.setType(MessageStringConstants.SUCCESS);
            res.setRemarks(MessageStringConstants.DATA_FETCHED);
            res.setData(returnData);
            return ResponseEntity.ok(res);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            res.setType(MessageStringConstants.FAILED);
            res.setRemarks(errorMessage);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
        }
    }

    @PostMapping("/addConfig/")
    public ResponseEntity<?> postConfig(@RequestBody SysRoleSystemConfigModel req) {

        var res = new GenericResponse<JsonNode>();
        try {
            var returnData = sysRoleService.addSysRoleSystem(req);
            res.setType(MessageStringConstants.SUCCESS);
            res.setRemarks(MessageStringConstants.DATA_ADDED);
            res.setData(returnData);
            return ResponseEntity.ok(res);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            res.setType(MessageStringConstants.FAILED);
            res.setRemarks(errorMessage);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
        }
    }

    @PutMapping("/updateConfig/")
    public ResponseEntity<?> updateConfigByUserId(@RequestBody SysRoleSystemConfigModel req) {

        var res = new GenericResponse<JsonNode>();
        try {
            if (req.getUserId() == null) {
                throw new Exception(MessageStringConstants.USER_ID_NOT_GIVEN);
            }
            var returnData = sysRoleService.updateSysRoleSystemByUserId(req);
            if (returnData == null) {
                throw new Exception(MessageStringConstants.USER_ID_DOES_NOT_EXIST);
            }
            res.setType(MessageStringConstants.SUCCESS);
            res.setRemarks(MessageStringConstants.DATA_UPDATED);
            res.setData(returnData);
            return ResponseEntity.ok(res);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            res.setType(MessageStringConstants.FAILED);
            res.setRemarks(errorMessage);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
        }
    }

    @DeleteMapping("/deleteConfig/{userId}")
    public ResponseEntity<?> deleteConfigByUserId(@PathVariable Integer userId) {

        var res = new GenericResponse<JsonNode>();
        try {
            var returnData = sysRoleService.deleteSysRoleSystemByUserId(userId);
            if (returnData == null) {
                throw new Exception(MessageStringConstants.USER_ID_DOES_NOT_EXIST);
            }
            res.setType(MessageStringConstants.SUCCESS);
            res.setRemarks(MessageStringConstants.DATA_DELETED);
            res.setData(returnData);
            return ResponseEntity.ok(res);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            res.setType(MessageStringConstants.FAILED);
            res.setRemarks(errorMessage);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
        }
    }
}
