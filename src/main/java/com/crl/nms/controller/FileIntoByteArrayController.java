package com.crl.nms.controller;

import com.crl.nms.model.FileRequest;
import com.crl.nms.services.FileIntoByteArrayService;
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
@RequestMapping("/NMS_UI_SERVICE/fileUpload")
public class FileIntoByteArrayController {

    @Autowired
    FileIntoByteArrayService service;

    @PostMapping(value = "/uploadFileToConvert", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> uploadFile(@RequestBody FileRequest fileRequest) {

        try {
            service.uploadFile(fileRequest.getInputFileUrl(),fileRequest.getOutputFileUrl());
            return ResponseEntity.ok(MessageStringConstants.FILE_UPLOADED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
