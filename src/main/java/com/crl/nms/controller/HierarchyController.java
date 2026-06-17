package com.crl.nms.controller;

import com.crl.nms.databases.Hierarchy;
import com.crl.nms.model.HierarchyConfigModel;
import com.crl.nms.model.ResponseModel;
import com.crl.nms.model.HierarchyCreationRequest;
import com.crl.nms.services.HierarchyService;
import com.crl.nms.utility.MessageStringConstants;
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
@RequestMapping("/NMS_UI_SERVICE/hierarchy")
public class HierarchyController {

    @Autowired
    HierarchyService hierarchyService;

    @PostMapping(value = "/createHierarchy", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> createHierarchy(@RequestBody HierarchyConfigModel message) {

        try {
            ResponseModel returnData = hierarchyService.createHierarchy(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/updateHierarchy", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateHierarchy(@RequestBody HierarchyConfigModel message) {

        try {
            ResponseModel returnData = hierarchyService.updateHierarchy(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/deleteHierarchy/{hierarchyId}")
    public ResponseEntity<?> deleteHierarchy(@PathVariable String hierarchyId) {

        try {
            ResponseModel responseModel = hierarchyService.deleteHierarchy(hierarchyId);
            return ResponseEntity.ok(responseModel);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getHierarchyList")
    public ResponseEntity<?> getHierarchyList() {

        try {
            List<Hierarchy> returnData = hierarchyService.getHierarchyList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/setDefaultHierarchy/{hierarchyId}")
    public ResponseEntity<?> setDefaultHierarchy(@PathVariable String hierarchyId) {

        try {
            ResponseModel returnData = hierarchyService.setDefaultHierarchy(hierarchyId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/treeHierarchy")
    public ResponseEntity<?> treeHierarchy() {

        try {
            String returnData = hierarchyService.treeHierarchy();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/saveHierarchy")
    public ResponseEntity<?> saveHierarchy(@RequestBody HierarchyCreationRequest request) {

        try {
            return ResponseEntity.ok(hierarchyService.saveHierarchy(request));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
        }
    }
}
