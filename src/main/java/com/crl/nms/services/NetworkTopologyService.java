package com.crl.nms.services;

import com.crl.nms.databases.GroupTopology;
import com.crl.nms.databases.NeConnectivity;
import com.crl.nms.databases.NmsNeDetail;
import com.crl.nms.global.Global;
import com.crl.nms.model.*;
import com.crl.nms.repository.GroupTopologyRepo;
import com.crl.nms.repository.NeConnectivityRepo;
import com.crl.nms.repository.NmsNeDetailRepo;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.LinkDataGoJsVo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

/**
 *
 * @author Sneha Prajapati
 */
@Service
@Transactional
@RequiredArgsConstructor
public class NetworkTopologyService {

    private final ObjectMapper objectMapper;

    @Autowired
    GroupTopologyRepo groupTopologyRepo;

    @Autowired
    NmsNeDetailRepo nmsNeDetailRepo;

    @Autowired
    NeConnectivityRepo neConnectivityRepo;

    public ResponseModel addGroup(GroupTopologyRequestModel message) {

        ResponseModel responseModel = new ResponseModel();
        try {
            boolean isGroupPresent = false;
            List<GroupTopology> groupTopologyList = groupTopologyRepo.findAll();
            for (GroupTopology groupTopology : groupTopologyList) {
                if (groupTopology.getGroupName().equalsIgnoreCase(message.getGroupName())) {
                    isGroupPresent = true;
                    break;
                }
            }
            List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
            if (isGroupPresent) {
                List<GroupTopology> groupTopology = groupTopologyRepo.findByGroupName(message.getGroupName());
                groupTopology.get(0).setDetails(objectMapper.readTree(objectMapper.writeValueAsString(message.getDetails())));
                groupTopologyRepo.save(groupTopology.get(0));
                ResponseInfoModel responseInfoModel = new ResponseInfoModel();
                responseInfoModel.setId(groupTopology.get(0).toString());
                responseInfoModel.setValue(groupTopology.get(0).getGroupName());
                responseInfoModelList.add(responseInfoModel);
            } else {
                GroupTopology groupTopology = new GroupTopology();
                groupTopology.setGroupName(message.getGroupName());
                groupTopology.setDetails(objectMapper.readTree(objectMapper.writeValueAsString(message.getDetails())));
                Integer groupId = maxGroupId();
                groupTopology.setGroupId(groupId);
                groupTopologyRepo.save(groupTopology);
                ResponseInfoModel responseInfoModel = new ResponseInfoModel();
                responseInfoModel.setId(groupId.toString());
                responseInfoModel.setValue(groupTopology.getGroupName());
                responseInfoModelList.add(responseInfoModel);
            }
            responseModel.setData(responseInfoModelList);
            responseModel.setType("SUCCESS");
            responseModel.setRemarks("THE GROUP HAS BEEN SUCCESSFULLY CREATED!!");
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    private Integer maxGroupId() {

        List<GroupTopology> groupTopologyList = groupTopologyRepo.findAll();
        int returnData = 0;
        for (GroupTopology groupTopology : groupTopologyList) {
            if (groupTopology.getGroupId() > returnData) {
                returnData = groupTopology.getGroupId();
            }
        }
        returnData++;
        return returnData;
    }

    public Map<String, Object> getDetail(Integer groupId){

        Map<String, Object> response = new HashMap<>();
        try{
            List<GroupTopologyResponseModel> groupTopologyResponseModelList = new ArrayList<>();
            if(groupId == 0) {
                List<GroupTopology> groupTopologyList = groupTopologyRepo.findAll();
                for(GroupTopology groupTopology : groupTopologyList){
                    GroupTopologyResponseModel groupTopologyResponseModel = new GroupTopologyResponseModel();
                    List<GroupTopologyNeKeyResponseModel> groupTopologyNeKeyResponseModelList = getNeDetailList(groupTopology);
                    List<LinkDataGoJsVo> linkDataGoJsVoList = getNeConnectivityList(groupTopology);
                    groupTopologyResponseModel.setGroupId(groupTopology.getGroupId().toString());
                    groupTopologyResponseModel.setGroupName(groupTopology.getGroupName());
                    groupTopologyResponseModel.setNeKeyDetails(groupTopologyNeKeyResponseModelList);
                    groupTopologyResponseModel.setLinkDetails(linkDataGoJsVoList);
                    groupTopologyResponseModelList.add(groupTopologyResponseModel);
                }
            } else {
                Optional<GroupTopology> groupTopology = groupTopologyRepo.findById(groupId);
                if(groupTopology.isPresent()){
                    GroupTopologyResponseModel groupTopologyResponseModel = new GroupTopologyResponseModel();
                    List<GroupTopologyNeKeyResponseModel> groupTopologyNeKeyResponseModelList = getNeDetailList(groupTopology.get());
                    List<LinkDataGoJsVo> linkDataGoJsVoList = getNeConnectivityList(groupTopology.get());
                    groupTopologyResponseModel.setGroupId(groupTopology.get().getGroupId().toString());
                    groupTopologyResponseModel.setGroupName(groupTopology.get().getGroupName());
                    groupTopologyResponseModel.setNeKeyDetails(groupTopologyNeKeyResponseModelList);
                    groupTopologyResponseModel.setLinkDetails(linkDataGoJsVoList);
                    groupTopologyResponseModelList.add(groupTopologyResponseModel);
                }
            }
            response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            response.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            response.put(MessageStringConstants.DATA, groupTopologyResponseModelList);
            return response;
        } catch(Exception e){
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            response.put(MessageStringConstants.REMARK, e.getMessage());
            response.put(MessageStringConstants.DATA, null);
            return response;
        }
    }

    private List<GroupTopologyNeKeyResponseModel> getNeDetailList(GroupTopology groupTopology) throws IOException {

        List<GroupTopologyNeKeyRequestModel> groupTopologyNeKeyRequestModelList = objectMapper.readValue(groupTopology.getDetails().traverse(), new TypeReference<>() {
        });
        List<GroupTopologyNeKeyResponseModel> groupTopologyNeKeyResponseModelList = new ArrayList<>();
        for(GroupTopologyNeKeyRequestModel groupTopologyNeKeyRequestModel : groupTopologyNeKeyRequestModelList){
            GroupTopologyNeKeyResponseModel groupTopologyNeKeyResponseModel = new GroupTopologyNeKeyResponseModel();
            Optional<NmsNeDetail> nmsNeDetail = nmsNeDetailRepo.findById(groupTopologyNeKeyRequestModel.getNeKey());
            if(nmsNeDetail.isPresent()){
                groupTopologyNeKeyResponseModel.setNeKey(nmsNeDetail.get().getNekey());
                groupTopologyNeKeyResponseModel.setX(groupTopologyNeKeyRequestModel.getX());
                groupTopologyNeKeyResponseModel.setY(groupTopologyNeKeyRequestModel.getY());
                groupTopologyNeKeyResponseModel.setNeName(nmsNeDetail.get().getNeDesc());
                groupTopologyNeKeyResponseModel.setNeIp(nmsNeDetail.get().getNeIp());
                groupTopologyNeKeyResponseModel.setNeStatus(nmsNeDetail.get().getNeStatus().toString());
                groupTopologyNeKeyResponseModel.setNeStatusStr(Global.id_deviceStatusMap.get(nmsNeDetail.get().getNeStatus().toString()).getDescription());
                groupTopologyNeKeyResponseModel.setNeType(nmsNeDetail.get().getNeType().getNeType().toString());
                groupTopologyNeKeyResponseModel.setNeTypeStr(nmsNeDetail.get().getNeType().getNeDesc());
                groupTopologyNeKeyResponseModelList.add(groupTopologyNeKeyResponseModel);
            }
        }
        return groupTopologyNeKeyResponseModelList;
    }

    private List<LinkDataGoJsVo> getNeConnectivityList(GroupTopology groupTopology) throws IOException {

        List<GroupTopologyNeKeyRequestModel> groupTopologyNeKeyRequestModelList = objectMapper.readValue(groupTopology.getDetails().traverse(), new TypeReference<>() {
        });
        List<String> neKeyList = new ArrayList<>();
        for(GroupTopologyNeKeyRequestModel groupTopologyNeKeyRequestModel : groupTopologyNeKeyRequestModelList){
            neKeyList.add(groupTopologyNeKeyRequestModel.getNeKey());
        }
        List<NeConnectivity> neSourceConnectivityList = neConnectivityRepo.findByNeConnectivityPKDestNekeyInAndNeConnectivityPKSrcNekeyIn(neKeyList, neKeyList);
        List<LinkDataGoJsVo> linkDataGoJsVoList = new ArrayList<>();
        for(NeConnectivity neConnectivity : neSourceConnectivityList){
            LinkDataGoJsVo linkDataGoJsVo = new LinkDataGoJsVo();
            linkDataGoJsVo.setToKey(neConnectivity.getNeConnectivityPK().getSrcNekey());
            linkDataGoJsVo.setFromKey(neConnectivity.getNeConnectivityPK().getDestNekey());
            linkDataGoJsVo.setStatus(neConnectivity.getLinkstatus() != null ? neConnectivity.getLinkstatus().toString() : String.valueOf(-1));
            linkDataGoJsVo.setStatusStr(neConnectivity.getLinkstatus() != null ? Global.id_linkStatusMap.get(neConnectivity.getLinkstatus().toString()).getDescription() : Global.id_linkStatusMap.get("-1").getDescription());
            linkDataGoJsVo.setToPort(String.valueOf(neConnectivity.getNeConnectivityPK().getSrcPort()));
            linkDataGoJsVo.setFromPort(String.valueOf(neConnectivity.getNeConnectivityPK().getDestPort()));
            linkDataGoJsVo.setToIp(neConnectivity.getSrcNeip());
            linkDataGoJsVo.setFromIp(neConnectivity.getDestNeip());
            linkDataGoJsVo.setToName(Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getSrcNekey()).getNeDesc());
            linkDataGoJsVo.setFromName(Global.neKey_nmsNeDetail_map.get(neConnectivity.getNeConnectivityPK().getDestNekey()).getNeDesc());
            linkDataGoJsVoList.add(linkDataGoJsVo);
        }
        return linkDataGoJsVoList;
    }

    public ResponseModel deleteGroup(Integer groupId) {

        ResponseModel responseModel = new ResponseModel();
        try {
            Optional<GroupTopology> groupTopology = groupTopologyRepo.findById(groupId);
            if (groupTopology.isPresent()) {
                groupTopologyRepo.deleteById(groupId);
                responseModel.setType("SUCCESS");
                responseModel.setRemarks("THE GROUP HAS BEEN SUCCESSFULLY DELETED!!");
                List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                ResponseInfoModel responseInfoModel = new ResponseInfoModel(groupTopology.get().getGroupId(), groupTopology.get());
                responseInfoModelList.add(responseInfoModel);
                responseModel.setData(responseInfoModelList);
                return responseModel;
            } else {
                responseModel.setType("ERROR");
                responseModel.setRemarks("PLEASE ENTER CORRECT GROUP ID!!");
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
}
