package com.crl.nms.controller;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.model.*;
import com.crl.nms.services.TopologyService;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.EmsWebUserVO;
import jakarta.servlet.http.HttpServletRequest;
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
@RequestMapping("/NMS_UI_SERVICE/topology")
public class TopologyController {

    @Autowired
    TopologyService topologyService;

    @PostMapping(value = "/createTopology", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> createTopology(@RequestBody TopologyConfigModel message) {

        try {
            ResponseModel returnData = topologyService.createTopology(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/updateTopology", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateTopology(@RequestBody TopologyConfigModel message) {

        try {
            ResponseModel returnData = topologyService.updateTopology(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/deleteTopology/{topologyId}")
    public ResponseEntity<?> deleteTopology(@PathVariable String topologyId) {

        try {
            ResponseModel responseModel = topologyService.deleteTopology(topologyId);
            return ResponseEntity.ok(responseModel);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/getTopologyNodesAndLinks")
    public ResponseEntity<?> getTopologyNodesAndLinks() {

        try {
            TopologyNodeLinkModel returnData = topologyService.getTopologyNodesAndLinks();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getTopologyList")
    public ResponseEntity<?> getTopologyList() {

        try {
            List<Topology> returnData = topologyService.getTopologyList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/setDefaultTopology/{topologyId}")
    public ResponseEntity<?> setDefaultTopology(@PathVariable String topologyId) {

        try {
            ResponseModel returnData = topologyService.setDefaultTopology(topologyId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/getDetailedTopologyData")
    public ResponseEntity<?> getDetailedTopologyData() {

        try {
            TopologyNodeLinkModel returnData = topologyService.getDetailedTopologyData();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/getDetailedTopologyDataByNodeId/{nodeId}")
    public ResponseEntity<?> getDetailedTopologyDataByNodeId(@PathVariable String nodeId) {

        try {
            TopologyNodeLinkModel returnData = topologyService.getDetailedTopologyDataByNodeId(nodeId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/createStaticNodeDetail", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> createStaticNodeDetail(@RequestBody AddTopologyRequestModel message, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if(Global.token_user_map.containsKey(token)){
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            Map<String, Object> returnData = topologyService.createStaticNodeDetail(message, user);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/updateStaticNodeDetail", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateStaticNodeDetail(@RequestBody AddTopologyRequestModel message, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if(Global.token_user_map.containsKey(token)){
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            Map<String, Object> returnData = topologyService.updateStaticNodeDetail(message, user);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/deleteStaticNodeDetail/{nodeId}")
    public ResponseEntity<?> deleteStaticNodeDetail(@PathVariable String nodeId) {

        try {
            Map<String, Object> returnData = topologyService.deleteStaticNodeDetail(nodeId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/getLatLongDirection")
    public ResponseEntity<?> getLatLongDirection() {

        try {
            List<String> returnData = topologyService.getLatLongDirection();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/getStaticNodeDetail")
    public ResponseEntity<?> getStaticNodeDetail() {

        try {
            List<TopologyDetails> returnData = topologyService.getStaticNodeDetail();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/getNodeIdList")
    public ResponseEntity<?> getNodeIdList() {

        try {
            List<String> returnData = topologyService.getNodeIdList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/getTreeHierarchyByNodeId/{nodeId}")
    public ResponseEntity<?> getTreeHierarchyByNodeId(@PathVariable String nodeId) {

        try {
            String returnData = topologyService.getTreeHierarchyByNodeId(nodeId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

//    @GetMapping(value = "/getNodeKeyList")
//    public ResponseEntity<?> getNodeKeyList() {
//
//        try {
//            List<ResponseInfoModel> returnData = topologyService.getNodeKeyList();
//            return ResponseEntity.ok(returnData);
//        } catch (Exception ex) {
//            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
//        }
//    }

    @PostMapping(value = "/linkParentNodeId", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> linkParentNodeId(@RequestBody LinkParentNodeIdModel message) {

        try {
            Map<String, Object> returnData = topologyService.linkParentNodeId(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/deleteLinkBetweenNodes/{parentNodeId}/{childNodeId}")
    public ResponseEntity<?> deleteLinkBetweenNodes(@PathVariable String parentNodeId, @PathVariable String childNodeId) {

        try {
            Map<String, Object> returnData = topologyService.deleteLinkBetweenNodes(parentNodeId, childNodeId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getFilteredStaticNodeDetail", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getFilteredStaticNodeDetail(@RequestBody FilterNodeHierarchyModel message) {

        try {
            FetchingTemplateModel<?> returnData = topologyService.getFilteredStaticNodeDetail(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/validateNodeId/{nodeId}")
    public ResponseEntity<?> validateNodeId(@PathVariable Integer nodeId) {

        try {
            Valid returnData = topologyService.validateNodeId(nodeId);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/validateNodeName/{nodeName}")
    public ResponseEntity<?> validateNodeName(@PathVariable String nodeName) {

        try {
            Valid returnData = topologyService.validateNodeName(nodeName);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/validateNodeIp/{nodeIp}")
    public ResponseEntity<?> validateNodeIp(@PathVariable String nodeIp) {

        try {
            Valid returnData = topologyService.validateNodeIp(nodeIp);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/validateDbIp/{dbIp}")
    public ResponseEntity<?> validateDbIp(@PathVariable String dbIp) {

        try {
            Valid returnData = topologyService.validateDbIp(dbIp);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/getNmsLevelList")
    public ResponseEntity<?> getNmsLevelList() {

        try {
            List<NmsLevelEnum> returnData = topologyService.getNmsLevelList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/getGeoMapType")
    public ResponseEntity<?> getGeoMapType() {

        try {
            List<GeoMapTypeList> returnData = topologyService.getGeoMapType();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping(value = "/getCriticalNonCritical")
    public ResponseEntity<?> getCriticalNonCritical() {

        try {
            List<ResponseInfoModel> returnData = topologyService.getCriticalNonCritical();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
