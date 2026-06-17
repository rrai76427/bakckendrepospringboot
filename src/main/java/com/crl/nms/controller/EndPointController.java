package com.crl.nms.controller;

import com.crl.nms.model.EndPointCommandModel;
import com.crl.nms.services.EndPointService;
import com.crl.nms.utility.MessageStringConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Sneha Prajapati
 */
@RestController
@RequestMapping("/NMS_UI_SERVICE/endPoint")
public class EndPointController {

    @Autowired
    EndPointService endPointService;

    @PostMapping(value = "/sendCommandToWebSocket", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> sendCommandToWebSocket(@RequestBody EndPointCommandModel message) {

        try {
            endPointService.sendCommandToWebSocket(message);
            return ResponseEntity.ok(MessageStringConstants.SENT);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

}
