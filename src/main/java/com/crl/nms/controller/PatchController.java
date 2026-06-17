package com.crl.nms.controller;

import com.crl.nms.repository.NmsNeDetailRepo;
import com.crl.nms.repository.NmsPatchDeploymentInfoRepo;
import com.crl.nms.repository.NmsPatchInfoRepo;
import com.crl.nms.services.PatchService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @author satwik
 */
@RestController
@RequestMapping("/NMS_UI_SERVICE/patch")
public class PatchController {

   @Autowired
   PatchService service;


   @GetMapping(value = "/getPatchList")
   public ResponseEntity<?> getPatchList() {
      try {
         return ResponseEntity.ok(service.getPatchList());
      } catch (Exception ex) {
         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
      }
   }

   @GetMapping(value = "/getPatchDeploymentList")
   public ResponseEntity<?> getPatchDeploymentList() {
      try {
         return ResponseEntity.ok(service.getPatchDeploymentList());
      } catch (Exception ex) {
         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
      }
   }

   @GetMapping(value = "/getPatchDeploymentInfo/{patchId}")
   public ResponseEntity<?> retrieveById(@PathVariable Long patchId) {
      try {
         return ResponseEntity.ok(service.getPatchDeploymentInfoById(patchId));
      } catch (Exception ex) {
         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
      }
   }
}
