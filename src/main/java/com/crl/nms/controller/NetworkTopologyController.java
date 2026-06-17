package com.crl.nms.controller;

import com.crl.nms.model.GroupTopologyRequestModel;
import com.crl.nms.model.ResponseModel;
import com.crl.nms.services.NetworkTopologyService;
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
@RequestMapping("/NMS_UI_SERVICE/networkTopology")
public class NetworkTopologyController {

    @Autowired
    NetworkTopologyService networkTopologyService;

    @PostMapping(value = "/addGroup", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> addGroup(@RequestBody GroupTopologyRequestModel message) {

        try {
            ResponseModel returnData = networkTopologyService.addGroup(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getDetail/{groupId}")
    public ResponseEntity<?> getDetail(@PathVariable String groupId) {

        try {
            Map<String, Object> returnData = networkTopologyService.getDetail(Integer.parseInt(groupId));
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/deleteGroup/{groupId}")
    public ResponseEntity<?> deleteGroup(@PathVariable String groupId) {

        try {
            ResponseModel responseModel = networkTopologyService.deleteGroup(Integer.parseInt(groupId));
            return ResponseEntity.ok(responseModel);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
