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
@RequestMapping("/NMS_UI_SERVICE/user/menu")
public class SysRoleMenuConfigController {

    @Autowired
    SysRoleService sysRoleService;

    @GetMapping("/getConfig/{role}")
    public ResponseEntity<?> getSysRoleMenuConfigByRole(@PathVariable String role) {

        var res = new GenericResponse<JsonNode>();
        try {
            var returnData = sysRoleService.getSysRoleMenuByRole(role);
            if (returnData == null) {
                throw new Exception(MessageStringConstants.ROLE_DOES_NOT_EXIST);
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
    public ResponseEntity<?> postSysRoleMenuConfigByRole(@RequestBody SysRoleMenuConfigModel req) {

        var res = new GenericResponse<JsonNode>();
        try {
            var returnData = sysRoleService.addSysRoleMenu(req);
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
    public ResponseEntity<?> updateSysRoleMenuConfigByRole(@RequestBody SysRoleMenuConfigModel req) {

        var res = new GenericResponse<JsonNode>();
        try {
            if (req.getRole() == null) {
                throw new Exception(MessageStringConstants.ROLE_NOT_GIVEN);
            }
            var returnData = sysRoleService.updateSysRoleMenuByRole(req);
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

    @DeleteMapping("/deleteConfig/{role}")
    public ResponseEntity<?> deleteSysRoleMenuConfigByRole(@PathVariable String role) {

        var res = new GenericResponse<JsonNode>();
        try {
            var returnData = sysRoleService.deleteSysRoleMenuByRole(role);
            if (returnData == null) {
                throw new Exception(MessageStringConstants.ROLE_DOES_NOT_EXIST);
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
