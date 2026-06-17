package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.messages.NmsNeTypesPojo;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.specification.NmsDeviceSpecification;
import com.crl.nms.specification.NmsNodeHierarchySpecification;
import com.crl.nms.utility.CustomDashboardConstant;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.EmsWebUserVO;
import com.crl.nms.vo.LinkDataGoJsVo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Stream;

/**
 *
 * @author Sneha Prajapati
 */
@Service
@Transactional
@RequiredArgsConstructor
public class TopologyService {

    private final ObjectMapper objectMapper;

    @Autowired
    TopologyRepo topologyRepo;

    @Autowired
    NmsNeDetailRepo neDetailRepo;

    @Autowired
    NeConnectivityRepo neConnectivityRepo;

    @Autowired
    NmsLevelRepo nmsLevelRepo;

    @Autowired
    TopologyDetailsRepo topologyDetailsRepo;

    @Autowired
    NmsLevelEnumRepository nmsLevelEnumRepository;

    @Autowired
    GeoMapTypeListRepo geoMapTypeListRepo;

    public ResponseModel createTopology(TopologyConfigModel topologyConfigModel) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<Topology> topologyList = topologyRepo.findAll();
            for (Topology topologyObj : topologyList) {
                if (topologyObj.getTopologyName().equalsIgnoreCase(topologyConfigModel.getTopologyName())) {
                    responseModel.setType("ERROR");
                    responseModel.setRemarks("TOPOLOGY NAME IS ALREADY USED. PLEASE PROVIDE THE DIFFERENT TITLE!!");
                    responseModel.setData(null);
                    return responseModel;
                }
            }
            Topology topology = new Topology();
            topology.setTopologyName(topologyConfigModel.getTopologyName());
            topology.setUserName(topologyConfigModel.getUserName());
            topology.setDescription(topologyConfigModel.getTopologyDescription());
            Integer topologyId = maxTopologyId();
            topology.setTopologyId(topologyId);
            topology.setDefaultFlag(0);
            topologyRepo.save(topology);
            responseModel.setType("SUCCESS");
            responseModel.setRemarks("THE TOPOLOGY HAS BEEN SUCCESSFULLY CREATED!!");
            List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
            ResponseInfoModel responseInfoModel = new ResponseInfoModel();
            responseInfoModel.setId(topologyId.toString());
            responseInfoModel.setValue(topologyConfigModel.getTopologyDescription());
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

    private Integer maxTopologyId() {

        List<Topology> topologyList = topologyRepo.findAll();
        int returnData = 0;
        for (Topology topology : topologyList) {
            if (topology.getTopologyId() > returnData) {
                returnData = topology.getTopologyId();
            }
        }
        returnData++;
        return returnData;
    }

    public ResponseModel updateTopology(TopologyConfigModel topologyConfigModel) {

        ResponseModel responseModel = new ResponseModel();
        try {
            if(topologyConfigModel.getTopologyId() == null || topologyConfigModel.getTopologyId() == ""){
                responseModel.setType("ERROR");
                responseModel.setRemarks("PLEASE PROVIDE THE TOPOLOGY ID!!");
                responseModel.setData(null);
                return responseModel;
            }
            Optional<Topology> topology = topologyRepo.findById(Integer.parseInt(topologyConfigModel.getTopologyId()));
            if (topology.isPresent()) {
                if(topologyConfigModel.getTopologyName() != null && !topologyConfigModel.getTopologyName().isEmpty()){
                    topology.get().setTopologyName(topologyConfigModel.getTopologyName());
                }
                if(topologyConfigModel.getDefaultFlag() != null && !topologyConfigModel.getDefaultFlag().isEmpty() ){
                    topology.get().setDefaultFlag(Integer.parseInt(topologyConfigModel.getDefaultFlag()));
                }
                if(topologyConfigModel.getTopologyDescription() != null && !topologyConfigModel.getTopologyDescription().isEmpty()){
                    topology.get().setDescription(topologyConfigModel.getTopologyDescription());
                }
                if (topologyConfigModel.getUserName() != null && !topologyConfigModel.getUserName().isEmpty()) {
                    topology.get().setUserName(topologyConfigModel.getUserName());
                }
                List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                if(topologyConfigModel.getTopologyData() != null){
                    topology.get().setTopologyData(objectMapper.readTree(objectMapper.writeValueAsString(topologyConfigModel.getTopologyData())));
                    for (TopologyInfoModel topologyInfoModel : topologyConfigModel.getTopologyData()) {
                        ResponseInfoModel responseInfoModel = new ResponseInfoModel();
                        responseInfoModel.setId(topologyInfoModel.getId());
                        responseInfoModel.setValue(topologyInfoModel.getName());
                        responseInfoModelList.add(responseInfoModel);
                    }
                    responseModel.setData(responseInfoModelList);
                } else {
                    ResponseInfoModel responseInfoModel = new ResponseInfoModel();
                    responseInfoModel.setValue(topologyConfigModel.getTopologyName());
                    responseInfoModel.setId(topologyConfigModel.getTopologyId());
                    responseInfoModelList.add(responseInfoModel);
                    responseModel.setData(responseInfoModelList);
                }
                topologyRepo.save(topology.get());
                responseModel.setType("SUCCESS");
                responseModel.setRemarks("THE TOPOLOGY HAS BEEN SUCCESSFULLY UPDATED!!");

            } else {
                responseModel.setType("ERROR");
                responseModel.setRemarks("PLEASE ENTER THE CORRECT TOPOLOGY ID!!");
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

    public ResponseModel deleteTopology(String topologyId) {

        ResponseModel responseModel = new ResponseModel();
        try {
            Optional<Topology> topologyObj = topologyRepo.findById(Integer.parseInt(topologyId));
            if (topologyObj.isPresent()) {
                topologyRepo.deleteById(Integer.parseInt(topologyId));
                responseModel.setType("SUCCESS");
                responseModel.setRemarks("THE TOPOLOGY HAS BEEN SUCCESSFULLY DELETED!!");
                List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                ResponseInfoModel responseInfoModel = new ResponseInfoModel(topologyObj.get().getTopologyId(), topologyObj.get());
                responseInfoModelList.add(responseInfoModel);
                responseModel.setData(responseInfoModelList);
                return responseModel;
            } else {
                responseModel.setType("ERROR");
                responseModel.setRemarks("PLEASE ENTER CORRECT TOPOLOGY ID!!");
                responseModel.setData(null);
                return responseModel;
            }
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public TopologyNodeLinkModel getTopologyNodesAndLinks() {

        try {
            TopologyNodeLinkModel topologyNodeLinkModel = new TopologyNodeLinkModel();
            List<NodeDataInfo> nodeDataArray;
            List<LinkDataGoJsVo> linkDataArray;
            List<String> neKeyList = new ArrayList<>();
            List<NmsLevel> nmsLevelList = nmsLevelRepo.findAll();
            String nodeId;
            nodeId = String.valueOf(nmsLevelList.get(0).getNmsLevelPK().getNodeId());
            nodeDataArray = getNodeDataList(nodeId);
            for (NodeDataInfo nodeDataInfo : nodeDataArray) {
                neKeyList.add(nodeDataInfo.getNeKey());
            }
            linkDataArray = getLinkDataList(nodeId, neKeyList);
            topologyNodeLinkModel.setNodeDataArray(nodeDataArray);
            topologyNodeLinkModel.setLinkDataArray(linkDataArray);
            return topologyNodeLinkModel;
        }catch (Exception ex){
            ex.printStackTrace();
        }
        return null;
    }

    private List<NodeDataInfo> getNodeDataList(String nodeId){

        List<NmsNeDetail> nmsNeDetailsList = neDetailRepo.findByNodeId(Integer.parseInt(nodeId));
        List<NodeDataInfo> nodeDataInfoList = new ArrayList<>();
        for (NmsNeDetail nmsNeDetail : nmsNeDetailsList) {
            NodeDataInfo nodeDataInfo = new NodeDataInfo();
            nodeDataInfo.setNeKey(nmsNeDetail.getNekey());
            nodeDataInfo.setNeIp(nmsNeDetail.getNeIp());
            nodeDataInfo.setNeDesc(nmsNeDetail.getNeDesc());
            nodeDataInfo.setNeStatus(nmsNeDetail.getNeStatus().toString());
            nodeDataInfo.setNeStatusStr(Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()).getDescription());
            nodeDataInfo.setDeviceType(nmsNeDetail.getNeType().getNeType().toString());
            nodeDataInfo.setDeviceTypeStr(nmsNeDetail.getNeType().getNeDesc());
            nodeDataInfo.setNodeId(String.valueOf(nmsNeDetail.getNodeId()));
            nodeDataInfoList.add(nodeDataInfo);
        }
        return  nodeDataInfoList;
    }

    private List<LinkDataGoJsVo> getLinkDataList(String nodeId, List<String> neKeyList){

        List<NeConnectivity> neSourceConnectivityList = neConnectivityRepo.findBySrcNodeidAndNeConnectivityPKSrcNekeyIn(nodeId, neKeyList);
        List<NeConnectivity> neDestinationConnectivityList = neConnectivityRepo.findByDestNodeidAndNeConnectivityPKDestNekeyIn(nodeId, neKeyList);
        List<LinkDataGoJsVo> linkDataGoJsVoList = new ArrayList<>();
        String neStatus="NA";//change made by ravi
        for(NeConnectivity neConnectivity : neSourceConnectivityList){
            Stream<Short> status=neDetailRepo.findByNodeId(Integer.parseInt(neConnectivity.getSrcNodeid())).stream().map(NmsNeDetail::getNeStatus);//change made by ravi
            neStatus=status.toString();//change made by ravi
            LinkDataGoJsVo linkDataGoJsVo = new LinkDataGoJsVo();
            linkDataGoJsVo.setFromKey(neConnectivity.getNeConnectivityPK().getSrcNekey());
            linkDataGoJsVo.setToKey(neConnectivity.getNeConnectivityPK().getDestNekey());
            linkDataGoJsVo.setStatus(neConnectivity.getLinkstatus() !=  null ? neConnectivity.getLinkstatus().toString() : "NA");
            linkDataGoJsVo.setStatusStr(neConnectivity.getLinkstatus() !=  null ? Global.id_linkStatusMap.get(neConnectivity.getLinkstatus().toString()).getDescription() : "NA");
            linkDataGoJsVo.setFromPort(String.valueOf(neConnectivity.getNeConnectivityPK().getSrcPort()));
            linkDataGoJsVo.setToPort(String.valueOf(neConnectivity.getNeConnectivityPK().getDestPort()));
            linkDataGoJsVo.setFromIp(neConnectivity.getSrcNeip());
            linkDataGoJsVo.setToIp(neConnectivity.getDestNeip());
            linkDataGoJsVo.setFromName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getSrcNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getSrcNekey()).getNeDesc() : "NA");
            linkDataGoJsVo.setToName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getDestNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getDestNekey()).getNeDesc() : "NA");
            linkDataGoJsVoList.add(linkDataGoJsVo);
        }
        for(NeConnectivity neConnectivity : neDestinationConnectivityList){
            LinkDataGoJsVo linkDataGoJsVo = new LinkDataGoJsVo();
            linkDataGoJsVo.setFromKey(neConnectivity.getNeConnectivityPK().getSrcNekey());
            linkDataGoJsVo.setToKey(neConnectivity.getNeConnectivityPK().getDestNekey());
            linkDataGoJsVo.setStatus(neConnectivity.getLinkstatus() !=  null ? neConnectivity.getLinkstatus().toString() : "NA");
            linkDataGoJsVo.setStatusStr(neConnectivity.getLinkstatus() !=  null ? Global.id_linkStatusMap.get(neConnectivity.getLinkstatus().toString()).getDescription() : "NA");
            linkDataGoJsVo.setFromPort(String.valueOf(neConnectivity.getNeConnectivityPK().getSrcPort()));
            linkDataGoJsVo.setToPort(String.valueOf(neConnectivity.getNeConnectivityPK().getDestPort()));
            linkDataGoJsVo.setFromIp(neConnectivity.getSrcNeip());
            linkDataGoJsVo.setToIp(neConnectivity.getDestNeip());
            linkDataGoJsVo.setFromName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getSrcNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getSrcNekey()).getNeDesc() : "NA");
            linkDataGoJsVo.setToName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getDestNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getDestNekey()).getNeDesc() : "NA");
            linkDataGoJsVoList.add(linkDataGoJsVo);
        }
        return linkDataGoJsVoList;
    }

    public List<Topology> getTopologyList() {

        return topologyRepo.findAll();
    }

    public ResponseModel setDefaultTopology(String topologyId) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<Topology> topologyList = topologyRepo.findAll();
            for (Topology topology : topologyList) {
                if (topology.getTopologyId() == Integer.parseInt(topologyId)) {
                    topology.setDefaultFlag(CustomDashboardConstant.DEFAULT_DASHBOARD);
                    responseModel.setType("SUCCESS");
                    responseModel.setRemarks("THE TOPOLOGY HAS BEEN SET DEFAULT SUCCESSFULLY!!");
                    List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                    ResponseInfoModel responseInfoModel = new ResponseInfoModel(topology.getTopologyId(), topology);
                    responseInfoModelList.add(responseInfoModel);
                    responseModel.setData(responseInfoModelList);
                } else {
                    topology.setDefaultFlag(CustomDashboardConstant.NON_DEFAULT_DASHBOARD);
                }
                topologyRepo.save(topology);
            }
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public Integer getDefaultTopology() {

        List<Topology> topologyList = topologyRepo.findAll();
        for (Topology topology : topologyList) {
            if (topology.getDefaultFlag() == 1) {
                return topology.getTopologyId();
            }
        }
        return null;
    }

    public TopologyNodeLinkModel getDetailedTopologyData() {

        try {
            TopologyNodeLinkModel topologyNodeLinkModel = new TopologyNodeLinkModel();
            List<NodeDataInfo> nodeDataArray;
            List<LinkDataGoJsVo> linkDataArray;
            List<String> neKeyList = new ArrayList<>();
            List<NmsLevel> nmsLevelList = nmsLevelRepo.findAll();
            String nodeId;
            nodeId = String.valueOf(nmsLevelList.get(0).getNmsLevelPK().getNodeId());
            nodeDataArray = getNodeDataList(nodeId);
            for (NodeDataInfo nodeDataInfo : nodeDataArray) {
                neKeyList.add(nodeDataInfo.getNeKey());
            }
            linkDataArray = getLinkDataListDistinct(nodeId, neKeyList);
            topologyNodeLinkModel.setNodeDataArray(nodeDataArray);
            topologyNodeLinkModel.setLinkDataArray(linkDataArray);
            return topologyNodeLinkModel;
        }catch (Exception ex){
            ex.printStackTrace();
        }
        return null;
    }

    public TopologyNodeLinkModel getDetailedTopologyDataByNodeId(String nodeId) {

        try {
            TopologyNodeLinkModel topologyNodeLinkModel = new TopologyNodeLinkModel();
            List<NodeDataInfo> nodeDataArray;
            List<LinkDataGoJsVo> linkDataArray;
            List<String> neKeyList = new ArrayList<>();
            List<Integer> nodeIdListINT = treeHierarchy(nodeId);
            if(!nodeIdListINT.contains(Integer.parseInt(nodeId))){
                nodeIdListINT.add(Integer.parseInt(nodeId));
            }
            List<String> nodeIdListString = new ArrayList<>();
            for (Integer key : nodeIdListINT) {
                nodeIdListString.add(key.toString());
            }
            nodeDataArray = getNodeDataListByNodeId(nodeIdListINT);
            for (NodeDataInfo nodeDataInfo : nodeDataArray) {
                neKeyList.add(nodeDataInfo.getNeKey());
            }
            linkDataArray = getLinkDataListDistinctByNodeId(nodeIdListString, neKeyList);
            topologyNodeLinkModel.setNodeDataArray(nodeDataArray);
            topologyNodeLinkModel.setLinkDataArray(linkDataArray);
            return topologyNodeLinkModel;
        }catch (Exception ex){
            ex.printStackTrace();
        }
        return null;
    }

    private List<NodeDataInfo> getNodeDataListByNodeId(List<Integer> nodeId){

        List<NmsNeDetail> nmsNeDetailsList = neDetailRepo.findByNodeIdIn(nodeId);
        List<NodeDataInfo> nodeDataInfoList = new ArrayList<>();
        for (NmsNeDetail nmsNeDetail : nmsNeDetailsList) {
            NodeDataInfo nodeDataInfo = new NodeDataInfo();
            nodeDataInfo.setNeKey(nmsNeDetail.getNekey());
            nodeDataInfo.setNeIp(nmsNeDetail.getNeIp());
            nodeDataInfo.setNeDesc(nmsNeDetail.getNeDesc());
            nodeDataInfo.setNeStatus(nmsNeDetail.getNeStatus().toString());
            nodeDataInfo.setNeStatusStr(Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()).getDescription());
            nodeDataInfo.setDeviceType(nmsNeDetail.getNeType().getNeType().toString());
            nodeDataInfo.setDeviceTypeStr(nmsNeDetail.getNeType().getNeDesc());
            nodeDataInfo.setNodeId(String.valueOf(nmsNeDetail.getNodeId()));
            nodeDataInfoList.add(nodeDataInfo);
        }
        return  nodeDataInfoList;
    }

    private List<LinkDataGoJsVo> getLinkDataListByNodeId(List<String> nodeId, List<String> neKeyList){

        List<NeConnectivity> neSourceConnectivityList = neConnectivityRepo.findBySrcNodeidInAndNeConnectivityPKSrcNekeyIn(nodeId, neKeyList);
        List<NeConnectivity> neDestinationConnectivityList = neConnectivityRepo.findByDestNodeidInAndNeConnectivityPKDestNekeyIn(nodeId, neKeyList);
        List<LinkDataGoJsVo> linkDataGoJsVoList = new ArrayList<>();
        for(NeConnectivity neConnectivity : neSourceConnectivityList){
            LinkDataGoJsVo linkDataGoJsVo = new LinkDataGoJsVo();
            linkDataGoJsVo.setFromKey(neConnectivity.getNeConnectivityPK().getSrcNekey());
            linkDataGoJsVo.setToKey(neConnectivity.getNeConnectivityPK().getDestNekey());
            linkDataGoJsVo.setStatus(neConnectivity.getLinkstatus() != null ? neConnectivity.getLinkstatus().toString() : "-1");
            linkDataGoJsVo.setStatusStr(neConnectivity.getLinkstatus() != null ? Global.id_linkStatusMap.get(neConnectivity.getLinkstatus().toString()).getDescription() : "UNKNOWN");
            linkDataGoJsVo.setFromPort(String.valueOf(neConnectivity.getNeConnectivityPK().getSrcPort()));
            linkDataGoJsVo.setToPort(String.valueOf(neConnectivity.getNeConnectivityPK().getDestPort()));
            linkDataGoJsVo.setFromIp(neConnectivity.getSrcNeip());
            linkDataGoJsVo.setToIp(neConnectivity.getDestNeip());
            linkDataGoJsVo.setFromName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getSrcNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getSrcNekey()).getNeDesc() : "NA");
            linkDataGoJsVo.setToName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getDestNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getDestNekey()).getNeDesc() : "NA");
            linkDataGoJsVoList.add(linkDataGoJsVo);
        }
        for(NeConnectivity neConnectivity : neDestinationConnectivityList){
            LinkDataGoJsVo linkDataGoJsVo = new LinkDataGoJsVo();
            linkDataGoJsVo.setFromKey(neConnectivity.getNeConnectivityPK().getSrcNekey());
            linkDataGoJsVo.setToKey(neConnectivity.getNeConnectivityPK().getDestNekey());
            linkDataGoJsVo.setStatus(neConnectivity.getLinkstatus() != null ? neConnectivity.getLinkstatus().toString() : "-1");
            linkDataGoJsVo.setStatusStr(neConnectivity.getLinkstatus() != null ? Global.id_linkStatusMap.get(neConnectivity.getLinkstatus().toString()).getDescription() : "UNKNOWN");
            linkDataGoJsVo.setFromPort(String.valueOf(neConnectivity.getNeConnectivityPK().getSrcPort()));
            linkDataGoJsVo.setToPort(String.valueOf(neConnectivity.getNeConnectivityPK().getDestPort()));
            linkDataGoJsVo.setFromIp(neConnectivity.getSrcNeip());
            linkDataGoJsVo.setToIp(neConnectivity.getDestNeip());
            linkDataGoJsVo.setFromName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getSrcNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getSrcNekey()).getNeDesc() : "NA");
            linkDataGoJsVo.setToName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getDestNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getDestNekey()).getNeDesc() : "NA");
            linkDataGoJsVoList.add(linkDataGoJsVo);
        }
        return linkDataGoJsVoList;
    }

    private List<LinkDataGoJsVo> getLinkDataListDistinctByNodeId(List<String> nodeId, List<String> neKeyList){

        List<NeConnectivity> neSourceConnectivityList = neConnectivityRepo.findBySrcNodeidInAndNeConnectivityPKSrcNekeyIn(nodeId, neKeyList);
        List<NeConnectivity> neDestinationConnectivityList = neConnectivityRepo.findByDestNodeidInAndNeConnectivityPKDestNekeyIn(nodeId, neKeyList);
        Map<String, LinkDataGoJsVo> neKey_link_map = new HashMap<>();
        List<LinkDataGoJsVo> linkDataGoJsVoList = new ArrayList<>();
        for(NeConnectivity neConnectivity : neSourceConnectivityList){
            LinkDataGoJsVo linkDataGoJsVo = new LinkDataGoJsVo();
            linkDataGoJsVo.setFromKey(neConnectivity.getNeConnectivityPK().getSrcNekey());
            linkDataGoJsVo.setToKey(neConnectivity.getNeConnectivityPK().getDestNekey());
            linkDataGoJsVo.setStatus(neConnectivity.getLinkstatus() != null ? neConnectivity.getLinkstatus().toString() : "-1");
            linkDataGoJsVo.setStatusStr(neConnectivity.getLinkstatus() != null ? Global.id_linkStatusMap.get(neConnectivity.getLinkstatus().toString()).getDescription() : "UNKNOWN");
            linkDataGoJsVo.setFromPort(String.valueOf(neConnectivity.getNeConnectivityPK().getSrcPort()));
            linkDataGoJsVo.setToPort(String.valueOf(neConnectivity.getNeConnectivityPK().getDestPort()));
            linkDataGoJsVo.setFromIp(neConnectivity.getSrcNeip());
            linkDataGoJsVo.setToIp(neConnectivity.getDestNeip());
            linkDataGoJsVo.setFromName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getSrcNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getSrcNekey()).getNeDesc() : "NA");
            linkDataGoJsVo.setToName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getDestNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getDestNekey()).getNeDesc() : "NA");
            if(!neKey_link_map.containsKey(linkDataGoJsVo.getToKey())){
                neKey_link_map.put(linkDataGoJsVo.getToKey(), linkDataGoJsVo);
            }
        }
        for(NeConnectivity neConnectivity : neDestinationConnectivityList){
            LinkDataGoJsVo linkDataGoJsVo = new LinkDataGoJsVo();
            linkDataGoJsVo.setFromKey(neConnectivity.getNeConnectivityPK().getSrcNekey());
            linkDataGoJsVo.setToKey(neConnectivity.getNeConnectivityPK().getDestNekey());
            linkDataGoJsVo.setStatus(neConnectivity.getLinkstatus() != null ? neConnectivity.getLinkstatus().toString() : "-1");
            linkDataGoJsVo.setStatusStr(neConnectivity.getLinkstatus() != null ? Global.id_linkStatusMap.get(neConnectivity.getLinkstatus().toString()).getDescription() : "UNKNOWN");
            linkDataGoJsVo.setFromPort(String.valueOf(neConnectivity.getNeConnectivityPK().getSrcPort()));
            linkDataGoJsVo.setToPort(String.valueOf(neConnectivity.getNeConnectivityPK().getDestPort()));
            linkDataGoJsVo.setFromIp(neConnectivity.getSrcNeip());
            linkDataGoJsVo.setToIp(neConnectivity.getDestNeip());
            linkDataGoJsVo.setFromName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getSrcNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getSrcNekey()).getNeDesc() : "NA");
            linkDataGoJsVo.setToName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getDestNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getDestNekey()).getNeDesc() : "NA");
            if(!neKey_link_map.containsKey(linkDataGoJsVo.getToKey())){
                neKey_link_map.put(linkDataGoJsVo.getToKey(), linkDataGoJsVo);
            }
        }
        linkDataGoJsVoList.addAll(neKey_link_map.values());
        return linkDataGoJsVoList;
    }

    public List<Integer> treeHierarchy(String nodeId){

        try{
            List<TopologyDetails> topologyDetailsList = topologyDetailsRepo.findAll();
            Map<Integer, ResponseTopologyTreeNodeDTO> nodeMap = new HashMap<>();
            ResponseTopologyTreeNodeDTO root = null;
            for (TopologyDetails topologyDetails : topologyDetailsList) {
                ResponseTopologyTreeNodeDTO nodeDTO = new ResponseTopologyTreeNodeDTO();
                nodeDTO.setNodeId(topologyDetails.getNodeId());
                nodeDTO.setNodeName(topologyDetails.getNodeName());
                nodeMap.put(topologyDetails.getNodeId(), nodeDTO);
            }
            for (TopologyDetails topologyDetails : topologyDetailsList) {
                if(topologyDetails.getParentNodeId() == null){
                    continue;
                }
                ResponseTopologyTreeNodeDTO nodeDTO = nodeMap.get(topologyDetails.getNodeId());
                if (topologyDetails.getParentNodeId() == Integer.parseInt(nodeId)) {
                    root = nodeDTO;
                } else {
                    ResponseTopologyTreeNodeDTO parentNode = nodeMap.get(topologyDetails.getParentNodeId());
                    if (parentNode != null) {
                        if (parentNode.getChildren() == null) {
                            parentNode.setChildren(new ArrayList<>());
                        }
                        parentNode.setNoOfChildren((short)(parentNode.getNoOfChildren()+(short)1));
                        parentNode.getChildren().add(nodeDTO);
                    } else {
                        parentNode = new ResponseTopologyTreeNodeDTO();
                        parentNode.setNodeId(topologyDetails.getParentNodeId());
                        parentNode.setNodeName("Placeholder");
                        parentNode.setChildren(new ArrayList<>());
                        parentNode.getChildren().add(nodeDTO);
                        nodeMap.put(topologyDetails.getParentNodeId(), parentNode);
                    }
                }
            }
            List<Integer> allIds = new ArrayList<>();
            if (root != null) {
                collectNodeIds(root, allIds);
            }
            return allIds;
        } catch (Exception ex){
            ex.printStackTrace();
            return null;
        }
    }

    private void collectNodeIds(ResponseTopologyTreeNodeDTO node, List<Integer> allIds) {
        if (node == null) return;
        allIds.add(node.getNodeId());
        if (node.getChildren() != null) {
            for (ResponseTopologyTreeNodeDTO child : node.getChildren()) {
                collectNodeIds(child, allIds);
            }
        }
    }

    private List<LinkDataGoJsVo> getLinkDataListDistinct(String nodeId, List<String> neKeyList){

        List<NeConnectivity> neSourceConnectivityList = neConnectivityRepo.findBySrcNodeidAndNeConnectivityPKSrcNekeyIn(nodeId, neKeyList);
        List<NeConnectivity> neDestinationConnectivityList = neConnectivityRepo.findByDestNodeidAndNeConnectivityPKDestNekeyIn(nodeId, neKeyList);
        List<LinkDataGoJsVo> linkDataGoJsVoList = new ArrayList<>();
        Map<String, LinkDataGoJsVo> neKey_link_map = new HashMap<>();
        for(NeConnectivity neConnectivity : neSourceConnectivityList){
            LinkDataGoJsVo linkDataGoJsVo = new LinkDataGoJsVo();
            linkDataGoJsVo.setToKey(neConnectivity.getNeConnectivityPK().getSrcNekey());
            linkDataGoJsVo.setFromKey(neConnectivity.getNeConnectivityPK().getDestNekey());
            linkDataGoJsVo.setStatus(neConnectivity.getLinkstatus() != null ? neConnectivity.getLinkstatus().toString() : "-1");
            linkDataGoJsVo.setStatusStr(neConnectivity.getLinkstatus() != null ? Global.id_linkStatusMap.get(neConnectivity.getLinkstatus().toString()).getDescription() : "UNKNOWN");
            linkDataGoJsVo.setToPort(String.valueOf(neConnectivity.getNeConnectivityPK().getSrcPort()));
            linkDataGoJsVo.setFromPort(String.valueOf(neConnectivity.getNeConnectivityPK().getDestPort()));
            linkDataGoJsVo.setToIp(neConnectivity.getSrcNeip());
            linkDataGoJsVo.setFromIp(neConnectivity.getDestNeip());
            linkDataGoJsVo.setFromName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getSrcNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getSrcNekey()).getNeDesc() : "NA");
            linkDataGoJsVo.setToName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getDestNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getDestNekey()).getNeDesc() : "NA");
            if(!neKey_link_map.containsKey(linkDataGoJsVo.getToKey())){
                neKey_link_map.put(linkDataGoJsVo.getToKey(), linkDataGoJsVo);
            }
        }
        for(NeConnectivity neConnectivity : neDestinationConnectivityList){
            LinkDataGoJsVo linkDataGoJsVo = new LinkDataGoJsVo();
            linkDataGoJsVo.setToKey(neConnectivity.getNeConnectivityPK().getSrcNekey());
            linkDataGoJsVo.setFromKey(neConnectivity.getNeConnectivityPK().getDestNekey());
            linkDataGoJsVo.setStatus(neConnectivity.getLinkstatus() != null ? neConnectivity.getLinkstatus().toString() : "-1");
            linkDataGoJsVo.setStatusStr(neConnectivity.getLinkstatus() != null ? Global.id_linkStatusMap.get(neConnectivity.getLinkstatus().toString()).getDescription() : "UNKNOWN");
            linkDataGoJsVo.setToPort(String.valueOf(neConnectivity.getNeConnectivityPK().getSrcPort()));
            linkDataGoJsVo.setFromPort(String.valueOf(neConnectivity.getNeConnectivityPK().getDestPort()));
            linkDataGoJsVo.setToIp(neConnectivity.getSrcNeip());
            linkDataGoJsVo.setFromIp(neConnectivity.getDestNeip());
            linkDataGoJsVo.setFromName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getSrcNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getSrcNekey()).getNeDesc() : "NA");
            linkDataGoJsVo.setToName(Global.neKey_nmsNeDetail_map.containsKey(neConnectivity.getNeConnectivityPK().getDestNekey()) ? Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getDestNekey()).getNeDesc() : "NA");
            if(!neKey_link_map.containsKey(linkDataGoJsVo.getToKey())){
                neKey_link_map.put(linkDataGoJsVo.getToKey(), linkDataGoJsVo);
            }
        }
        linkDataGoJsVoList.addAll(neKey_link_map.values());
        return linkDataGoJsVoList;
    }

    public Map<String, Object> createStaticNodeDetail(AddTopologyRequestModel message, EmsWebUserVO user){

        Map<String, Object> response = new HashMap<>();
        try{
            Optional<TopologyDetails> topologyDetailObj = topologyDetailsRepo.findById(Integer.parseInt(message.getNodeId()));
            if(topologyDetailObj.isPresent()){
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, "NODE ID already exist. Please try some other node id!!");
                response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
                return response;
            }
            TopologyDetails topologyDetails = new TopologyDetails();
            topologyDetails.setNodeId(Integer.parseInt(message.getNodeId()));
            topologyDetails.setNodeName(message.getNodeName());
            topologyDetails.setDbIp(message.getDatabaseIp());
            topologyDetails.setLat(message.getLatitude());
            topologyDetails.setLatDir(message.getLatitudeDirection());
            topologyDetails.setLocCode(message.getLocationCode());
            topologyDetails.setLocUi(message.getLocationUi());
            topologyDetails.setLocation(message.getLocation());
            topologyDetails.setLongitude(message.getLongitude());
            topologyDetails.setLongDir(message.getLongitudeDirection());
            topologyDetails.setNmsIp(message.getNmsIp());
            topologyDetails.setNodeLevel(Short.parseShort(message.getNodeLevel()));
            topologyDetails.setGeomapType(Short.parseShort(message.getGeomapType()));
            topologyDetails.setCriticalNode(Short.parseShort(message.getCriticalNode()));
            topologyDetails.setNodeStatus((short) 0);
            topologyDetails.setNodeState((short) 0);
            topologyDetails.setUpdatedBy(user.getEmail());
            topologyDetails.setUpdatedOn(new Date());
            topologyDetails.setNoOfChild((short) 0);
            topologyDetailsRepo.save(topologyDetails);
            response.put(MessageStringConstants.DATA, topologyDetails);
            response.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_ADDED);
            response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            return response;
        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.REMARK, ex.getMessage());
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            return response;
        }
    }

    public Map<String, Object> updateStaticNodeDetail(AddTopologyRequestModel message, EmsWebUserVO user){

        Map<String, Object> response = new HashMap<>();
        try{
            Optional<TopologyDetails> topologyDetails = topologyDetailsRepo.findById(Integer.parseInt(message.getNodeId()));
            TopologyDetails topologyDetailsObj = null;
            if(topologyDetails.isPresent()){
                topologyDetails.get().setNodeName(message.getNodeName());
                topologyDetails.get().setDbIp(message.getDatabaseIp());
                topologyDetails.get().setLat(message.getLatitude());
                topologyDetails.get().setLatDir(message.getLatitudeDirection());
                topologyDetails.get().setLocCode(message.getLocationCode());
                topologyDetails.get().setLocUi(message.getLocationUi());
                topologyDetails.get().setLocation(message.getLocation());
                topologyDetails.get().setLongitude(message.getLongitude());
                topologyDetails.get().setLongDir(message.getLongitudeDirection());
                topologyDetails.get().setNmsIp(message.getNmsIp());
                topologyDetails.get().setNodeLevel(Short.parseShort(message.getNodeLevel()));
                topologyDetails.get().setGeomapType(Short.parseShort(message.getGeomapType()));
                topologyDetails.get().setCriticalNode(Short.parseShort(message.getCriticalNode()));
                topologyDetails.get().setNodeStatus(Short.parseShort(message.getNodeStatus()));
                topologyDetails.get().setNodeState(Short.parseShort(message.getNodeState()));
                topologyDetails.get().setUpdatedBy(user.getEmail());
                topologyDetails.get().setUpdatedOn(new Date());
                topologyDetailsRepo.save(topologyDetails.get());
                topologyDetailsObj = topologyDetails.get();
                response.put(MessageStringConstants.DATA, topologyDetailsObj);
                response.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_UPDATED);
                response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                return response;
            } else {
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, "NODE ID IS INCORRECT !!!");
                response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
                return response;
            }
        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.REMARK, ex.getMessage());
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            return response;
        }
    }

    public Map<String, Object> deleteStaticNodeDetail(String nodeId){

        Map<String, Object> response = new HashMap<>();
        try{
            Optional<TopologyDetails> topologyDetails = topologyDetailsRepo.findById(Integer.parseInt(nodeId));
            if(topologyDetails.isPresent()){
                if(topologyDetails.get().getParentNodeId() != null && topologyDetails.get().getParentNodeId() == 0){
                    response.put(MessageStringConstants.DATA, null);
                    response.put(MessageStringConstants.REMARK, "ROOT NODE CANNOT BE DELETED !!");
                    response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
                }
                else {
                    topologyDetailsRepo.deleteById(Integer.parseInt(nodeId));
                    response.put(MessageStringConstants.DATA, null);
                    response.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_DELETED);
                    response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                    treeHierarchyInit();
                }
            } else {
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, "THE NODE ID IS INCORRECT !!");
                response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            }
            return response;
        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.REMARK, ex.getMessage());
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            return response;
        }
    }

    public List<TopologyDetails> getStaticNodeDetail() {

        return topologyDetailsRepo.findAll();
    }

    public List<String> getLatLongDirection(){

        List<String> directionList = new ArrayList<>();
        directionList.add("E");
        directionList.add("W");
        directionList.add("N");
        directionList.add("S");
        return directionList;
    }

    public List<String> getNodeIdList(){

        return topologyDetailsRepo.findNodeId();
    }

//    public List<ResponseInfoModel> getNodeKeyList(){
//
//        List<NodeDefinition> nodeDefinitionList = nodeDefinitionRepo.findAll();
//        List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
//        for(NodeDefinition nodeDefinition : nodeDefinitionList){
//            ResponseInfoModel responseInfoModel = new ResponseInfoModel();
//            responseInfoModel.setValue(nodeDefinition.getDescription());
//            responseInfoModel.setId(nodeDefinition.getNodeKey());
//            responseInfoModelList.add(responseInfoModel);
//        }
//        return responseInfoModelList;
//    }

    public String getTreeHierarchyByNodeId(String nodeId) throws JsonProcessingException {

        List<TopologyDetails> topologyDetailsList = topologyDetailsRepo.findAll();
        Map<Integer, ResponseTopologyTreeNodeDTO> nodeMap = new HashMap<>();
        ResponseTopologyTreeNodeDTO root = null;
        for (TopologyDetails topologyDetails : topologyDetailsList) {
            ResponseTopologyTreeNodeDTO nodeDTO = new ResponseTopologyTreeNodeDTO();
            nodeDTO.setNodeId(topologyDetails.getNodeId());
            nodeDTO.setNodeName(topologyDetails.getNodeName());
            nodeMap.put(topologyDetails.getNodeId(), nodeDTO);
        }
        for (TopologyDetails topologyDetails : topologyDetailsList) {
            ResponseTopologyTreeNodeDTO nodeDTO = nodeMap.get(topologyDetails.getNodeId());
            if (topologyDetails.getParentNodeId() != null && topologyDetails.getParentNodeId() == Integer.parseInt(nodeId)) {
                root = nodeDTO;
            } else {
                ResponseTopologyTreeNodeDTO parentNode = nodeMap.get(topologyDetails.getParentNodeId());
                if (parentNode != null) {
                    if (parentNode.getChildren() == null) {
                        parentNode.setChildren(new ArrayList<>());
                    }
                    parentNode.setNoOfChildren((short)(parentNode.getNoOfChildren()+(short)1));
                    parentNode.getChildren().add(nodeDTO);
                } else {
                    parentNode = new ResponseTopologyTreeNodeDTO();
                    parentNode.setNodeId(topologyDetails.getParentNodeId());
                    parentNode.setNodeName("Placeholder");
                    parentNode.setChildren(new ArrayList<>());
                    parentNode.getChildren().add(nodeDTO);
                    nodeMap.put(topologyDetails.getParentNodeId(), parentNode);
                }
            }
        }
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.writeValueAsString(root);
    }


    public String treeHierarchyInit() throws JsonProcessingException {

        List<TopologyDetails> topologyDetailsList = topologyDetailsRepo.findAll();
        Map<Integer, ResponseTopologyTreeNodeDTO> nodeMap = new HashMap<>();
        ResponseTopologyTreeNodeDTO root = null;
        Map<Integer,Short> noofchildrens=new HashMap<>();
        for (TopologyDetails topologyDetails : topologyDetailsList) {
            ResponseTopologyTreeNodeDTO nodeDTO = new ResponseTopologyTreeNodeDTO();
            nodeDTO.setNodeId(topologyDetails.getNodeId());
            nodeDTO.setNodeName(topologyDetails.getNodeName());
            nodeMap.put(topologyDetails.getNodeId(), nodeDTO);
            noofchildrens.put(topologyDetails.getNodeId(),Short.parseShort("0"));
        }
        for (TopologyDetails topologyDetails : topologyDetailsList) {
            ResponseTopologyTreeNodeDTO nodeDTO = nodeMap.get(topologyDetails.getNodeId());
            if (topologyDetails.getParentNodeId() == null || topologyDetails.getParentNodeId() == 0) {
                root = nodeDTO;
            } else {
                ResponseTopologyTreeNodeDTO parentNode = nodeMap.get(topologyDetails.getParentNodeId());
                if (parentNode != null) {
                    if (parentNode.getChildren() == null) {
                        parentNode.setChildren(new ArrayList<>());
                    }
                    parentNode.setNoOfChildren((short)(parentNode.getNoOfChildren()+(short)1));
                    noofchildrens.put(parentNode.getNodeId(),parentNode.getNoOfChildren());

                    parentNode.getChildren().add(nodeDTO);
                } else {
                    parentNode = new ResponseTopologyTreeNodeDTO();
                    parentNode.setNodeId(topologyDetails.getParentNodeId());
                    parentNode.setNodeName("Placeholder");
                    parentNode.setChildren(new ArrayList<>());
                    parentNode.getChildren().add(nodeDTO);
                    nodeMap.put(topologyDetails.getParentNodeId(), parentNode);
                }
            }
        }
        for (Map.Entry<Integer,Short>entry:noofchildrens.entrySet()){
            System.out.println("Node ID "+entry.getKey()+" : No of childrens  "+entry.getValue()+" ");

            topologyDetailsRepo.setNoOfChildren(entry.getKey(), entry.getValue());
        }
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.writeValueAsString(root);
    }



    public Map<String, Object> linkParentNodeId(LinkParentNodeIdModel linkParentNodeIdModel){

        Map<String, Object> response = new HashMap<>();
        try{
            Optional<TopologyDetails> topologyDetailsOptional = topologyDetailsRepo.findById(Integer.parseInt(linkParentNodeIdModel.getNodeId()));
            if(topologyDetailsOptional.isPresent()){
                if(topologyDetailsOptional.get().getParentNodeId() != null){

                    if(!topologyDetailsOptional.get().getParentNodeId().equals(0)){
                        topologyDetailsOptional.get().setParentNodeId(Integer.parseInt(linkParentNodeIdModel.getParentNodeId()));
                        topologyDetailsRepo.save(topologyDetailsOptional.get());
                        response.put(MessageStringConstants.DATA, topologyDetailsOptional.get());
                        response.put(MessageStringConstants.REMARK, "LINKED !!");
                        response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                        treeHierarchyInit();
                    } else {
                        response.put(MessageStringConstants.DATA, null);
                        response.put(MessageStringConstants.REMARK, "THE ROOT NODE CANNOT BE THE CHILD OF ANY NODE !!");
                        response.put(MessageStringConstants.TYPE, MessageStringConstants.FAILED);
                    }
                } else {
                    topologyDetailsOptional.get().setParentNodeId(Integer.parseInt(linkParentNodeIdModel.getParentNodeId()));
                    topologyDetailsRepo.save(topologyDetailsOptional.get());
                    response.put(MessageStringConstants.DATA, topologyDetailsOptional.get());
                    response.put(MessageStringConstants.REMARK, "LINKED !!");
                    response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                    treeHierarchyInit();
                }
                return response;
            }
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.REMARK, "NODE ID IS INCORRECT !!!");
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            return response;
        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.REMARK, ex.getMessage());
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            return response;
        }
    }

    public Map<String, Object> validateRootNodeId(){

        Map<String, Object> response = new HashMap<>();
        try{
            boolean valid = topologyDetailsRepo.isRootPresent();
            if(valid){
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, "ROOT IS ALREADY PRESENT. PRESS YES TO FORCEFULLY UPGRADE THE ROOT !!!");
                response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                return response;
            } else {
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, "ROOT IS NOT PRESENT. PLEASE FIRST SET THE ROOT !!!");
                response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
                return response;
            }

        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.REMARK, ex.getMessage());
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            return response;
        }
    }

    public Map<String, Object> deleteLinkBetweenNodes(String parentNodeId, String childNodeId){

        Map<String, Object> response = new HashMap<>();
        try{
            Optional<TopologyDetails> topologyDetails = topologyDetailsRepo.findById(Integer.parseInt(childNodeId));
            if(topologyDetails.isPresent()){
                if(topologyDetails.get().getNoOfChild() > 0){
                    response.put(MessageStringConstants.DATA, null);
                    response.put(MessageStringConstants.REMARK, "THE NODE MUST BE A CHILD NODE !!!");
                    response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
                } else {
                    topologyDetailsRepo.deleteParentNodeId(Integer.parseInt(childNodeId));
                    response.put(MessageStringConstants.DATA, null);
                    response.put(MessageStringConstants.REMARK, "THE NODE HAS BEEN DE-LINKED !!!");
                    response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                }
                return response;
            } else {
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, "NODE ID IS INCORRECT !!!");
                response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
                return response;
            }
        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.REMARK, ex.getMessage());
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            return response;
        }
    }

    public FetchingTemplateModel<?> getFilteredStaticNodeDetail(FilterNodeHierarchyModel message) {

        var fetchingTemplateModel = new FetchingTemplateModel<NodeHierarchyResponseModel>();
        try {
            PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));

            Page<TopologyDetails> topologyDetailsList = topologyDetailsRepo.findAll(NmsNodeHierarchySpecification.filterBy(message.getNodeId(), message.getNodeName(),
                    message.getLocation(), message.getParentNodeId(),
                    message.getNmsIp(), message.getNodeStatus(),
                    message.getCriticalNode(), message.getGeomapType(),
                    message.getSortBy(), message.getSortOrder()), pageable);
            List<NodeHierarchyResponseModel> nodeHierarchyResponseModelList = new ArrayList<>();
            for (TopologyDetails topologyDetails : topologyDetailsList.getContent()) {
                NodeHierarchyResponseModel nodeHierarchyResponseModel = new NodeHierarchyResponseModel();
                nodeHierarchyResponseModel.setNodeId(topologyDetails.getNodeId().toString());
                nodeHierarchyResponseModel.setNodeLevel(topologyDetails.getNodeLevel().toString());
                nodeHierarchyResponseModel.setNodeName(topologyDetails.getNodeName());
                nodeHierarchyResponseModel.setLocation(topologyDetails.getLocation());
                nodeHierarchyResponseModel.setLocCode(topologyDetails.getLocCode());
                nodeHierarchyResponseModel.setReserve1(topologyDetails.getReserve1() != null ? topologyDetails.getReserve1().toString() : "NA");
                nodeHierarchyResponseModel.setLat(topologyDetails.getLat());
                nodeHierarchyResponseModel.setLatDir(topologyDetails.getLatDir());
                nodeHierarchyResponseModel.setLongitude(topologyDetails.getLongitude());
                nodeHierarchyResponseModel.setLongDir(topologyDetails.getLongDir());
                nodeHierarchyResponseModel.setParentNodeId(topologyDetails.getParentNodeId() != null ? topologyDetails.getParentNodeId().toString() : "NA");
                nodeHierarchyResponseModel.setReserve2(topologyDetails.getReserve2() != null ? topologyDetails.getReserve2().toString() : "NA");
                nodeHierarchyResponseModel.setNoOfChild(topologyDetails.getNoOfChild() != null ? topologyDetails.getNoOfChild().toString() : "NA");
                nodeHierarchyResponseModel.setLocUi(topologyDetails.getLocUi());
                nodeHierarchyResponseModel.setNmsIp(topologyDetails.getNmsIp());
                nodeHierarchyResponseModel.setNodeStatus(topologyDetails.getNodeStatus() != null ? topologyDetails.getNodeStatus().toString() : "NA");
                nodeHierarchyResponseModel.setLinkStatus(topologyDetails.getLinkStatus() != null ? topologyDetails.getLinkStatus().toString() : "NA");
                nodeHierarchyResponseModel.setPollInterval(topologyDetails.getPollInterval() != null ? topologyDetails.getPollInterval().toString() : "NA");
                nodeHierarchyResponseModel.setUpdatedBy(topologyDetails.getUpdatedBy());
                nodeHierarchyResponseModel.setUpdatedOn(topologyDetails.getUpdatedOn().toString());
                nodeHierarchyResponseModel.setDbIp(topologyDetails.getDbIp());
                nodeHierarchyResponseModel.setXPos(topologyDetails.getXPos());
                nodeHierarchyResponseModel.setYPos(topologyDetails.getYPos());
                if(topologyDetails.getCriticalNode() != null){
                    nodeHierarchyResponseModel.setCriticalNode(topologyDetails.getCriticalNode() == (short) 1 ? "CRITICAL" : "NON-CRITICAL");
                }
                nodeHierarchyResponseModel.setGeomapType(topologyDetails.getGeomapType() != null && Global.id_geomapTypeMap.get(topologyDetails.getGeomapType().toString()) != null ? Global.id_geomapTypeMap.get(topologyDetails.getGeomapType().toString()).getName() : "NA");
                nodeHierarchyResponseModel.setNodeState(topologyDetails.getNodeState() != null ? topologyDetails.getNodeState().toString() : "NA");
                //nodeHierarchyResponseModel.setNodeKey(topologyDetails.getNodeKey() != null ? topologyDetails.getNodeKey().getNodeKey().toString() : "NA");
                nodeHierarchyResponseModelList.add(nodeHierarchyResponseModel);
            }
            fetchingTemplateModel.setData(nodeHierarchyResponseModelList);
            long count = topologyDetailsRepo.count(NmsNodeHierarchySpecification.filterBy(message.getNodeId(), message.getNodeName(),
                    message.getLocation(), message.getParentNodeId(),
                    message.getNmsIp(), message.getNodeStatus(),
                    message.getCriticalNode(), message.getGeomapType(),
                    message.getSortBy(), message.getSortOrder()));
            fetchingTemplateModel.setTotal(String.valueOf(count));
            fetchingTemplateModel.setType("SUCCESS");
            fetchingTemplateModel.setRemarks("SUCCESSFULLY SENT");
            return fetchingTemplateModel;
        } catch (Exception ex) {
            fetchingTemplateModel.setData(null);
            fetchingTemplateModel.setTotal("0");
            fetchingTemplateModel.setType("ERROR");
            fetchingTemplateModel.setRemarks(ex.getMessage());
            return fetchingTemplateModel;
        }
    }

    public Valid validateNodeId(Integer nodeId){

        List<TopologyDetails> details = topologyDetailsRepo.findByNodeId(nodeId);
        Valid val = new Valid();
        val.setValid(details.isEmpty());
        return val;
    }

    public Valid validateNodeName(String nodeName){

        List<TopologyDetails> details = topologyDetailsRepo.findByNodeName(nodeName);
        Valid val = new Valid();
        val.setValid(details.isEmpty());
        return val;
    }

    public Valid validateNodeIp(String nodeIp){

        List<TopologyDetails> details = topologyDetailsRepo.findByNodeIp(nodeIp);
        Valid val = new Valid();
        val.setValid(details.isEmpty());
        return val;
    }

    public Valid validateDbIp(String dbIp){

        List<TopologyDetails> details = topologyDetailsRepo.findByDbIp(dbIp);
        Valid val = new Valid();
        val.setValid(details.isEmpty());
        return val;
    }

    public List<NmsLevelEnum> getNmsLevelList(){

        return nmsLevelEnumRepository.findAll();
    }

    public List<GeoMapTypeList> getGeoMapType(){

        return geoMapTypeListRepo.findAll();
    }

    public List<ResponseInfoModel> getCriticalNonCritical(){

        List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
        responseInfoModelList.add(new ResponseInfoModel(0, "NON-CRITICAL"));
        responseInfoModelList.add(new ResponseInfoModel(1, "CRITICAL"));
        return responseInfoModelList;
    }
}
