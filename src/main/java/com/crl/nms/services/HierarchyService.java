package com.crl.nms.services;

import com.crl.nms.databases.Hierarchy;
//import com.crl.nms.databases.NodeDefinition;
import com.crl.nms.databases.TopologyDetails;
import com.crl.nms.model.*;
import com.crl.nms.repository.HierarchyRepo;
//import com.crl.nms.repository.NodeDefinitionRepo;
import com.crl.nms.repository.TopologyDetailsRepo;
import com.crl.nms.utility.CustomDashboardConstant;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.utility.SecurityUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 *
 * @author Sneha Prajapati
 */
@Service
@Transactional
@RequiredArgsConstructor
public class HierarchyService {

    private final ObjectMapper objectMapper;

    @Autowired
    HierarchyRepo       hierarchyRepo;

    @Autowired
    TopologyDetailsRepo topologyDetailsRepo;

//    @Autowired
//    NodeDefinitionRepo  nodeDefinitionRepo;

    public ResponseModel createHierarchy(HierarchyConfigModel hierarchyConfigModel) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<Hierarchy> hierarchyList = hierarchyRepo.findAll();
            for (Hierarchy hierarchyObj : hierarchyList) {
                if (hierarchyObj.getHierarchyName().equalsIgnoreCase(hierarchyConfigModel.getHierarchyName())) {
                    responseModel.setType("ERROR");
                    responseModel.setRemarks("HIERARCHY NAME IS ALREADY USED. PLEASE PROVIDE THE DIFFERENT TITLE!!");
                    responseModel.setData(null);
                    return responseModel;
                }
            }
            Hierarchy hierarchy = new Hierarchy();
            hierarchy.setHierarchyName(hierarchyConfigModel.getHierarchyName());
            hierarchy.setUserName(hierarchyConfigModel.getUserName());
            hierarchy.setDescription(hierarchyConfigModel.getHierarchyDescription());
            Integer hierarchyId = maxHierarchyId();
            hierarchy.setHierarchyId(hierarchyId);
            hierarchy.setDefaultFlag(0);
            hierarchyRepo.save(hierarchy);
            responseModel.setType("SUCCESS");
            responseModel.setRemarks("THE HIERARCHY HAS BEEN SUCCESSFULLY CREATED!!");
            List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
            ResponseInfoModel responseInfoModel = new ResponseInfoModel();
            responseInfoModel.setId(hierarchyId.toString());
            responseInfoModel.setValue(hierarchyConfigModel.getHierarchyDescription());
            responseInfoModelList.add(responseInfoModel);
            responseModel.setData(responseInfoModelList);
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    private Integer maxHierarchyId() {

        List<Hierarchy> hierarchyList = hierarchyRepo.findAll();
        int returnData = 0;
        for (Hierarchy hierarchy : hierarchyList) {
            if (hierarchy.getHierarchyId() > returnData) {
                returnData = hierarchy.getHierarchyId();
            }
        }
        returnData++;
        return returnData;
    }

    public ResponseModel updateHierarchy(HierarchyConfigModel hierarchyConfigModel) {

        ResponseModel responseModel = new ResponseModel();
        try {
            if(hierarchyConfigModel.getHierarchyId() == null || hierarchyConfigModel.getHierarchyId().isEmpty()){
                responseModel.setType("ERROR");
                responseModel.setRemarks("PLEASE PROVIDE THE HIERARCHY ID!!");
                responseModel.setData(null);
                return responseModel;
            }
            Optional<Hierarchy> hierarchy = hierarchyRepo.findById(Integer.parseInt(hierarchyConfigModel.getHierarchyId()));
            if (hierarchy.isPresent()) {
                if(hierarchyConfigModel.getHierarchyName() != null && !hierarchyConfigModel.getHierarchyName().isEmpty()){
                    hierarchy.get().setHierarchyName(hierarchyConfigModel.getHierarchyName());
                }
                if(hierarchyConfigModel.getDefaultFlag() != null && !hierarchyConfigModel.getDefaultFlag().isEmpty()){
                    hierarchy.get().setDefaultFlag(Integer.parseInt(hierarchyConfigModel.getDefaultFlag()));
                }
                if(hierarchyConfigModel.getHierarchyDescription() != null && !hierarchyConfigModel.getHierarchyDescription().isEmpty()){
                    hierarchy.get().setDescription(hierarchyConfigModel.getHierarchyDescription());
                }
                if (hierarchyConfigModel.getUserName() != null && !hierarchyConfigModel.getUserName().isEmpty()) {
                    hierarchy.get().setUserName(hierarchyConfigModel.getUserName());
                }
                List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                hierarchy.get().setHierarchyData(objectMapper.readTree(objectMapper.writeValueAsString(hierarchyConfigModel.getHierarchyData())));
                ResponseInfoModel responseInfoModel = new ResponseInfoModel();
                responseInfoModel.setId(hierarchyConfigModel.getHierarchyId());
                responseInfoModel.setValue(hierarchyConfigModel.getHierarchyName());
                responseInfoModelList.add(responseInfoModel);
                responseModel.setData(responseInfoModelList);
                hierarchyRepo.save(hierarchy.get());
                responseModel.setType("SUCCESS");
                responseModel.setRemarks("THE HIERARCHY HAS BEEN SUCCESSFULLY UPDATED!!");

            } else {
                responseModel.setType("ERROR");
                responseModel.setRemarks("PLEASE ENTER THE CORRECT HIERARCHY ID!!");
                responseModel.setData(null);
            }
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public ResponseModel deleteHierarchy(String hierarchyId) {

        ResponseModel responseModel = new ResponseModel();
        try {
            Optional<Hierarchy> hierarchyObj = hierarchyRepo.findById(Integer.parseInt(hierarchyId));
            if (hierarchyObj.isPresent()) {
                hierarchyRepo.deleteById(Integer.parseInt(hierarchyId));
                responseModel.setType("SUCCESS");
                responseModel.setRemarks("THE HIERARCHY HAS BEEN SUCCESSFULLY DELETED!!");
                List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                ResponseInfoModel responseInfoModel = new ResponseInfoModel(hierarchyObj.get().getHierarchyId(), hierarchyObj.get());
                responseInfoModelList.add(responseInfoModel);
                responseModel.setData(responseInfoModelList);
            } else {
                responseModel.setType("ERROR");
                responseModel.setRemarks("PLEASE ENTER CORRECT HIERARCHY ID!!");
                responseModel.setData(null);
            }
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public List<Hierarchy> getHierarchyList() {

        return hierarchyRepo.findAll();
    }

    public ResponseModel setDefaultHierarchy(String hierarchyId) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<Hierarchy> hierarchyList = hierarchyRepo.findAll();
            for (Hierarchy hierarchy : hierarchyList) {
                if (hierarchy.getHierarchyId() == Integer.parseInt(hierarchyId)) {
                    hierarchy.setDefaultFlag(CustomDashboardConstant.DEFAULT_DASHBOARD);
                    responseModel.setType("SUCCESS");
                    responseModel.setRemarks("THE HIERARCHY HAS BEEN SET DEFAULT SUCCESSFULLY!!");
                    List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                    ResponseInfoModel responseInfoModel = new ResponseInfoModel(hierarchy.getHierarchyId(), hierarchy);
                    responseInfoModelList.add(responseInfoModel);
                    responseModel.setData(responseInfoModelList);
                } else {
                    hierarchy.setDefaultFlag(CustomDashboardConstant.NON_DEFAULT_DASHBOARD);
                }
                hierarchyRepo.save(hierarchy);
            }
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public Integer getDefaultHierarchy() {

        List<Hierarchy> hierarchyList = hierarchyRepo.findAll();
        for (Hierarchy hierarchy : hierarchyList) {
            if (hierarchy.getDefaultFlag() == 1) {
                return hierarchy.getHierarchyId();
            }
        }
        return null;
    }

    public String treeHierarchy() throws JsonProcessingException {
        List<TopologyDetails> topologyDetailsList = topologyDetailsRepo.findAll();
        Map<Integer, ResponseTopologyTreeNodeDTO> nodeMap = new HashMap<>();
        ResponseTopologyTreeNodeDTO root = null;

        // Step 1: Create nodes and store them in the map
        for (TopologyDetails topologyDetails : topologyDetailsList) {
            ResponseTopologyTreeNodeDTO nodeDTO = new ResponseTopologyTreeNodeDTO();
            nodeDTO.setNodeId(topologyDetails.getNodeId());
            nodeDTO.setNodeName(topologyDetails.getNodeName());
            nodeMap.put(topologyDetails.getNodeId(), nodeDTO);
        }

        // Step 2: Build tree structure
        for (TopologyDetails topologyDetails : topologyDetailsList) {
            ResponseTopologyTreeNodeDTO nodeDTO = nodeMap.get(topologyDetails.getNodeId());
            if (topologyDetails.getParentNodeId() == null || topologyDetails.getParentNodeId() == 0) {
                root = nodeDTO; // Root node
            } else {
                // Find parent node and add this node as its child
                ResponseTopologyTreeNodeDTO parentNode = nodeMap.get(topologyDetails.getParentNodeId());
                if (parentNode != null) {
                    if (parentNode.getChildren() == null) {
                        parentNode.setChildren(new ArrayList<>());
                    }
                    parentNode.getChildren().add(nodeDTO);
                } else {
                    // Parent node not found, create a placeholder node
                    parentNode = new ResponseTopologyTreeNodeDTO();
                    parentNode.setNodeId(topologyDetails.getParentNodeId());
                    parentNode.setNodeName("Placeholder"); // Set a placeholder name or handle it as needed
                    parentNode.setChildren(new ArrayList<>());
                    parentNode.getChildren().add(nodeDTO);
                    nodeMap.put(topologyDetails.getParentNodeId(), parentNode);
                }
            }
        }

        // Step 3: Convert root node to JSON
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.writeValueAsString(root);
    }

//    private NodeDefinition getOrCreateNodeIfDoesNotExist(HierarchyDataModel request) {
//        var resFromDb = nodeDefinitionRepo.findById(request.getNodeId());
//
//        return resFromDb.orElseGet(() -> nodeDefinitionRepo.save(
//                new NodeDefinition(
//                        request.getNodeId(),
//                        request.getNodeName(),
//                        request.getNodeLevel(),
//                        new Date(),
//                        SecurityUtils.getCurrentUsername(),
//                        (short) 1)));
//    }

    private void generateListFromTreeStructure(List<TopologyDetails> list, Integer parentNodeId, HierarchyDataModel request) {
        var topology = new TopologyDetails();

        //topology.setNodeKey(this.getOrCreateNodeIfDoesNotExist(request));
        topology.setNodeId(request.getNodeId());
        topology.setNodeName(request.getNodeName());
        topology.setParentNodeId(parentNodeId);

        topology.setLocation(request.getLocation());
        topology.setLat(request.getLat());
        topology.setLatDir(request.getLatDir());
        topology.setLocCode(request.getLocationCode());
        topology.setLocation(request.getLocation());
        topology.setLongDir(request.getLongDir());
        topology.setLongitude(request.getLongitude());
        topology.setNmsIp(request.getNmsIp());

        topology.setNodeState(request.getNodeState());
        topology.setNodeStatus(request.getNodeStatus());
        topology.setNodeLevel(request.getNodeLevel());

        topology.setUpdatedOn(new Date());
        topology.setUpdatedBy(SecurityUtils.getCurrentUsername());


        if (request.getChildren() != null) {
            request.getChildren().forEach(
                    child -> this.generateListFromTreeStructure(list, request.getNodeId(), child)
            );
        }

        list.add(topology);
    }

    public GenericResponse<?> saveHierarchy(HierarchyCreationRequest request){
        try {
            var listToBeSavedInDb = new ArrayList<TopologyDetails>();

            this.generateListFromTreeStructure(listToBeSavedInDb, null, request.getHierarchyData().getData());

            hierarchyRepo.save(new Hierarchy(
                    request.getHierarchyId(),
                    request.getHierarchyName(),
                    SecurityUtils.getCurrentUsername(),
                    request.getDefaultFlag(),
                    request.getDescription(),
                    objectMapper.valueToTree(request.getHierarchyData())
            ));

            topologyDetailsRepo.saveAll(listToBeSavedInDb);

            return new GenericResponse<>(MessageStringConstants.SUCCESS, MessageStringConstants.DATA_UPDATED, request);
        } catch (Exception ex) {
            return new GenericResponse<>(MessageStringConstants.FAILED, ex.getMessage(), null);
        }
    }
}
