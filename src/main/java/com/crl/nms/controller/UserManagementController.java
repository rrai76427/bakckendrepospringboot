package com.crl.nms.controller;

import com.crl.nms.messages.UserInfo;
import com.crl.nms.messages.UserStatusUpdateRequest;
import com.crl.nms.model.*;
import com.crl.nms.services.SysRoleService;
import com.crl.nms.services.UserManagementService;
import com.crl.nms.utility.MessageStringConstants;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 *
 * @author Sneha Prajapati
 */
@RestController
@RequestMapping("/NMS_UI_SERVICE/userManagement")
public class UserManagementController {
    @Autowired
    UserManagementService userManagementService;

    @Autowired
    SysRoleService sysRoleService;

    @PostMapping(value = "/getUserDetailList", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getUserDetailList (@RequestBody UserRequestModel message) {

        try {
            FetchingTemplateModel<?> returnData = userManagementService.getUserDetailList(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getUserRoleListMap")
    public ResponseEntity<?> getUserRoleListMap() {

        try {
            Map<Integer, String> returnData =  userManagementService.getUserRoleListMap();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getUserRoleList")
    public ResponseEntity<?> getUserRoleList() {

        try {
            Map<String, Object> returnData =  userManagementService.getUserRoleList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }

    }

    @GetMapping("/deleteUser/{userid}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer userid) {

        try {
            String msg=userManagementService.deleteUser(userid);
            return ResponseEntity.ok(msg);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
    @PostMapping(value = "/submitAddNewUser", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitAddNewUser(@RequestBody UserInfo message) {

        try {
            ResponseModel returnData = userManagementService.submitAddNewUser(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/validateOldPassword", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> validateOldPassword(@RequestBody ValidateOldPasswordModel validateOldPasswordModel) {

        try {
            Map<String, Object> returnData = userManagementService.validateOldPassword(validateOldPasswordModel);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/submitPassword", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitPassword(@RequestBody ChangePasswordModel message) {

        try {
            GenericResponse<?> response = userManagementService.submitPassword(message);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/submitEditUser", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitEditUser(@RequestBody EditUserModel message) {

        try {
            ResponseModel returnData = userManagementService.submitEditUser(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/resetPassword", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordModel message) {

        Map<String, Object> res = new HashMap<>();
        String newPassword = "root123";
        try {
            userManagementService.resetPassword(message, newPassword);
            res.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            res.put(MessageStringConstants.REMARK, MessageStringConstants.DEFAULT_PASSWORD + newPassword);
            return ResponseEntity.ok(res);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex;
            res.put(MessageStringConstants.TYPE, MessageStringConstants.FAILED);
            res.put(MessageStringConstants.REMARK, errorMessage);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(res);
        }
    }

    @PostMapping("/updateUserStatus")
    public ResponseEntity<?> updateStatus(@RequestBody UserStatusUpdateRequest request) {
        var response = userManagementService.updateUserStatus(request);
        if (Objects.equals(response.getType(), MessageStringConstants.SUCCESS)) {
            return ResponseEntity.ok(userManagementService.updateUserStatus(request));
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/getSysRoleMenuConfigList")
    public ResponseEntity<?> getSysRoleMenuConfigList() {

        try {
            Map<String, Object> returnData = userManagementService.getSysRoleMenuConfigList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping("/createSysRoleData")
    public ResponseEntity<?> createSysRoleData(@RequestBody SysRoleMenuConfigModel req) {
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

    @PostMapping("/updateSysRoleData")
    public ResponseEntity<?> updateSysRoleData(@RequestBody SysRoleMenuConfigModel req) {
        var res = new GenericResponse<JsonNode>();
        try {
            if (req.getRoleId() == null) {
                throw new Exception(MessageStringConstants.PROVIDE_A_ROLE_ID);
            }
            var returnData = sysRoleService.updateSysRoleMenuByRoleId(req);
            if (returnData == null) {
                throw new Exception(MessageStringConstants.ROLE_ID_DOES_NOT_EXIST);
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

    @GetMapping("/getSystemLocationsList")
    public ResponseEntity<?> getSystemLocationsList() {

        try {
            ResponseModel returnData = userManagementService.getSystemLocationsList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getSystemEnumList")
    public ResponseEntity<?> getSystemEnumList() {

        try {
            Map<String, Object> returnData = userManagementService.getSystemEnumList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/addSystemAttached", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> addSystemAttached(@RequestBody SystemAttachedRequestModel message) {

        try {
            Map<String, Object> returnData = userManagementService.addSystemAttached(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
