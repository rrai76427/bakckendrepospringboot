package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.specification.NmsSnmpSpecification;
import com.crl.nms.utility.AppConstant;
import com.crl.nms.utility.AppNmsUtility;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.utility.SnmpConstant;
import com.crl.nms.vo.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 *
 * @author Sneha Prajapati
 */

@Service
@Transactional
public class SnmpServices {

    private final ObjectMapper objectMapper=new ObjectMapper();

    @Autowired
    IfAdminStatusRepo adminStatusRepo;

    @Autowired
    IfDescriptionRepo descriptionRepo;

    @Autowired
    IfIndexRepo indexRepo;

    @Autowired
    IfInDiscardsRepo inDiscardsRepo;

    @Autowired
    IfInErrorsRepo inErrorsRepo;

    @Autowired
    IfInNUcastPktsRepo inNUcastPktsRepo;

    @Autowired
    IfInOctetsRepo inOctetsRepo;

    @Autowired
    IfInUcastPktsRepo inUcastPktsRepo;

    @Autowired
    IfInUnknownProtosRepo inUnknownProtosRepo;

    @Autowired
    IfLastChangeRepo lastChangeRepo;

    @Autowired
    IfMtuRepo mtuRepo;

    @Autowired
    IfOperStatusRepo operStatusRepo;

    @Autowired
    IfOutDiscardsRepo outDiscardsRepo;

    @Autowired
    IfOutErrorsRepo outErrorsRepo;

    @Autowired
    IfOutNUcastPktsRepo outNUcastPktsRepo;

    @Autowired
    IfOutOctetsRepo outOctetsRepo;

    @Autowired
    IfOutQlenRepo outQlenRepo;

    @Autowired
    IfOutUcastPktsRepo outUcastPktsRepo;

    @Autowired
    IfPhysAddressRepo physAddressRepo;

    @Autowired
    IfSpecificRepo specificRepo;

    @Autowired
    IfSpeedRepo speedRepo;

    @Autowired
    IfTypeRepo typeRepo;

    @Autowired
    SnmpProfileTemplateRepo snmpProfileTemplateRepo;

    @Autowired
    NmsNeSnmpConfigRepo nmsNeSnmpConfigRepo;

    @Autowired
    NmsInfoEventRepo nmsInfoEventRepo;

    @Autowired
    NmsNeDetailRepo nmsNeDetailRepo;

    @Autowired
    NmsNeTypesRepo nmsNeTypesRepo;

    @Autowired
    AuthenticationProtocolEnumRepo authenticationProtocolEnumRepo;

    @Autowired
    PrivacyProtocolEnumRepo privacyProtocolEnumRepo;

    @Autowired
    SnmpEnterpriseInfoRepository snmpEnterpriseInfoRepository;

    @Autowired
    EnterpriseRepositoryRepo enterpriseRepositoryRepo;

    public List<SnmpDetailsModel> getIfAdminStatus(){

        List<IfAdminStatus> ifAdminStatusList = adminStatusRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfAdminStatus ifAdminStatus : ifAdminStatusList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifAdminStatus.getIfAdminStatusPK().getNeKey());
            snmpDetailsModel.setParamName(ifAdminStatus.getParamName());
            snmpDetailsModel.setParamValue(ifAdminStatus.getParamValue());
            snmpDetailsModel.setTrapOid(ifAdminStatus.getIfAdminStatusPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifAdminStatus.getIfAdminStatusPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfAdminStatusPage(PageRequest pagerequest){

        Page<IfAdminStatus> ifAdminStatusList = adminStatusRepo.findAll(pagerequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfAdminStatus ifAdminStatus : ifAdminStatusList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifAdminStatus.getIfAdminStatusPK().getNeKey());
            snmpDetailsModel.setParamName(ifAdminStatus.getParamName());
            snmpDetailsModel.setParamValue(ifAdminStatus.getParamValue());
            snmpDetailsModel.setTrapOid(ifAdminStatus.getIfAdminStatusPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifAdminStatus.getIfAdminStatusPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfDescription(){

        List<IfDescription> ifDescriptionList = descriptionRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfDescription ifDescription : ifDescriptionList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifDescription.getIfDescriptionPK().getNeKey());
            snmpDetailsModel.setParamName(ifDescription.getParamName());
            snmpDetailsModel.setParamValue(ifDescription.getParamValue());
            snmpDetailsModel.setTrapOid(ifDescription.getIfDescriptionPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifDescription.getIfDescriptionPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfDescriptionPage(PageRequest pagerequest){

        Page<IfDescription> ifDescriptionList = descriptionRepo.findAll(pagerequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfDescription ifDescription : ifDescriptionList) {
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifDescription.getIfDescriptionPK().getNeKey());
            snmpDetailsModel.setParamName(ifDescription.getParamName());
            snmpDetailsModel.setParamValue(ifDescription.getParamValue());
            snmpDetailsModel.setTrapOid(ifDescription.getIfDescriptionPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifDescription.getIfDescriptionPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfIndex(){

        List<IfIndex> ifIndexList = indexRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfIndex ifIndex : ifIndexList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifIndex.getIfIndexPK().getNeKey());
            snmpDetailsModel.setParamName(ifIndex.getParamName());
            snmpDetailsModel.setParamValue(ifIndex.getParamValue());
            snmpDetailsModel.setTrapOid(ifIndex.getIfIndexPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifIndex.getIfIndexPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfIndexPage(PageRequest pagerequest){

        Page<IfIndex> ifIndexList = indexRepo.findAll(pagerequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfIndex ifIndex : ifIndexList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifIndex.getIfIndexPK().getNeKey());
            snmpDetailsModel.setParamName(ifIndex.getParamName());
            snmpDetailsModel.setParamValue(ifIndex.getParamValue());
            snmpDetailsModel.setTrapOid(ifIndex.getIfIndexPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifIndex.getIfIndexPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfInDiscards(){

        List<IfInDiscards> ifInDiscardsList = inDiscardsRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfInDiscards ifInDiscards : ifInDiscardsList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifInDiscards.getIfInDiscardsPK().getNeKey());
            snmpDetailsModel.setParamName(ifInDiscards.getParamName());
            snmpDetailsModel.setParamValue(ifInDiscards.getParamValue());
            snmpDetailsModel.setTrapOid(ifInDiscards.getIfInDiscardsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifInDiscards.getIfInDiscardsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfInDiscardsPage(PageRequest pagerequest){

        Page<IfInDiscards> ifInDiscardsList = inDiscardsRepo.findAll(pagerequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfInDiscards ifInDiscards : ifInDiscardsList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifInDiscards.getIfInDiscardsPK().getNeKey());
            snmpDetailsModel.setParamName(ifInDiscards.getParamName());
            snmpDetailsModel.setParamValue(ifInDiscards.getParamValue());
            snmpDetailsModel.setTrapOid(ifInDiscards.getIfInDiscardsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifInDiscards.getIfInDiscardsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfInErrors(){

        List<IfInErrors> ifInErrorsList = inErrorsRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfInErrors ifInErrors : ifInErrorsList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifInErrors.getIfInErrorsPK().getNeKey());
            snmpDetailsModel.setParamName(ifInErrors.getParamName());
            snmpDetailsModel.setParamValue(ifInErrors.getParamValue());
            snmpDetailsModel.setTrapOid(ifInErrors.getIfInErrorsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifInErrors.getIfInErrorsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfInErrorsPage(PageRequest pagerequest){

        Page<IfInErrors> ifInErrorsList = inErrorsRepo.findAll(pagerequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfInErrors ifInErrors : ifInErrorsList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifInErrors.getIfInErrorsPK().getNeKey());
            snmpDetailsModel.setParamName(ifInErrors.getParamName());
            snmpDetailsModel.setParamValue(ifInErrors.getParamValue());
            snmpDetailsModel.setTrapOid(ifInErrors.getIfInErrorsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifInErrors.getIfInErrorsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfInNUcastPkts(){

        List<IfInNUcastPkts> ifInNUcastPktsList = inNUcastPktsRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfInNUcastPkts ifInNUcastPkts : ifInNUcastPktsList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifInNUcastPkts.getIfInNUcastPktsPK().getNeKey());
            snmpDetailsModel.setParamName(ifInNUcastPkts.getParamName());
            snmpDetailsModel.setParamValue(ifInNUcastPkts.getParamValue());
            snmpDetailsModel.setTrapOid(ifInNUcastPkts.getIfInNUcastPktsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifInNUcastPkts.getIfInNUcastPktsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfInNUcastPktsPage(PageRequest pagerequest){

        Page<IfInNUcastPkts> ifInNUcastPktsList = inNUcastPktsRepo.findAll(pagerequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfInNUcastPkts ifInNUcastPkts : ifInNUcastPktsList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifInNUcastPkts.getIfInNUcastPktsPK().getNeKey());
            snmpDetailsModel.setParamName(ifInNUcastPkts.getParamName());
            snmpDetailsModel.setParamValue(ifInNUcastPkts.getParamValue());
            snmpDetailsModel.setTrapOid(ifInNUcastPkts.getIfInNUcastPktsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifInNUcastPkts.getIfInNUcastPktsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfInOctets(){

        List<IfInOctets> ifInOctetsList = inOctetsRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfInOctets ifInOctets : ifInOctetsList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifInOctets.getIfInOctetsPK().getNeKey());
            snmpDetailsModel.setParamName(ifInOctets.getParamName());
            snmpDetailsModel.setParamValue(ifInOctets.getParamValue());
            snmpDetailsModel.setTrapOid(ifInOctets.getIfInOctetsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifInOctets.getIfInOctetsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfInOctetsPage(PageRequest pageRequest){

        Page<IfInOctets> ifInOctetsList = inOctetsRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfInOctets ifInOctets : ifInOctetsList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifInOctets.getIfInOctetsPK().getNeKey());
            snmpDetailsModel.setParamName(ifInOctets.getParamName());
            snmpDetailsModel.setParamValue(ifInOctets.getParamValue());
            snmpDetailsModel.setTrapOid(ifInOctets.getIfInOctetsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifInOctets.getIfInOctetsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfInUcastPkts(){

        List<IfInUcastPkts> ifInUcastPktsList = inUcastPktsRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfInUcastPkts ifInUcastPkts : ifInUcastPktsList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifInUcastPkts.getIfInUcastPktsPK().getNeKey());
            snmpDetailsModel.setParamName(ifInUcastPkts.getParamName());
            snmpDetailsModel.setParamValue(ifInUcastPkts.getParamValue());
            snmpDetailsModel.setTrapOid(ifInUcastPkts.getIfInUcastPktsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifInUcastPkts.getIfInUcastPktsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfInUcastPktsPage(PageRequest pageRequest){

        Page<IfInUcastPkts> ifInUcastPktsList = inUcastPktsRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfInUcastPkts ifInUcastPkts : ifInUcastPktsList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifInUcastPkts.getIfInUcastPktsPK().getNeKey());
            snmpDetailsModel.setParamName(ifInUcastPkts.getParamName());
            snmpDetailsModel.setParamValue(ifInUcastPkts.getParamValue());
            snmpDetailsModel.setTrapOid(ifInUcastPkts.getIfInUcastPktsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifInUcastPkts.getIfInUcastPktsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfInUnknownProtos(){

        List<IfInUnknownProtos> ifInUnknownProtosList = inUnknownProtosRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfInUnknownProtos ifInUnknownProtos : ifInUnknownProtosList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifInUnknownProtos.getIfInUnknownProtosPK().getNeKey());
            snmpDetailsModel.setParamName(ifInUnknownProtos.getParamName());
            snmpDetailsModel.setParamValue(ifInUnknownProtos.getParamValue());
            snmpDetailsModel.setTrapOid(ifInUnknownProtos.getIfInUnknownProtosPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifInUnknownProtos.getIfInUnknownProtosPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfInUnknownProtosPage(PageRequest pageRequest){

        Page<IfInUnknownProtos> ifInUnknownProtosList = inUnknownProtosRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfInUnknownProtos ifInUnknownProtos : ifInUnknownProtosList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifInUnknownProtos.getIfInUnknownProtosPK().getNeKey());
            snmpDetailsModel.setParamName(ifInUnknownProtos.getParamName());
            snmpDetailsModel.setParamValue(ifInUnknownProtos.getParamValue());
            snmpDetailsModel.setTrapOid(ifInUnknownProtos.getIfInUnknownProtosPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifInUnknownProtos.getIfInUnknownProtosPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfLastChange(){

        List<IfLastChange> ifLastChangeList = lastChangeRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfLastChange ifLastChange : ifLastChangeList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifLastChange.getIfLastChangePK().getNeKey());
            snmpDetailsModel.setParamName(ifLastChange.getParamName());
            snmpDetailsModel.setParamValue(ifLastChange.getParamValue());
            snmpDetailsModel.setTrapOid(ifLastChange.getIfLastChangePK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifLastChange.getIfLastChangePK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfLastChangePage(PageRequest pageRequest){

        Page<IfLastChange> ifLastChangeList = lastChangeRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfLastChange ifLastChange : ifLastChangeList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifLastChange.getIfLastChangePK().getNeKey());
            snmpDetailsModel.setParamName(ifLastChange.getParamName());
            snmpDetailsModel.setParamValue(ifLastChange.getParamValue());
            snmpDetailsModel.setTrapOid(ifLastChange.getIfLastChangePK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifLastChange.getIfLastChangePK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfMtu(){

        List<IfMtu> ifMtuList = mtuRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfMtu ifMtu : ifMtuList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifMtu.getIfMtuPK().getNeKey());
            snmpDetailsModel.setParamName(ifMtu.getParamName());
            snmpDetailsModel.setParamValue(ifMtu.getParamValue());
            snmpDetailsModel.setTrapOid(ifMtu.getIfMtuPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifMtu.getIfMtuPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfMtuPage(PageRequest pageRequest){

        Page<IfMtu> ifMtuList = mtuRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfMtu ifMtu : ifMtuList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifMtu.getIfMtuPK().getNeKey());
            snmpDetailsModel.setParamName(ifMtu.getParamName());
            snmpDetailsModel.setParamValue(ifMtu.getParamValue());
            snmpDetailsModel.setTrapOid(ifMtu.getIfMtuPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifMtu.getIfMtuPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOperStatus(){

        List<IfOperStatus> ifOperStatusList = operStatusRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOperStatus ifOperStatus : ifOperStatusList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOperStatus.getIfOperStatusPK().getNeKey());
            snmpDetailsModel.setParamName(ifOperStatus.getParamName());
            snmpDetailsModel.setParamValue(ifOperStatus.getParamValue());
            snmpDetailsModel.setTrapOid(ifOperStatus.getIfOperStatusPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOperStatus.getIfOperStatusPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOperStatusPage(PageRequest pageRequest){

        Page<IfOperStatus> ifOperStatusList = operStatusRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOperStatus ifOperStatus : ifOperStatusList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOperStatus.getIfOperStatusPK().getNeKey());
            snmpDetailsModel.setParamName(ifOperStatus.getParamName());
            snmpDetailsModel.setParamValue(ifOperStatus.getParamValue());
            snmpDetailsModel.setTrapOid(ifOperStatus.getIfOperStatusPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOperStatus.getIfOperStatusPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOutDiscards(){

        List<IfOutDiscards> ifOutDiscardsList = outDiscardsRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOutDiscards ifOutDiscards : ifOutDiscardsList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOutDiscards.getIfOutDiscardsPK().getNeKey());
            snmpDetailsModel.setParamName(ifOutDiscards.getParamName());
            snmpDetailsModel.setParamValue(ifOutDiscards.getParamValue());
            snmpDetailsModel.setTrapOid(ifOutDiscards.getIfOutDiscardsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOutDiscards.getIfOutDiscardsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOutDiscardsPage(PageRequest pageRequest){

        Page<IfOutDiscards> ifOutDiscardsList = outDiscardsRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOutDiscards ifOutDiscards : ifOutDiscardsList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOutDiscards.getIfOutDiscardsPK().getNeKey());
            snmpDetailsModel.setParamName(ifOutDiscards.getParamName());
            snmpDetailsModel.setParamValue(ifOutDiscards.getParamValue());
            snmpDetailsModel.setTrapOid(ifOutDiscards.getIfOutDiscardsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOutDiscards.getIfOutDiscardsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOutErrors(){

        List<IfOutErrors> ifOutErrorsList = outErrorsRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOutErrors ifOutErrors : ifOutErrorsList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOutErrors.getIfOutErrorsPK().getNeKey());
            snmpDetailsModel.setParamName(ifOutErrors.getParamName());
            snmpDetailsModel.setParamValue(ifOutErrors.getParamValue());
            snmpDetailsModel.setTrapOid(ifOutErrors.getIfOutErrorsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOutErrors.getIfOutErrorsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOutErrorsPage(PageRequest pageRequest){

        Page<IfOutErrors> ifOutErrorsList = outErrorsRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOutErrors ifOutErrors : ifOutErrorsList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOutErrors.getIfOutErrorsPK().getNeKey());
            snmpDetailsModel.setParamName(ifOutErrors.getParamName());
            snmpDetailsModel.setParamValue(ifOutErrors.getParamValue());
            snmpDetailsModel.setTrapOid(ifOutErrors.getIfOutErrorsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOutErrors.getIfOutErrorsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOutNUcastPkts(){

        List<IfOutNUcastPkts> ifOutNUcastPktsList = outNUcastPktsRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOutNUcastPkts ifOutNUcastPkts : ifOutNUcastPktsList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOutNUcastPkts.getIfOutNUcastPktsPK().getNeKey());
            snmpDetailsModel.setParamName(ifOutNUcastPkts.getParamName());
            snmpDetailsModel.setParamValue(ifOutNUcastPkts.getParamValue());
            snmpDetailsModel.setTrapOid(ifOutNUcastPkts.getIfOutNUcastPktsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOutNUcastPkts.getIfOutNUcastPktsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOutNUcastPktsPage(PageRequest pageRequest){

        Page<IfOutNUcastPkts> ifOutNUcastPktsList = outNUcastPktsRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOutNUcastPkts ifOutNUcastPkts : ifOutNUcastPktsList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOutNUcastPkts.getIfOutNUcastPktsPK().getNeKey());
            snmpDetailsModel.setParamName(ifOutNUcastPkts.getParamName());
            snmpDetailsModel.setParamValue(ifOutNUcastPkts.getParamValue());
            snmpDetailsModel.setTrapOid(ifOutNUcastPkts.getIfOutNUcastPktsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOutNUcastPkts.getIfOutNUcastPktsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOutOctets(){

        List<IfOutOctets> ifOutOctetsList = outOctetsRepo.findAll();
        List<SnmpDetailsModel> returndata = new ArrayList<>();
        for(IfOutOctets ifOutOctets : ifOutOctetsList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOutOctets.getIfOutOctetsPK().getNeKey());
            snmpDetailsModel.setParamName(ifOutOctets.getParamName());
            snmpDetailsModel.setParamValue(ifOutOctets.getParamValue());
            snmpDetailsModel.setTrapOid(ifOutOctets.getIfOutOctetsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOutOctets.getIfOutOctetsPK().getUpdatedOn().toString());
            returndata.add(snmpDetailsModel);
        }
        return returndata;
    }

    public List<SnmpDetailsModel> getIfOutOctetsPage(PageRequest pageRequest){

        Page<IfOutOctets> ifOutOctetsList = outOctetsRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOutOctets ifOutOctets : ifOutOctetsList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOutOctets.getIfOutOctetsPK().getNeKey());
            snmpDetailsModel.setParamName(ifOutOctets.getParamName());
            snmpDetailsModel.setParamValue(ifOutOctets.getParamValue());
            snmpDetailsModel.setTrapOid(ifOutOctets.getIfOutOctetsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOutOctets.getIfOutOctetsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOutQlen(){

        List<IfOutQlen> ifOutQlenList = outQlenRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOutQlen ifOutQlen : ifOutQlenList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOutQlen.getIfOutQlenPK().getNeKey());
            snmpDetailsModel.setParamName(ifOutQlen.getParamName());
            snmpDetailsModel.setParamValue(ifOutQlen.getParamValue());
            snmpDetailsModel.setTrapOid(ifOutQlen.getIfOutQlenPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOutQlen.getIfOutQlenPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOutQlenPage(PageRequest pageRequest){

        Page<IfOutQlen> ifOutQlenList = outQlenRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOutQlen ifOutQlen : ifOutQlenList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOutQlen.getIfOutQlenPK().getNeKey());
            snmpDetailsModel.setParamName(ifOutQlen.getParamName());
            snmpDetailsModel.setParamValue(ifOutQlen.getParamValue());
            snmpDetailsModel.setTrapOid(ifOutQlen.getIfOutQlenPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOutQlen.getIfOutQlenPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOutUcastPkts(){

        List<IfOutUcastPkts> ifOutUcastPktsList = outUcastPktsRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOutUcastPkts ifOutUcastPkts : ifOutUcastPktsList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOutUcastPkts.getIfOutUcastPktsPK().getNeKey());
            snmpDetailsModel.setParamName(ifOutUcastPkts.getParamName());
            snmpDetailsModel.setParamValue(ifOutUcastPkts.getParamValue());
            snmpDetailsModel.setTrapOid(ifOutUcastPkts.getIfOutUcastPktsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOutUcastPkts.getIfOutUcastPktsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfOutUcastPktsPage(PageRequest pageRequest){

        Page<IfOutUcastPkts> ifOutUcastPktsList = outUcastPktsRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfOutUcastPkts ifOutUcastPkts : ifOutUcastPktsList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifOutUcastPkts.getIfOutUcastPktsPK().getNeKey());
            snmpDetailsModel.setParamName(ifOutUcastPkts.getParamName());
            snmpDetailsModel.setParamValue(ifOutUcastPkts.getParamValue());
            snmpDetailsModel.setTrapOid(ifOutUcastPkts.getIfOutUcastPktsPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifOutUcastPkts.getIfOutUcastPktsPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfPhysAddress(){

        List<IfPhysAddress> ifPhysAddressesList = physAddressRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfPhysAddress ifPhysAddress : ifPhysAddressesList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifPhysAddress.getIfPhysAddressPK().getNeKey());
            snmpDetailsModel.setParamName(ifPhysAddress.getParamName());
            snmpDetailsModel.setParamValue(ifPhysAddress.getParamValue());
            snmpDetailsModel.setTrapOid(ifPhysAddress.getIfPhysAddressPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifPhysAddress.getIfPhysAddressPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfPhysAddressPage(PageRequest pageRequest){

        Page<IfPhysAddress> ifPhysAddressesList = physAddressRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfPhysAddress ifPhysAddress : ifPhysAddressesList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifPhysAddress.getIfPhysAddressPK().getNeKey());
            snmpDetailsModel.setParamName(ifPhysAddress.getParamName());
            snmpDetailsModel.setParamValue(ifPhysAddress.getParamValue());
            snmpDetailsModel.setTrapOid(ifPhysAddress.getIfPhysAddressPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifPhysAddress.getIfPhysAddressPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfSpecific(){

        List<IfSpecific> ifSpecificList = specificRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfSpecific ifSpecific : ifSpecificList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifSpecific.getIfSpecificPK().getNeKey());
            snmpDetailsModel.setParamName(ifSpecific.getParamName());
            snmpDetailsModel.setParamValue(ifSpecific.getParamValue());
            snmpDetailsModel.setTrapOid(ifSpecific.getIfSpecificPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifSpecific.getIfSpecificPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfSpecificPage(PageRequest pageRequest){

        Page<IfSpecific> ifSpecificList = specificRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfSpecific ifSpecific : ifSpecificList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifSpecific.getIfSpecificPK().getNeKey());
            snmpDetailsModel.setParamName(ifSpecific.getParamName());
            snmpDetailsModel.setParamValue(ifSpecific.getParamValue());
            snmpDetailsModel.setTrapOid(ifSpecific.getIfSpecificPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifSpecific.getIfSpecificPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfSpeed(){

        List<IfSpeed> ifSpeedList = speedRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfSpeed ifSpeed : ifSpeedList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifSpeed.getIfSpeedPK().getNeKey());
            snmpDetailsModel.setParamName(ifSpeed.getParamName());
            snmpDetailsModel.setParamValue(ifSpeed.getParamValue());
            snmpDetailsModel.setTrapOid(ifSpeed.getIfSpeedPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifSpeed.getIfSpeedPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfSpeedPage(PageRequest pageRequest){

        Page<IfSpeed> ifSpeedList = speedRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfSpeed ifSpeed : ifSpeedList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifSpeed.getIfSpeedPK().getNeKey());
            snmpDetailsModel.setParamName(ifSpeed.getParamName());
            snmpDetailsModel.setParamValue(ifSpeed.getParamValue());
            snmpDetailsModel.setTrapOid(ifSpeed.getIfSpeedPK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifSpeed.getIfSpeedPK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfType(){

        List<IfType> ifTypeList = typeRepo.findAll();
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfType ifType : ifTypeList){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifType.getIfTypePK().getNeKey());
            snmpDetailsModel.setParamName(ifType.getParamName());
            snmpDetailsModel.setParamValue(ifType.getParamValue());
            snmpDetailsModel.setTrapOid(ifType.getIfTypePK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifType.getIfTypePK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public List<SnmpDetailsModel> getIfTypePage(PageRequest pageRequest){

        Page<IfType> ifTypeList = typeRepo.findAll(pageRequest);
        List<SnmpDetailsModel> returnData = new ArrayList<>();
        for(IfType ifType : ifTypeList.getContent()){
            SnmpDetailsModel snmpDetailsModel = new SnmpDetailsModel();
            snmpDetailsModel.setNeKey(ifType.getIfTypePK().getNeKey());
            snmpDetailsModel.setParamName(ifType.getParamName());
            snmpDetailsModel.setParamValue(ifType.getParamValue());
            snmpDetailsModel.setTrapOid(ifType.getIfTypePK().getTrapOid());
            snmpDetailsModel.setUpdatedOn(ifType.getIfTypePK().getUpdatedOn().toString());
            returnData.add(snmpDetailsModel);
        }
        return returnData;
    }

    public Map<Integer, String> getPortCount(String nekey){

        Map<Integer, String> returnData = new HashMap<>();
        List<String> portName = descriptionRepo.findDistinctParamValue(nekey);
        int count = 0;
        for(String port : portName){
            count = count + 1;
            returnData.put(count, port);
        }
        return returnData;
    }

    public Map<String, String> getDeviceTypeForBulkSnmpProfile() {

        Map<String, String> map = new LinkedHashMap<>();
        List<NmsNeTypes> allTypes = nmsNeTypesRepo.findAll();
        for (NmsNeTypes type : allTypes) {
            if (type.getNeType() > AppConstant.WORKSTATION && type.getNeType() > AppConstant.SERVER) {
                map.put(String.valueOf(type.getNeType()), type.getNeDesc());
            }
        }
        return map;
    }

    public List<ResponseInfoModel> getSnmpProfile() {

        List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
        List<SnmpProfileTemplate> allTypes = snmpProfileTemplateRepo.findAll();
        for (SnmpProfileTemplate type : allTypes) {
            ResponseInfoModel responseInfoModel = new ResponseInfoModel();
            responseInfoModel.setId(type.getProfileId());
            responseInfoModel.setValue(type.getProfileName());
            responseInfoModelList.add(responseInfoModel);
        }
        return responseInfoModelList;
    }

    public String getSnmpProfileCount() {

        List<SnmpProfileTemplate> allProfiles = snmpProfileTemplateRepo.findAll();
        return String.valueOf(allProfiles.size());
    }

    public void submitAddNEwithSNMPProfile(AddDeviceModel addSnmp) {

        SnmpProfileTemplate snmpData = new SnmpProfileTemplate();
        if(addSnmp.getSnmpVersion().equals("1") || addSnmp.getSnmpVersion().equals("2")){
            snmpData.setContextName("NA");
            snmpData.setProfileName(addSnmp.getProfileName());
            snmpData.setSnmpCommunity(addSnmp.getCommunity());
            snmpData.setSnmpPort(Integer.parseInt(addSnmp.getPort()));
            snmpData.setSnmpRetries(Short.parseShort(addSnmp.getRetries()));
            snmpData.setSnmpTimeout(Short.parseShort(addSnmp.getTimeout()));
            snmpData.setSnmpV3Authprotocol("NA");
            snmpData.setSnmpV3Pass("NA");
            snmpData.setSnmpV3Privacypass("NA");
            snmpData.setSnmpV3Privacyprotocol("NA");
            snmpData.setSnmpV3Security(Short.parseShort("0"));
            snmpData.setSnmpV3User("NA");
            snmpData.setSnmpVersion(Short.parseShort(addSnmp.getSnmpVersion()));
            snmpData.setUpdatedBy(addSnmp.getUserName());
            snmpData.setUpdatedOn(AppNmsUtility.returnCurrUtilDate_Sec());
            snmpData.setNeType(Short.parseShort(addSnmp.getDeviceType()));
        }
        else if(addSnmp.getSnmpVersion().equals("3")) {
            snmpData.setContextName(addSnmp.getSnmpContext());
            snmpData.setProfileName(addSnmp.getProfileName());
            snmpData.setSnmpCommunity("NA");
            snmpData.setSnmpPort(Integer.parseInt(addSnmp.getPort()));
            snmpData.setSnmpRetries(Short.parseShort(addSnmp.getRetries()));
            snmpData.setSnmpTimeout(Short.parseShort(addSnmp.getTimeout()));
            snmpData.setSnmpV3Authprotocol(addSnmp.getAuthProtocol());
            snmpData.setSnmpV3Pass(addSnmp.getAuthPassphrase());
            snmpData.setSnmpV3Privacypass(addSnmp.getPrivacyPassPhrase());
            snmpData.setSnmpV3Privacyprotocol(addSnmp.getPrivacyProtocol());
            snmpData.setSnmpV3Security(Short.parseShort(addSnmp.getSecurityType()));
            snmpData.setSnmpV3User(addSnmp.getUsernameSNMP());
            snmpData.setSnmpVersion(Short.parseShort(addSnmp.getSnmpVersion()));
            snmpData.setUpdatedBy(addSnmp.getUserName());
            snmpData.setUpdatedOn(AppNmsUtility.returnCurrUtilDate_Sec());
            snmpData.setNeType(Short.parseShort(addSnmp.getDeviceType()));
        }
        snmpProfileTemplateRepo.save(snmpData);
    }

    public void submitAddNEwithBulkSNMPProfile(AddDeviceModel addSnmp) {

        SnmpProfileTemplate snmpData = new SnmpProfileTemplate();
        if(addSnmp.getSnmpVersion().equals("1") || addSnmp.getSnmpVersion().equals("2")){
            snmpData.setContextName("NA");
            snmpData.setProfileName(addSnmp.getProfileName());
            snmpData.setSnmpCommunity(addSnmp.getCommunity());
            snmpData.setSnmpPort(Integer.parseInt(addSnmp.getPort()));
            snmpData.setSnmpRetries(Short.parseShort(addSnmp.getRetries()));
            snmpData.setSnmpTimeout(Short.parseShort(addSnmp.getTimeout()));
            snmpData.setSnmpV3Authprotocol("NA");
            snmpData.setSnmpV3Pass("NA");
            snmpData.setSnmpV3Privacypass("NA");
            snmpData.setSnmpV3Privacyprotocol("NA");
            snmpData.setSnmpV3Security(Short.parseShort("0"));
            snmpData.setSnmpV3User("NA");
            snmpData.setSnmpVersion(Short.parseShort(addSnmp.getSnmpVersion()));
            snmpData.setUpdatedBy(addSnmp.getUserName());
            snmpData.setUpdatedOn(AppNmsUtility.returnCurrUtilDate_Sec());
            snmpData.setNeType(Short.parseShort(addSnmp.getDeviceType()));
        }
        else if(addSnmp.getSnmpVersion().equals("3")) {
            snmpData.setContextName(addSnmp.getSnmpContext());
            snmpData.setProfileName(addSnmp.getProfileName());
            snmpData.setSnmpCommunity("NA");
            snmpData.setSnmpPort(Integer.parseInt(addSnmp.getPort()));
            snmpData.setSnmpRetries(Short.parseShort(addSnmp.getRetries()));
            snmpData.setSnmpTimeout(Short.parseShort(addSnmp.getTimeout()));
            snmpData.setSnmpV3Authprotocol(addSnmp.getAuthProtocol());
            snmpData.setSnmpV3Pass(addSnmp.getAuthPassphrase());
            snmpData.setSnmpV3Privacypass(addSnmp.getPrivacyPassPhrase());
            snmpData.setSnmpV3Privacyprotocol(addSnmp.getPrivacyProtocol());
            snmpData.setSnmpV3Security(Short.parseShort(addSnmp.getSecurityType()));
            snmpData.setSnmpV3User(addSnmp.getUsernameSNMP());
            snmpData.setSnmpVersion(Short.parseShort(addSnmp.getSnmpVersion()));
            snmpData.setUpdatedBy(addSnmp.getUserName());
            snmpData.setUpdatedOn(AppNmsUtility.returnCurrUtilDate_Sec());
            snmpData.setNeType(Short.parseShort(addSnmp.getDeviceType()));
        }
        snmpProfileTemplateRepo.save(snmpData);
    }

    public void submitlinkBulkSnmpProfile(AddLink object) {

        for (int i = 0; i < object.getNeList().size(); i++) {
            NmsNeSnmpConfig snmpData = new NmsNeSnmpConfig();
            NmsNeSnmpConfigPK snmpDataPk = new NmsNeSnmpConfigPK();
            snmpDataPk.setNekey(object.getNeList().get(i));
            snmpDataPk.setProfileId(Short.parseShort(object.getProfileId()));
            snmpData.setNmsNeSnmpConfigPK(snmpDataPk);
            snmpData.setUpdatedOn(AppNmsUtility.returnCurrUtilDate_Sec());
            nmsNeSnmpConfigRepo.save(snmpData);
            Optional<NmsNeDetail> dataExist = nmsNeDetailRepo.findById(object.getNeList().get(i));
            if (dataExist.isPresent()) {
                NmsNeDetail update = dataExist.get();
                update.setSnmpProfileStatus(AppConstant.ACTIVE);
                nmsNeDetailRepo.save(update);
            }
        }
    }

    public AddDeviceModel getSnmpDetailsbyProfileId(String snmpType) {

        AddDeviceModel retObj = new AddDeviceModel();
        Optional<SnmpProfileTemplate> snmpData = snmpProfileTemplateRepo.findById(Short.parseShort(snmpType));
        if(snmpData.isPresent()){
            retObj.setAuthProtocol(snmpData.get().getSnmpV3Authprotocol());
            retObj.setProfileId(snmpData.get().getProfileId() + "");
            retObj.setCommunity(snmpData.get().getSnmpCommunity());
            retObj.setRetries(snmpData.get().getSnmpRetries() + "");
            retObj.setProfileName(snmpData.get().getProfileName());
            retObj.setSnmpContext(snmpData.get().getContextName());
            retObj.setTimeout(snmpData.get().getSnmpTimeout() + "");
            retObj.setSnmpVersion(snmpData.get().getSnmpVersion() + "");
            retObj.setUserName(snmpData.get().getSnmpV3User());
            retObj.setPrivacyProtocol(snmpData.get().getSnmpV3Privacyprotocol());
            retObj.setPort(snmpData.get().getSnmpPort() + "");
            retObj.setCommunity(snmpData.get().getSnmpCommunity());
            retObj.setPrivacyPassPhrase(snmpData.get().getSnmpV3Privacypass());
            retObj.setAuthPassphrase(snmpData.get().getSnmpV3Pass());
            retObj.setSecurityType(snmpData.get().getSnmpV3Security() + "");
            retObj.setPrivacyProtocol(snmpData.get().getSnmpV3Privacyprotocol());
        }
        return retObj;
    }

    public SnmpProfileDetailsDataVO getSnmpDeviceList() {

        SnmpProfileDetailsDataVO snmpObj = new SnmpProfileDetailsDataVO();
        List<SnmpProfileDetailsVO> snmpList = new ArrayList<>();
        List<SnmpProfileTemplate> snmpData = snmpProfileTemplateRepo.findAll();
        SnmpProfileTemplate details;
        for (SnmpProfileTemplate snmpDatum : snmpData) {
            details = snmpDatum;
            Optional<SnmpProfileTemplate> snmpVal = snmpProfileTemplateRepo.findById(details.getProfileId());
            SnmpProfileDetailsVO sObj = new SnmpProfileDetailsVO();
            if (snmpVal.isPresent()) {
                sObj.setPort(snmpVal.get().getSnmpPort() + "");
                sObj.setProfileName(snmpVal.get().getProfileName());
                sObj.setAuthProtocol(snmpVal.get().getSnmpV3Authprotocol());
                sObj.setCommunity(snmpVal.get().getSnmpCommunity());
                sObj.setPrivacyPassPhrase(snmpVal.get().getSnmpV3Privacypass());
                sObj.setRetries(snmpVal.get().getSnmpRetries() + "");
                sObj.setSnmpVersion(snmpVal.get().getSnmpVersion() + "");
                sObj.setAuthProtocol(snmpVal.get().getSnmpV3Authprotocol());
                sObj.setAuthProtocolStr(Global.id_authentication_map.get(snmpVal.get().getSnmpV3Authprotocol()) != null ?
                        Global.id_authentication_map.get(snmpVal.get().getSnmpV3Authprotocol()).getProtocol() : null);
                sObj.setUsernameSNMP(snmpVal.get().getSnmpV3User());
                sObj.setPort(snmpVal.get().getSnmpPort() + "");
                sObj.setSecurityType(snmpVal.get().getSnmpV3Security() + "");
                sObj.setTimeout(snmpVal.get().getSnmpTimeout() + "");
                sObj.setProfileId(snmpVal.get().getProfileId() + "");
                sObj.setSnmpContext(snmpVal.get().getContextName() != null ? snmpVal.get().getContextName() : "NA");
                sObj.setAuthPassphrase(snmpVal.get().getSnmpV3Pass());
                sObj.setPrivacyProtocol(snmpVal.get().getSnmpV3Privacypass());
                sObj.setPrivacyProtocolStr(Global.id_privacy_map.get(snmpVal.get().getSnmpV3Privacyprotocol()) != null ?
                        Global.id_privacy_map.get(snmpVal.get().getSnmpV3Privacyprotocol()).getProtocol() : null);
                List<NmsNeSnmpConfig> config = nmsNeSnmpConfigRepo.findBynmsNeSnmpConfigPKProfileId(snmpVal.get().getProfileId());
                StringBuilder devName = new StringBuilder(" ");
                for (NmsNeSnmpConfig nmsNeSnmpConfig : config) {
                    Optional<NmsNeDetail> obj = nmsNeDetailRepo.findById(nmsNeSnmpConfig.getNmsNeSnmpConfigPK().getNekey());
                    obj.ifPresent(nmsNeDetail -> devName.insert(0, nmsNeDetail.getNeDesc() + " "));
                }
                sObj.setLinked(devName.toString());
                snmpList.add(sObj);
            }
        }
        snmpObj.setData(snmpList);
        return snmpObj;
    }

    public FetchingTemplateModel<?> getFilteredSnmpTemplateList(FilterSnmpModel message) {

        var fetchingTemplateModel = new FetchingTemplateModel<SnmpProfileDetailsVO>();
        try {
            PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));
            Page<SnmpProfileTemplate> snmpProfileTemplatePage = snmpProfileTemplateRepo.findAll(NmsSnmpSpecification.filterBy(message.getProfileName(), message.getCommunity(), message.getVersion(), message.getPort(), message.getSortBy(), message.getSortOrder()), pageable);
            var snmpList = new ArrayList<SnmpProfileDetailsVO>();
            for(SnmpProfileTemplate snmpProfileTemplate : snmpProfileTemplatePage.getContent()){
                List<LinkedToModel> linkedToModelList = new ArrayList<>();
                SnmpProfileDetailsVO sObj = new SnmpProfileDetailsVO();
                sObj.setPort(snmpProfileTemplate.getSnmpPort() + "");
                sObj.setProfileName(snmpProfileTemplate.getProfileName());
                sObj.setAuthProtocol(snmpProfileTemplate.getSnmpV3Authprotocol());
                sObj.setCommunity(snmpProfileTemplate.getSnmpCommunity());
                sObj.setPrivacyPassPhrase(snmpProfileTemplate.getSnmpV3Privacypass());
                sObj.setRetries(snmpProfileTemplate.getSnmpRetries() + "");
                sObj.setSnmpVersion(snmpProfileTemplate.getSnmpVersion() + "");
                sObj.setAuthProtocol(snmpProfileTemplate.getSnmpV3Authprotocol());
                sObj.setAuthProtocolStr(Global.id_authentication_map.get(snmpProfileTemplate.getSnmpV3Authprotocol()) != null ?
                        Global.id_authentication_map.get(snmpProfileTemplate.getSnmpV3Authprotocol()).getProtocol() : null);
                sObj.setUsernameSNMP(snmpProfileTemplate.getSnmpV3User());
                sObj.setPort(snmpProfileTemplate.getSnmpPort() + "");
                sObj.setSecurityType(snmpProfileTemplate.getSnmpV3Security() + "");
                sObj.setTimeout(snmpProfileTemplate.getSnmpTimeout() + "");
                sObj.setProfileId(snmpProfileTemplate.getProfileId() + "");
                sObj.setSnmpContext(snmpProfileTemplate.getContextName() != null ? snmpProfileTemplate.getContextName() : "NA");
                sObj.setAuthPassphrase(snmpProfileTemplate.getSnmpV3Pass());
                sObj.setPrivacyProtocol(snmpProfileTemplate.getSnmpV3Privacyprotocol());
                sObj.setPrivacyProtocolStr(Global.id_privacy_map.get(snmpProfileTemplate.getSnmpV3Privacyprotocol()) != null ?
                        Global.id_privacy_map.get(snmpProfileTemplate.getSnmpV3Privacyprotocol()).getProtocol() : null);
                sObj.setDeviceType(snmpProfileTemplate.getNeType().toString());
                sObj.setDeviceTypeStr(Global.neType_NmsNeType_map.get(snmpProfileTemplate.getNeType().toString()).getNeDesc());
                List<NmsNeSnmpConfig> config = nmsNeSnmpConfigRepo.findBynmsNeSnmpConfigPKProfileId(snmpProfileTemplate.getProfileId());
                for (NmsNeSnmpConfig nmsNeSnmpConfig : config) {
                    Optional<NmsNeDetail> obj = nmsNeDetailRepo.findById(nmsNeSnmpConfig.getNmsNeSnmpConfigPK().getNekey());
                    if (obj.isPresent()){
                        LinkedToModel linkedToModel = new LinkedToModel(obj.get().getNekey(), obj.get().getNeDesc());
                        linkedToModelList.add(linkedToModel);
                    }
                }
                sObj.setLinked(linkedToModelList);
                snmpList.add(sObj);
            }
            fetchingTemplateModel.setData(snmpList);
            long count = snmpProfileTemplateRepo.count(NmsSnmpSpecification.filterBy(message.getProfileName(), message.getCommunity(), message.getVersion(), message.getPort(), message.getSortBy(), message.getSortOrder()));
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

    public void deleteSnmpProfile(String profileId) {

        nmsNeSnmpConfigRepo.deleteBynmsNeSnmpConfigPKProfileId(Short.parseShort(profileId));
        snmpProfileTemplateRepo.deleteById(Short.parseShort(profileId));
    }

    public void submitEditNEwithSNMPProfile(AddDeviceModel message) {

        Optional<SnmpProfileTemplate> snmpProfileTemplate = snmpProfileTemplateRepo.findById(Short.parseShort(message.getProfileId()));
        if(snmpProfileTemplate.isPresent()){
            snmpProfileTemplate.get().setProfileName(message.getProfileName());
            snmpProfileTemplate.get().setSnmpVersion(Short.parseShort(message.getSnmpVersion()));
            snmpProfileTemplate.get().setSnmpPort(Integer.parseInt(message.getPort()));
            snmpProfileTemplate.get().setSnmpRetries(Short.parseShort(message.getRetries()));
            snmpProfileTemplate.get().setSnmpTimeout(Short.parseShort(message.getTimeout()));
            snmpProfileTemplate.get().setNeType(Short.parseShort(message.getDeviceType()));
            if(Short.parseShort(message.getSnmpVersion()) == AppConstant.SNMP_VER3){
                snmpProfileTemplate.get().setSnmpCommunity("NA");
                snmpProfileTemplate.get().setSnmpV3User(message.getUsernameSNMP());
                if(message.getSnmpContext().isEmpty()){
                    snmpProfileTemplate.get().setContextName("NA");
                } else{
                    snmpProfileTemplate.get().setContextName(message.getSnmpContext());
                }
                snmpProfileTemplate.get().setSnmpV3Security(Short.parseShort(message.getSecurityType()));
                switch (message.getSecurityType()) {
                    case "1" -> {
                        snmpProfileTemplate.get().setSnmpV3Privacyprotocol("NA");
                        snmpProfileTemplate.get().setSnmpV3Privacypass("NA");
                        snmpProfileTemplate.get().setSnmpV3Authprotocol(message.getAuthProtocol());
                        snmpProfileTemplate.get().setSnmpV3Pass(message.getAuthPassphrase());
                    }
                    case "2" -> {
                        snmpProfileTemplate.get().setSnmpV3Privacypass(message.getPrivacyPassPhrase());
                        snmpProfileTemplate.get().setSnmpV3Privacyprotocol(message.getPrivacyProtocol());
                        snmpProfileTemplate.get().setSnmpV3Authprotocol(message.getAuthProtocol());
                        snmpProfileTemplate.get().setSnmpV3Pass(message.getAuthPassphrase());
                    }
                    case "3" -> {
                        snmpProfileTemplate.get().setSnmpV3Privacypass("NA");
                        snmpProfileTemplate.get().setSnmpV3Privacyprotocol("NA");
                        snmpProfileTemplate.get().setSnmpV3Authprotocol("NA");
                        snmpProfileTemplate.get().setSnmpV3Pass("NA");
                    }
                }
            } else {
                snmpProfileTemplate.get().setSnmpV3User("NA");
                snmpProfileTemplate.get().setSnmpV3Pass("NA");
                snmpProfileTemplate.get().setSnmpV3Security(Short.parseShort("-1"));
                snmpProfileTemplate.get().setSnmpV3Privacyprotocol("NA");
                snmpProfileTemplate.get().setSnmpV3Privacypass("NA");
                snmpProfileTemplate.get().setSnmpV3Authprotocol("NA");
                snmpProfileTemplate.get().setSnmpCommunity(message.getCommunity());
                snmpProfileTemplate.get().setContextName(message.getSnmpContext() != null ? message.getSnmpContext() : "NA");
            }
            snmpProfileTemplate.get().setUpdatedOn(AppNmsUtility.returnCurrUtilDate_Sec());
            snmpProfileTemplate.get().setUpdatedBy(message.getUserName());
            snmpProfileTemplateRepo.save(snmpProfileTemplate.get());
        }
    }

    public void userLogSNMPProfile(EmsWebUserVO user, AddDeviceModel object, String operation) {

        String activityDesc = (user.getFirstname() + " " + operation + " " + object.getDeviceName() + " SNMP Profile ").toUpperCase();
        NmsInfoEvents infoObj = new NmsInfoEvents();
        infoObj.setActivityDesc(activityDesc);
        infoObj.setNekey(object.getNeKey());
        infoObj.setAckFlag(AppConstant.UNSEEN);
        NmsInfoEventsPK infoPKObj = new NmsInfoEventsPK();
        infoPKObj.setRecvDatetime(AppNmsUtility.returnCurrUtilDate_Sec());
        infoPKObj.setEmail(user.getEmail());
        infoObj.setNmsInfoEventsPK(infoPKObj);
        infoObj.setFirstname(user.getFirstname());
        infoObj.setLastname(user.getLastname());
        nmsInfoEventRepo.save(infoObj);
    }

    public void userLogLinkSNMPProfile(EmsWebUserVO user, AddLink object, String operation) {

        String activityDesc = (user.getFirstname() + " " + operation + " " + object.getDeviceName() + " Link SNMP Profile ").toUpperCase();
        NmsInfoEvents infoObj = new NmsInfoEvents();
        infoObj.setActivityDesc(activityDesc);
        infoObj.setNekey(object.getSrcnekey());
        infoObj.setAckFlag(AppConstant.UNSEEN);
        NmsInfoEventsPK infoPKObj = new NmsInfoEventsPK();
        infoPKObj.setRecvDatetime(AppNmsUtility.returnCurrUtilDate_Sec());
        infoPKObj.setEmail(user.getEmail());
        infoObj.setNmsInfoEventsPK(infoPKObj);
        infoObj.setFirstname(user.getFirstname());
        infoObj.setLastname(user.getLastname());
        nmsInfoEventRepo.save(infoObj);
    }

    public Valid validateProfileName(String profileName) {

        List<SnmpProfileTemplate> lst = snmpProfileTemplateRepo.findByprofileName(profileName);
        Valid obj = new Valid();
        obj.setValid(lst.isEmpty());
        return obj;
    }

    public ResponseModel setDefaultSnmpProfileTemplate(String profileId, String neType) {

        ResponseModel responseModel = new ResponseModel();
        try {
            List<SnmpProfileTemplate> snmpProfileTemplateList = snmpProfileTemplateRepo.findByneType(Short.parseShort(neType));
            for (SnmpProfileTemplate snmpProfileTemplate : snmpProfileTemplateList) {
                if (snmpProfileTemplate.getProfileId() == Integer.parseInt(profileId)) {
                    snmpProfileTemplate.setAutoDiscoveryDefaultFlag(SnmpConstant.DEFAULT_SNMP_PROFILE_TEMPLATE);
                    responseModel.setType("SUCCESS");
                    responseModel.setRemarks("THE SNMP PROFILE TEMPLATE HAS BEEN SET DEFAULT SUCCESSFULLY !!");
                    List<ResponseInfoModel> responseInfoModelList = new ArrayList<>();
                    ResponseInfoModel responseInfoModel = new ResponseInfoModel(snmpProfileTemplate.getProfileId(), snmpProfileTemplate);
                    responseInfoModelList.add(responseInfoModel);
                    responseModel.setData(responseInfoModelList);
                } else {
                    snmpProfileTemplate.setAutoDiscoveryDefaultFlag(SnmpConstant.NON_DEFAULT_SNMP_PROFILE_TEMPLATE);
                }
                snmpProfileTemplateRepo.save(snmpProfileTemplate);
            }
            return responseModel;
        } catch (Exception ex) {
            responseModel.setType("ERROR");
            responseModel.setRemarks(ex.getMessage());
            responseModel.setData(null);
            return responseModel;
        }
    }

    public List<AuthenticationProtocolEnum> getAuthenticationProtocolList(){

        return authenticationProtocolEnumRepo.findAll();
    }

    public List<PrivacyProtocolEnum> getPrivacyProtocolList(){

        return privacyProtocolEnumRepo.findAll();
    }

    public Valid validateSnmpProfileName(String profileName) {

        List<SnmpProfileTemplate> detail = snmpProfileTemplateRepo.findBySnmpProfileName(profileName);
        Valid val = new Valid();
        val.setValid(detail.isEmpty());
        return val;
    }

    public SnmpProfileDetailsDataVO deLinkDeviceSNMP(SnmpProfileDeviceDeLink message){

        for(String neKey : message.getNeKey()){
            NmsNeSnmpConfigPK nmsNeSnmpConfig = new NmsNeSnmpConfigPK();
            nmsNeSnmpConfig.setProfileId(Short.parseShort(message.getProfileId()));
            nmsNeSnmpConfig.setNekey(neKey);
            nmsNeSnmpConfigRepo.deleteById(nmsNeSnmpConfig);
        }
        return getSnmpDeviceList();
    }

    public Map<String, Object> getEnterpriseTableInfoByKey(EnterpriseTableInfoRequestModel key) {

        Map<String, Object> responseMap = new HashMap<>();
        try{
            List<SnmpEnterpriseInfo> snmpEnterpriseInfoList = snmpEnterpriseInfoRepository.findBySnmpEnterpriseInfoPKNeKeyAndSnmpEnterpriseInfoPKTableOid(key.getNeKey(), key.getOid());
            EnterpriseRepositoryPK enterpriseRepositoryPK = new EnterpriseRepositoryPK(key.getOid(), key.getTemplateName());
            Optional<EnterpriseRepository> enterpriseRepository = enterpriseRepositoryRepo.findById(enterpriseRepositoryPK);
            List<Map<String, String>> enterpriseInfoTable = new ArrayList<>();
            if (enterpriseRepository.isPresent()) {
                List<TemplateTableDataModel> templateTableDataModelList = objectMapper.readValue(enterpriseRepository.get().getTemplateTableData().traverse(), new TypeReference<>() {
                });
                List<String> parameterNameList = new ArrayList<>();
                for (TemplateTableDataModel templateTableDataModel : templateTableDataModelList) {
                    parameterNameList.add(templateTableDataModel.getParameterName());
                }
                for (SnmpEnterpriseInfo snmpEnterpriseInfo : snmpEnterpriseInfoList) {
                    Map<String, String> parameterValueMap = objectMapper.readValue(
                            snmpEnterpriseInfo.getRowValue().traverse(), new TypeReference<>() {
                            });
                    Map<String, String> rowValues = new HashMap<>();
                    boolean allParametersPresent = parameterNameList.stream().allMatch(parameterValueMap::containsKey);
                    for (String parameter : parameterNameList) {
                        rowValues.put(parameter, parameterValueMap.getOrDefault(parameter, "na"));
                    }
                    if (!allParametersPresent) {
                        for (String parameter : parameterNameList) {
                            rowValues.putIfAbsent(parameter, "na");
                        }
                    }
                    enterpriseInfoTable.add(rowValues);
                }
                responseMap.put(MessageStringConstants.DATA, enterpriseInfoTable);
                responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
                responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            } else {
                responseMap.put(MessageStringConstants.DATA, null);
                responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.FAILED);
                responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_NOT_FOUND);
            }
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
        }
        return responseMap;
    }

}

