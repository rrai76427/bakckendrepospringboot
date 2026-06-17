package com.crl.nms.controller;

import com.crl.nms.utility.MessageStringConstants;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.crl.nms.services.LineServices;
import java.util.Map;

@RestController
@RequestMapping("/NMS_UI_SERVICE/line")
public class LineController {

    @Autowired
    LineServices lineServices;

    @GetMapping("/getLineDetails")
    public ResponseEntity<?> getLineDetails() {

        try {
            var returnData = lineServices.getLineDetails();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getLineIdList")
    public ResponseEntity<?> getLineIdList() {

        try {
            Map<String, Object> returnData = lineServices.getLineIdList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getLocationCodeByLineId/{lineId}")
    public ResponseEntity<?> getLocationCodeByLineId(@PathVariable Integer lineId) {

        try {
            Map<String, Object> returnData = lineServices.getLocationCodeByLineId(lineId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
