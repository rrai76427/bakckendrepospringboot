package com.crl.nms.controller;

import com.crl.nms.databases.GeoMap;
import com.crl.nms.model.GeoMapConfigModel;
import com.crl.nms.model.ResponseModel;
import com.crl.nms.services.GeoMapService;
import com.crl.nms.utility.MessageStringConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 *
 * @author Sneha Prajapati
 */
@RestController
@RequestMapping("/NMS_UI_SERVICE/geoMap")
public class GeoMapController {

    @Autowired
    GeoMapService geoMapService;

    @PostMapping(value = "/createGeoMap", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> createGeoMap(@RequestBody GeoMapConfigModel message) {

        try {
            ResponseModel returnData = geoMapService.createGeoMap(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/updateGeoMap", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateGeoMap(@RequestBody GeoMapConfigModel message) {

        try {
            var returnData = geoMapService.updateGeoMap(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getGeoMapList")
    public ResponseEntity<?> getGeoMapList() {

        try {
            List<GeoMap> returnData = geoMapService.getGeoMapList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/setDefaultGeoMap/{geoMapId}")
    public ResponseEntity<?> setDefaultGeoMap(@PathVariable String geoMapId) {

        try {
            ResponseModel returnData = geoMapService.setDefaultGeoMap(geoMapId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getMarkerDataList")
    public ResponseEntity<?> getMarkerDataList() {

        try {
            var returnData = geoMapService.getMarkerDataList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/deleteGeoMap/{geoMapId}", produces = "application/json")
    public ResponseEntity<?> deleteGeoMap(@PathVariable String geoMapId) {

        try {
            var returnData = geoMapService.deleteGeoMap(geoMapId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getConnectingLinesDataList")
    public ResponseEntity<?> getConnectingLinesDataList () {

        try {
            Map<String, Object> returnData = geoMapService.getConnectingLinesDataList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getGeomapNodeInfrastructureDetail", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getGeomapNodeInfrastructureDetail(@RequestBody Map<String, String> request) {

        try {
            var returnData = geoMapService.getGeomapNodeInfrastructureDetail(request);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.ERROR_OCCURRED + ex.getMessage());
        }
    }

    @GetMapping("/getMarkerDataListByGeomapType/{geomapType}")
    public ResponseEntity<?> getMarkerDataListByGeomapType(@PathVariable String geomapType) {

        try {
            var returnData = geoMapService.getMarkerDataListByGeomapType(geomapType);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getConnectingLinesDataListByGeomapType/{geomapType}")
    public ResponseEntity<?> getConnectingLinesDataListByGeomapType (@PathVariable String geomapType) {

        try {
            Map<String, Object> returnData = geoMapService.getConnectingLinesDataListByGeomapType(geomapType);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
