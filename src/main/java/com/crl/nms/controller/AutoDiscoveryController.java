package com.crl.nms.controller;

import com.crl.nms.services.KafkaMessage;
import com.crl.nms.utility.MessageStringConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Sneha Prajapati
 */
@RestController
@RequestMapping("/NMS_UI_SERVICE/autoDiscovery")
public class AutoDiscoveryController {

    @Autowired
    KafkaMessage kafkaMessage;

    @PostMapping(value = "/startAutoDiscovery", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> startAutoDiscovery(@RequestBody Object message) {

        Map<String, Object> returnMap = new HashMap<>();
        try {
            kafkaMessage.sendMsgToAutoDiscovery(message);
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            returnMap.put(MessageStringConstants.REMARK, MessageStringConstants.KAFKA_PUBLISH);
            return ResponseEntity.ok(returnMap);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            returnMap.put(MessageStringConstants.DATA, null);
            returnMap.put(MessageStringConstants.TYPE, MessageStringConstants.FAILED);
            returnMap.put(MessageStringConstants.REMARK, errorMessage);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(returnMap);
        }
    }
}
