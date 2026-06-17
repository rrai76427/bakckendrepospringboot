package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.utility.SnmpConstant;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 *
 * @author Sneha Prajapati
 */
@Service
@Transactional
public class MIBService {

    @Autowired
    EnterpriseRepositoryRepo enterpriseRepositoryRepo;

    @Autowired
    EnterpriseParamTemplateRepo enterpriseParamTemplateRepo;

    @Autowired
    NmsNeDetailRepo nmsNeDetailRepo;

    @Autowired
    EnterpriseSyntaxConfigRepo enterpriseSyntaxConfigRepo;

    @Autowired
    AppNmsUtilityService appNmsUtilityService;

    private final ObjectMapper objectMapper=new ObjectMapper();

    public List<EnterpriseSyntaxConfig> getEnterpriseSyntax(){

        return enterpriseSyntaxConfigRepo.findAll();
    }

    public ResponseModel createMIBTemplate(TemplateModel message){

        ResponseModel responseModel = new ResponseModel();
        try {
            boolean enterpriseRepositoryBool = enterpriseRepositoryRepo.existsByTemplateName(message.getTemplateName());
            if (enterpriseRepositoryBool) {
                responseModel.setType("ERROR");
                responseModel.setRemarks("TEMPLATE NAME IS ALREADY USED. PLEASE PROVIDE THE DIFFERENT TEMPLATE NAME!!");
                responseModel.setData(null);
                return responseModel;
            }
            for(TemplateDataModel templateDataModel : message.getTemplateData()){
                EnterpriseRepository enterpriseRepository = new EnterpriseRepository();
                EnterpriseRepositoryPK key = new EnterpriseRepositoryPK();
                key.setTemplateName(message.getTemplateName());
                key.setTrapOid(templateDataModel.getOid());
                enterpriseRepository.setEnterpriseRepositoryPK(key);
                enterpriseRepository.setParamName(templateDataModel.getDescr());
                enterpriseRepository.setSyntax(templateDataModel.getSyntax());
                enterpriseRepository.setInterpretation(templateDataModel.getInterpretation());
                enterpriseRepository.setUnit(templateDataModel.getUnit());
                enterpriseRepository.setMibDataType(templateDataModel.getDataType());
                enterpriseRepository.setNeType(Short.parseShort(message.getDeviceType()));
                enterpriseRepository.setDisplayFlag((short) 1);
                if(templateDataModel.getTemplateTableData() != null) {
                    enterpriseRepository.setTemplateTableData(objectMapper.readTree(objectMapper.writeValueAsString(templateDataModel.getTemplateTableData())));
                }
                enterpriseRepositoryRepo.save(enterpriseRepository);
            }
            responseModel.setType("SUCCESS");
            responseModel.setRemarks("THE TEMPLATE HAS BEEN SUCCESSFULLY CREATED!!");
            List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
            ResponseInfoModel responseInfoModel = new ResponseInfoModel();
            responseInfoModel.setId(message.getTemplateName());
            responseInfoModel.setValue(message.getTemplateData());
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

    public List<TemplatedLinkedTable> getMIBTemplateList() throws JsonProcessingException {

        List<EnterpriseRepository> enterpriseRepositoryList = enterpriseRepositoryRepo.findByDisplayFlag((short) 1);
        return returnTemplateLinkedTableList(enterpriseRepositoryList);
    }

    public List<NmsNeDetailModel> getNotLinkedDevice(String templateName){

        List<EnterpriseRepository> enterpriseRepositoryList = enterpriseRepositoryRepo.findByenterpriseRepositoryPKTemplateName(templateName);
        List<EnterpriseParamTemplate> enterpriseParamTemplateList = enterpriseParamTemplateRepo.findByenterpriseParamTemplatePKTemplateName(templateName);
        List<NmsNeDetail> nmsNeDetailInEnterpriseTemplateList = new ArrayList<>();
        for(EnterpriseParamTemplate enterpriseParamTemplate : enterpriseParamTemplateList){
            Optional<NmsNeDetail> nmsNeDetail = nmsNeDetailRepo.findById(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getNekey());
            nmsNeDetail.ifPresent(nmsNeDetailInEnterpriseTemplateList::add);
        }
        appNmsUtilityService.initializeSNMPNeDetail();
        List<NmsNeDetail> notLinkedNmsNeDetails = Global.snmpNeDetailList.stream()
                .filter(neDetail -> neDetail.getNeType().getNeType().equals(enterpriseRepositoryList.get(0).getNeType()))
                .filter(neDetail -> !nmsNeDetailInEnterpriseTemplateList.contains(neDetail))
                .distinct()
                .toList();
        return notLinkedNmsNeDetails.stream()
                .map(this::convertToNeDetails)
                .collect(Collectors.toList());
    }

    private NmsNeDetailModel convertToNeDetails(NmsNeDetail nmsNeDetail) {

        NmsNeDetailModel neDetails = new NmsNeDetailModel();
        neDetails.setNeDesc(nmsNeDetail.getNeDesc());
        neDetails.setNeGroup(nmsNeDetail.getNeGroup());
        neDetails.setNeKey(nmsNeDetail.getNekey());
        neDetails.setNeIp(nmsNeDetail.getNeIp());
        //neDetails.setNodeKey(nmsNeDetail.getNodeKey().getNodeKey());
        neDetails.setNeStatus(String.valueOf(nmsNeDetail.getNeStatus()));
        neDetails.setNeTypeStr(nmsNeDetail.getNeType().getNeDesc());
        neDetails.setNeType(nmsNeDetail.getNeType().getNeType());
        neDetails.setNodeId(nmsNeDetail.getNodeId());
        return neDetails;
    }

    public List<TemplatedLinkedTable> submitDeviceToBeLinked(TemplateDeviceLink message) throws JsonProcessingException {

        EnterpriseParamTemplate enterpriseParamTemplateObj = new EnterpriseParamTemplate();
        for(NmsNeDetailModel neDetails : message.getNeDetailsList()){
            EnterpriseParamTemplatePK enterpriseParamTemplatePK = new EnterpriseParamTemplatePK();
            enterpriseParamTemplatePK.setTemplateName(message.getTemplateName());
            enterpriseParamTemplatePK.setNekey(neDetails.getNeKey());
            enterpriseParamTemplateObj.setEnterpriseParamTemplatePK(enterpriseParamTemplatePK);
            enterpriseParamTemplateObj.setNeType(neDetails.getNeType());
            enterpriseParamTemplateObj.setUpdatedOn(new Date());
            enterpriseParamTemplateRepo.save(enterpriseParamTemplateObj);
        }
        List<EnterpriseRepository> enterpriseRepositoryList = enterpriseRepositoryRepo.findByenterpriseRepositoryPKTemplateName(message.getTemplateName());

        return returnTemplateLinkedTableList(enterpriseRepositoryList);
    }

    private List<TemplatedLinkedTable> returnTemplateLinkedTableList(List<EnterpriseRepository> enterpriseRepositoryList) throws JsonProcessingException {

        Map<String, List<LinkedToModel>> linkedToMap = new LinkedHashMap<>();
        Map<String, List<TemplateDataModel>> templateDataMap = new LinkedHashMap<>();
        Map<String, Short> templateNameDeviceTypeMap = new LinkedHashMap<>();
        List<TemplatedLinkedTable> templatedLinkedTableList = new ArrayList<>();
        for(EnterpriseRepository enterpriseRepository : enterpriseRepositoryList){
            List<LinkedToModel> linkedToList;
            if(!linkedToMap.containsKey(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName())){
                linkedToList = new ArrayList<>();
                List<EnterpriseParamTemplate> enterpriseParamTemplateList = enterpriseParamTemplateRepo.findByenterpriseParamTemplatePKTemplateName(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName());
                for(EnterpriseParamTemplate enterpriseParamTemplate : enterpriseParamTemplateList){
                    LinkedToModel linkedToModel = new LinkedToModel(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getNekey(), Global.neKey_nmsNeDetail_map.get(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getNekey()).getNeDesc());
                    linkedToList.add(linkedToModel);
                }
            } else {
                linkedToList = linkedToMap.get(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName());
                List<EnterpriseParamTemplate> enterpriseParamTemplateList = enterpriseParamTemplateRepo.findByenterpriseParamTemplatePKTemplateName(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName());
                for(EnterpriseParamTemplate enterpriseParamTemplate : enterpriseParamTemplateList){
                    LinkedToModel linkedToModel = new LinkedToModel(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getNekey(), Global.neKey_nmsNeDetail_map.get(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getNekey()).getNeDesc());
                    if(!linkedToList.contains(linkedToModel)){
                        linkedToList.add(linkedToModel);
                    }
                }
            }
            linkedToMap.put(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName(), linkedToList);
            List<TemplateDataModel> templateDataModelList;
            if(!templateDataMap.containsKey(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName())){
                templateDataModelList = new ArrayList<>();
            } else {
                templateDataModelList = templateDataMap.get(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName());
            }
            TemplateDataModel templateDataModel = new TemplateDataModel();
            templateDataModel.setDescr(enterpriseRepository.getParamName());
            templateDataModel.setUnit(enterpriseRepository.getUnit());
            templateDataModel.setInterpretation(enterpriseRepository.getInterpretation());
            templateDataModel.setSyntax(enterpriseRepository.getSyntax());
            templateDataModel.setOid(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid());
            templateDataModel.setDataType(enterpriseRepository.getMibDataType());
            if(enterpriseRepository.getTemplateTableData() != null) {
                templateDataModel.setTemplateTableData(objectMapper.readTree(objectMapper.writeValueAsString(enterpriseRepository.getTemplateTableData())));
            }
            if(!templateNameDeviceTypeMap.containsKey(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName())){
                templateNameDeviceTypeMap.put(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName(),enterpriseRepository.getNeType());
            }
            templateDataModelList.add(templateDataModel);
            templateDataMap.put(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName(), templateDataModelList);
        }
        for(String templateName : linkedToMap.keySet()){
            TemplatedLinkedTable templatedLinkedTable = new TemplatedLinkedTable();
            templatedLinkedTable.setTemplateName(templateName);
            templatedLinkedTable.setNeType(templateNameDeviceTypeMap.get(templateName).toString());
            templatedLinkedTable.setNeTypeStr(Global.neType_NmsNeType_map.get(templateNameDeviceTypeMap.get(templateName).toString()).getNeDesc());
            templatedLinkedTable.setLinkedTo(linkedToMap.get(templateName));
            templatedLinkedTable.setTemplateData(templateDataMap.get(templateName));
            templatedLinkedTableList.add(templatedLinkedTable);
        }
        return templatedLinkedTableList;
    }

    public List<Object> deleteMibTemplateByTemplateName(String templateName) {

        return enterpriseRepositoryRepo.deleteByenterpriseRepositoryPKTemplateName(templateName);
    }

    public boolean editMibTemplateByTemplateName(TemplateModel message) throws JsonProcessingException {

        boolean enterpriseRepositoryBool = enterpriseRepositoryRepo.existsByTemplateName(message.getTemplateName());
        if (!enterpriseRepositoryBool) {
            return false;
        }
        enterpriseRepositoryRepo.deleteByenterpriseRepositoryPKTemplateName(message.getTemplateName());
        for(TemplateDataModel templateDataModel : message.getTemplateData()){
            EnterpriseRepository enterpriseRepository = new EnterpriseRepository();
            EnterpriseRepositoryPK key = new EnterpriseRepositoryPK();
            key.setTemplateName(message.getTemplateName());
            key.setTrapOid(templateDataModel.getOid());
            enterpriseRepository.setEnterpriseRepositoryPK(key);
            enterpriseRepository.setParamName(templateDataModel.getDescr());
            enterpriseRepository.setSyntax(templateDataModel.getSyntax());
            enterpriseRepository.setInterpretation(templateDataModel.getInterpretation());
            enterpriseRepository.setUnit(templateDataModel.getUnit());
            enterpriseRepository.setMibDataType(templateDataModel.getDataType());
            enterpriseRepository.setNeType(Short.parseShort(message.getDeviceType()));
            enterpriseRepository.setDisplayFlag((short) 1);
            if(templateDataModel.getTemplateTableData() != null) {
                enterpriseRepository.setTemplateTableData(objectMapper.readTree(objectMapper.writeValueAsString(templateDataModel.getTemplateTableData())));
            }
            enterpriseRepositoryRepo.save(enterpriseRepository);
        }
        return true;
    }

    public ResponseModel setDefaultEnterprise(String templateName, String trapOid, String neType) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<EnterpriseRepository> enterpriseRepositoryList = enterpriseRepositoryRepo.findByneType(Short.parseShort(neType));
            for (EnterpriseRepository enterpriseRepository : enterpriseRepositoryList) {
                if (enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName().equals(templateName) && enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid().equals(trapOid)) {
                    enterpriseRepository.setAutoDiscoveryDefaultFlag(SnmpConstant.DEFAULT_ENTERPRISE);
                    responseModel.setType("SUCCESS");
                    responseModel.setRemarks("THE ENTERPRISE HAS BEEN SET DEFAULT SUCCESSFULLY !!");
                    List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                    ResponseInfoModel responseInfoModel = new ResponseInfoModel(enterpriseRepository.getEnterpriseRepositoryPK(), enterpriseRepository);
                    responseInfoModelList.add(responseInfoModel);
                    responseModel.setData(responseInfoModelList);
                } else {
                    enterpriseRepository.setAutoDiscoveryDefaultFlag(SnmpConstant.NON_DEFAULT_ENTERPRISE);
                }
                enterpriseRepositoryRepo.save(enterpriseRepository);
            }
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public List<TemplatedLinkedTable> deLinkDeviceMIB(TemplateDeviceDeLink message) throws JsonProcessingException {

        for(String neKey : message.getNeKey()){
            EnterpriseParamTemplatePK enterpriseParamTemplatePK = new EnterpriseParamTemplatePK();
            enterpriseParamTemplatePK.setTemplateName(message.getTemplateName());
            enterpriseParamTemplatePK.setNekey(neKey);
            enterpriseParamTemplateRepo.deleteById(enterpriseParamTemplatePK);
        }
        List<EnterpriseRepository> enterpriseRepositoryList = enterpriseRepositoryRepo.findByenterpriseRepositoryPKTemplateName(message.getTemplateName());
        return returnTemplateLinkedTableList(enterpriseRepositoryList);
    }

}
