package com.crl.nms.services;

import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.messages.*;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.specification.NmsDeviceSpecification;
import com.crl.nms.utility.AppConstant;
import com.crl.nms.utility.AppNmsUtility;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.utility.SecurityUtils;
import com.crl.nms.vo.DeviceDashboardDataVO;
import com.crl.nms.vo.DeviceDashboardVO;
import com.crl.nms.vo.EmsWebUserVO;
import com.crl.nms.vo.TopologyGroupVO;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.*;

/**
 * @author Sneha Prajapati
 */
@Service
@Transactional
public class ConfigurationService {

    @Autowired
    NmsNeDetailRepo nmsNeDetailRepo;

    @Autowired
    NmsNeTypesRepo nmsNeTypesRepo;

    @Autowired
    SnmpProfileTemplateRepo snmpProfileTemplateRepo;

    @Autowired
    TopologyDetailsRepo topologyDetailsRepo;

    @Autowired
    NmsNeSnmpConfigRepo nmsNeSnmpConfigRepo;

    @Autowired
    NmsAlarmClassificationRepo alarmClassificationRepo;

    @Autowired
    NmsTrapRepositoryRepo nmsTrapRepositoryRepo;

    @Autowired
    NmsInfoEventRepo nmsInfoEventRepo;

    @Autowired
    NmsDeviceLinkRepo nmsDeviceLinkRepo;

    @Autowired
    NmsLevelRepo nmsLevelRepo;

    @Autowired
    CPUConfigRepository cpuConfigRepo;

    @Autowired
    RAMConfigRepository ramConfigRepo;

    @Autowired
    KafkaMessage kafkaMessage;

    @Autowired
    TopologyGroupRepo topologyGroupRepo;

    @Autowired
    NmsNeTypeImageRepo nmsNeTypeImageRepo;

    @Autowired
    DeviceStatusEnumRepo deviceStatusEnumRepo;

    @Autowired
    ProcessStateEnumRepo processStateEnumRepo;

    @Autowired
    EnterpriseParamTemplateRepo enterpriseParamTemplateRepo;

    @Autowired
    NeConnectivityRepo neConnectivityRepo;

    @Autowired
    NmsNeRamRepo nmsNeRamRepo;

    @Autowired
    NmsNeHddRepo nmsNeHddRepo;

    @Autowired
    NmsNeCpuRepo nmsNeCpuRepo;

    @Autowired
    HDDConfigRepository hddConfigRepository;

    @Autowired
    NmsPerfIftableRepo nmsPerfIftableRepo;

    @Autowired
    NmsSnmpEnterPriseDataRepo snmpEnterPriseDataRepo;

    @Autowired
    NmsNeProcessesRepo nmsNeProcessesRepo;

    @Autowired
    NmsGuiDashboardConfigurationDataRepo nmsGuiDashboardConfigurationDataRepo;

    @Autowired
    NmsAlarmsRepo nmsAlarmsRepo;

    @Autowired
    IfAdminStatusRepo ifAdminStatusRepo;

    @Autowired
    IfDescriptionRepo ifDescriptionRepo;

    @Autowired
    IfIndexRepo ifIndexRepo;

    @Autowired
    IfInDiscardsRepo ifInDiscardsRepo;

    @Autowired
    IfInErrorsRepo ifInErrorsRepo;

    @Autowired
    IfInNUcastPktsRepo ifInNUcastPktsRepo;

    @Autowired
    IfInOctetsRepo ifInOctetsRepo;

    @Autowired
    IfInUcastPktsRepo ifInUCastPacketsRepo;

    @Autowired
    IfInUnknownProtosRepo ifInUnknownProtosRepo;

    @Autowired
    IfLastChangeRepo ifLastChangeRepo;

    @Autowired
    IfMtuRepo ifMtuRepo;

    @Autowired
    IfOperStatusRepo ifOperStatusRepo;

    @Autowired
    IfOutDiscardsRepo ifOutDiscardsRepo;

    @Autowired
    IfOutErrorsRepo ifOutErrorsRepo;

    @Autowired
    IfOutNUcastPktsRepo ifOutNUcastPktsRepo;

    @Autowired
    IfOutOctetsRepo ifOutOctetsRepo;

    @Autowired
    IfOutQlenRepo ifOutQlenRepo;

    @Autowired
    IfOutUcastPktsRepo ifOutUcastPktsRepo;

    @Autowired
    IfPhysAddressRepo ifPhysAddressRepo;

    @Autowired
    IfSpecificRepo ifSpecificRepo;

    @Autowired
    IfSpeedRepo ifSpeedRepo;

    @Autowired
    IfTypeRepo ifTypeRepo;

    @Autowired
    NmsTrapConfigurationRepo nmsTrapConfigurationRepo;

    private static final Logger logger = LoggerFactory.getLogger(ConfigurationService.class);

    public String addDevice(AddDeviceModel object, EmsWebUserVO user) {

        try {
            NmsNeDetail obj = new NmsNeDetail();
            List<NmsLevel> level = nmsLevelRepo.findAll();

//            NmsLevel nms;
//            if (level.size() == 1) {
//                nms = level.get(0);
//                obj.setNodeKey(nms.getNodeKey());
//            }
            if(Short.parseShort(object.getDeviceType()) < (short) 200) {
                object.setNeId(getNEIdByNEType(Short.parseShort(object.getDeviceType()), object.getNodeId()));
            }
            String neKey = object.getNodeId() + "_" + object.getNeId() + "_" + object.getDeviceType();
            logger.info("neKey generated : " + neKey);
            if (object.isSnmpFlag() == 1) {
                NmsNeTypes neType = new NmsNeTypes();
                obj.setNeIp(object.getDeviceIP());
                obj.setNeDesc(object.getDeviceName());
                neType.setNeType(Short.parseShort(object.getDeviceType()));
                neType.setNeDesc(object.getDeviceName());
                neType.setNeIcon("e");
                obj.setNeType(neType);
                obj.setNodeId(Integer.parseInt(object.getNodeId()));
                obj.setHardwareId(101);
                obj.setNeId(Short.parseShort(object.getNeId() + ""));
                obj.setNekey(neKey);
                obj.setURL(object.getUrl());
                obj.setNeStatus(AppConstant.UNKNOWN);
                obj.setSnmpVersion(AppConstant.SNMP_VER_DEFAULT);
                obj.setSnmpProfileStatus(AppConstant.SNMP_STATUS_NOTSET);
                obj.setNeDowntime(AppNmsUtility.returnCurrUtilDate_Sec());
                obj.setNeUptime(AppNmsUtility.returnCurrUtilDate_Sec());
                obj.setNeStatus(AppConstant.ACTIVE);
                obj.setCsciId(Short.valueOf("1"));
                obj.setXPos("0");
                obj.setYPos("0");
                obj.setUpdatedBy(user.getEmail());
                obj.setLineId(object.getLineId());
                obj.setLocationCode(object.getLocationCode());
                obj.setSystemId(object.getSystemId());
                nmsNeDetailRepo.save(obj);
            } else if (object.isSnmpFlag() == 2) {
                SnmpProfileTemplate lst = snmpProfileTemplateRepo.findById(Short.parseShort(object.getProfileId())).orElse(null);
                NmsNeTypes nmsNeType = new NmsNeTypes();
                nmsNeType.setNeType(Short.parseShort(object.getDeviceType()));
                obj.setNeIp(object.getDeviceIP());
                obj.setNeDesc(object.getDeviceName());
                obj.setNeType(nmsNeType);
                obj.setNodeId(Integer.parseInt(object.getNodeId()));
                obj.setNeId(Short.parseShort(object.getNeId() + ""));
                obj.setNekey(neKey);
                obj.setURL(object.getUrl());
                obj.setNeStatus(AppConstant.UNKNOWN);
                assert lst != null;
                obj.setSnmpVersion(lst.getSnmpVersion());
                obj.setSnmpProfileStatus(AppConstant.SNMP_STATUS_SET);
                obj.setNeDowntime(AppNmsUtility.returnCurrUtilDate_Sec());
                obj.setNeUptime(AppNmsUtility.returnCurrUtilDate_Sec());
                obj.setNeStatus(AppConstant.ACTIVE);
                obj.setUpdatedBy(user.getEmail());
                obj.setLineId(object.getLineId());
                obj.setLocationCode(object.getLocationCode());
                obj.setSystemId(object.getSystemId());
                nmsNeDetailRepo.save(obj);
                NmsNeSnmpConfig snmpData = new NmsNeSnmpConfig();
                NmsNeSnmpConfigPK snmpDataPk = new NmsNeSnmpConfigPK();
                snmpDataPk.setNekey(neKey);
                snmpDataPk.setProfileId(lst.getProfileId());
                snmpData.setNmsNeSnmpConfigPK(snmpDataPk);
                snmpData.setUpdatedOn(AppNmsUtility.returnCurrUtilDate_Sec());
                nmsNeSnmpConfigRepo.save(snmpData);
            }
            if (object.templateFlag) {
                String templateTypeCombo = object.getTemplateName();
                String[] tempTArr = templateTypeCombo.split("@");
                String tempType = tempTArr[1];
                logger.info("Template Type ::::::::: " + tempType);
            }
            return neKey;
        } catch (NumberFormatException e) {
            logger.error(e.getMessage());
        }

        return null;
    }

    public Short getNEIdByNEType(short neType, String nodeId) {

        List<NmsNeDetail> allDetail = nmsNeDetailRepo.findAll();
        List<Short> neList = new ArrayList<>();
        short neId = 0;
        for (NmsNeDetail nmsNeDetail : allDetail) {
            if (nmsNeDetail.getNeType().getNeType().equals(neType) && nmsNeDetail.getNodeId() == Integer.parseInt(nodeId))
                neList.add(nmsNeDetail.getNeId());
        }
        for (short i = 1; i <= AppConstant.MAX_NEID; i++) {
            if (!neList.contains(i)) {
                neId = i;
                break;
            }
        }
        return neId;

    }

    public Valid validateDeviceName(String deviceName) {

        List<NmsNeDetail> detail = nmsNeDetailRepo.findByDeviceName(deviceName);
        Valid val = new Valid();
        val.setValid(detail.isEmpty());
        return val;
    }

    public Valid validateDeviceIP(String deviceIP) {

        List<NmsNeDetail> detail = nmsNeDetailRepo.findByneIp(deviceIP);
        Valid val = new Valid();
        val.setValid(detail.isEmpty());
        return val;
    }

    public void deleteDevice(AddDeviceModel object) {

        ExecutorService executor = Executors.newFixedThreadPool(25);
        try {
            List<Future<?>> futures = new ArrayList<>();

            nmsAlarmsRepo.deleteAllByNeKey(object.getNeKey());
            System.out.println("NMS_ALARM DELETED !!");

            nmsPerfIftableRepo.deleteAllByNeKey(object.getNeKey());
            System.out.println("NMS_PERF_IF_TABLE DELETED !!");

            enterpriseParamTemplateRepo.deleteAllByNeKey(object.getNeKey());
            System.out.println("ENTERPRISE_PARAM_TEMPLATE DELETED !!");

            System.out.println("PATCH_VERSION_STATUS DELETED !!");

            nmsNeSnmpConfigRepo.deleteAllByNeKey(object.getNeKey());
            System.out.println("NMS_NE_SNMP_CONFIG DELETED !!");

            nmsTrapConfigurationRepo.deleteAllByNeKey(object.getNeKey());
            System.out.println("NMS_TRAP_CONFIGURATION DELETED !!");

            futures.add(executor.submit(() -> {
                ifAdminStatusRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_ADMIN_STATUS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifDescriptionRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_DESCRIPTION DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifIndexRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_INDEX DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifInDiscardsRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_IN_DISCARDS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifInErrorsRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_IN_ERRORS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifInNUcastPktsRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_IN_NU_CAST_PACKETS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifInOctetsRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_IN_OCTETS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifInUCastPacketsRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_IN_U_CAST_PACKETS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifInUnknownProtosRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_IN_UNKNOWN_PROTOCOLS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifLastChangeRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_LAST_CHANGE DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifMtuRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_MTU DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifOperStatusRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_OPERATIONAL_STATUS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifOutDiscardsRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_OUT_DISCARDS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifOutErrorsRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_OUT_ERRORS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifOutNUcastPktsRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_OUT_NU_CAST_PACKETS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifOutOctetsRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_OUT_OCTETS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifOutQlenRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_OUT_Q_LEN DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifOutUcastPktsRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_OUT_U_CAST_PACKETS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifPhysAddressRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_PHYSICAL_ADDRESS DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifSpecificRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_SPECIFIC DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifSpeedRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_SPEED DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                ifTypeRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("IF_TYPE DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                nmsNeCpuRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("NMS_NE_CPU DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                nmsNeHddRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("NMS_NE_HDD DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                nmsNeRamRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("NMS_NE_RAM DELETED !!");
            }));
            futures.add(executor.submit(() -> {
                snmpEnterPriseDataRepo.deleteAllByNeKey(object.getNeKey());
                System.out.println("SNMP_ENTERPRISE_DATA DELETED !!");
            }));
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            executor.shutdown();
        }
        nmsNeDetailRepo.deleteById(object.getNeKey());
        System.out.println("NMS_NE_DETAIL DELETED !!");
    }

    public void editDevice(AddDeviceModel object, EmsWebUserVO user) {

        try {
            Optional<NmsNeDetail> dataExist = nmsNeDetailRepo.findById(object.getNeKey());
            if (dataExist.isPresent()) {
                NmsNeDetail neData = dataExist.get();
                neData.setNeDesc(object.getDeviceName());
                neData.setNeIp(object.getDeviceIP());
                neData.setURL(object.getUrl());
                neData.setUpdatedBy(user.getEmail());
                nmsNeDetailRepo.save(neData);
            } else {
                logger.info("NE_KEY is not available !!!");
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage());
        }
    }

    public String checkNonIPNe(String deviceType) {

        String validStr = AppConstant.NON_IP_NE + "";
        Optional<NmsNeTypes> dataExist = nmsNeTypesRepo.findById(Short.parseShort(deviceType));
        if (dataExist.isPresent()) {
            NmsNeTypes neType = dataExist.get();
            short ipFlag = neType.getIpFlg();
            if (ipFlag == AppConstant.IP_NE) {
                validStr = AppConstant.IP_NE + "";
                return validStr;
            }
        }
        return validStr;
    }

    public boolean validateEditDeviceIP(ValidateDeviceIp message) {

        return nmsNeDetailRepo.isIpValidForUpdate(message.getUpdatedIp(), message.getNeKey());
    }

    public boolean validateEditDeviceName(ValidateDeviceName message) {

        return nmsNeDetailRepo.isNameValidForUpdate(message.getUpdatedName(), message.getNeKey());
    }

    public void submitAlarmConfiguration(AlarmConfiguration alarmConfig) {

        List<NmsAlarmClassification> existDataAlarm = alarmClassificationRepo.findBydescription(alarmConfig.getAlarmName());
        if (existDataAlarm.size() == 1) {
            existDataAlarm.get(0).setNotification(Short.parseShort(alarmConfig.getNotification()));
            alarmClassificationRepo.save(existDataAlarm.get(0));
        }
        List<NmsTrapRepository> existDataTrap = nmsTrapRepositoryRepo.findByname(alarmConfig.getAlarmName());
        if (existDataTrap.size() == 1) {
            existDataTrap.get(0).setNotification(Short.parseShort(alarmConfig.getNotification()));
            existDataTrap.get(0).setDescription(alarmConfig.getDesc());
            existDataTrap.get(0).setSeverity(Short.parseShort(alarmConfig.getSeverity()));
            nmsTrapRepositoryRepo.save(existDataTrap.get(0));
        }
    }

    public void submitCriticalServerAlarms(Alarms allAlarms) {

        List<String> allList = allAlarms.getItemsAlarms();
        for (String s : allList) {
            Optional<NmsNeDetail> detail = nmsNeDetailRepo.findById(s);
            if (detail.isPresent()) {
                detail.get().setIsCriticalServer(AppConstant.ACTIVE);
                nmsNeDetailRepo.save(detail.get());
            }
        }
    }

    public void clearCriticalServer() {

        List<NmsNeDetail> detailList = nmsNeDetailRepo.findAll();
        for (NmsNeDetail nmsNeDetail : detailList) {
            if (nmsNeDetail.getNeType().getNeType() == AppConstant.SERVER || nmsNeDetail.getNeType().getNeType() == AppConstant.WORKSTATION) {
                nmsNeDetail.setIsCriticalServer(AppConstant.PASSIVE);
                nmsNeDetailRepo.save(nmsNeDetail);
            }
        }
    }

    public void userLogSubmitNEThresholdConfig(EmsWebUserVO user, ThresholdDevice object) {

        Optional<NmsNeDetail> nmsNeDetail = nmsNeDetailRepo.findById(object.getNeKey());
        String thresholdParam;
        String activityDesc = null;
        if (nmsNeDetail.isPresent()) {
            short param = Short.parseShort(object.getThresholdFor());

            switch (param) {
                case 1:
                    thresholdParam = "CPU";
                    ConfigModel configModelCPU = setCPUThreshold(object);
                    configModelCPU.setThresholdParam(thresholdParam);
                    kafkaMessage.sendMsgToNeDetailSubmitCPUConfig(configModelCPU);
                    activityDesc = (thresholdParam + " Threshold " + object.getThresholdValue() + " Configured for " + Global.neKey_nmsNeDetail_map.get(object.getNeKey()).getNeDesc() + " by " + user.getFirstname()).toUpperCase();
                    break;
                case 2:
                    thresholdParam = "RAM";
                    ConfigModel configModelRAM = setRAMThreshold(object);
                    configModelRAM.setThresholdParam(thresholdParam);
                    kafkaMessage.sendMsgToNeDetailSubmitRAMConfig(configModelRAM);
                    activityDesc = (thresholdParam + " Threshold " + object.getThresholdValue() + " Configured for " + Global.neKey_nmsNeDetail_map.get(object.getNeKey()).getNeDesc() + " by " + user.getFirstname()).toUpperCase();
                    break;
                case 3:
                    thresholdParam = "HDD";
                    ConfigModel configModelHDD = setHDDThreshold(object);
                    configModelHDD.setThresholdParam(thresholdParam);
                    kafkaMessage.sendMsgToNeDetailSubmitHDDConfig(configModelHDD);
                    activityDesc = (thresholdParam + " Threshold (" + object.getMountOn() + ") " + object.getThresholdValue() + " Configured for " + Global.neKey_nmsNeDetail_map.get(object.getNeKey()).getNeDesc() + " by " + user.getFirstname()).toUpperCase();
                    break;
                default:
                    break;
            }
        }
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

    private ConfigModel setCPUThreshold(ThresholdDevice message) {

        Optional<CPUConfig> cpuConfig = cpuConfigRepo.findById(message.getNeKey());
        ConfigModel configModel = new ConfigModel();
        if (cpuConfig.isPresent()) {
            cpuConfig.get().setThreshold(Integer.parseInt(message.getThresholdValue()));
            cpuConfig.get().setUpdatingTime(AppNmsUtility.returnCurrUtilDate_Sec());
            cpuConfigRepo.save(cpuConfig.get());
        } else {
            CPUConfig cpuConfigObj = new CPUConfig();
            cpuConfigObj.setNekey(message.getNeKey());
            cpuConfigObj.setThreshold(Integer.parseInt(message.getThresholdValue()));
            cpuConfigObj.setUpdatingTime(AppNmsUtility.returnCurrUtilDate_Sec());
            cpuConfigRepo.save(cpuConfigObj);
        }
        configModel.setNeKey(message.getNeKey());
        configModel.setThreshold(message.getThresholdValue());
        configModel.setNeIp(Global.neKey_nmsNeDetail_map.get(message.getNeKey()).getNeIp());
        return configModel;
    }

    private ConfigModel setRAMThreshold(ThresholdDevice message) {

        Optional<RAMConfig> ramConfig = ramConfigRepo.findById(message.getNeKey());
        ConfigModel configModel = new ConfigModel();
        if (ramConfig.isPresent()) {
            ramConfig.get().setThreshold(Integer.parseInt(message.getThresholdValue()));
            ramConfig.get().setUpdatingTime(AppNmsUtility.returnCurrUtilDate_Sec());
            ramConfigRepo.save(ramConfig.get());
        } else {
            RAMConfig ramConfigObj = new RAMConfig();
            ramConfigObj.setNekey(message.getNeKey());
            ramConfigObj.setThreshold(Integer.parseInt(message.getThresholdValue()));
            ramConfigObj.setUpdatingTime(AppNmsUtility.returnCurrUtilDate_Sec());
            ramConfigRepo.save(ramConfigObj);
        }
        configModel.setNeKey(message.getNeKey());
        configModel.setThreshold(message.getThresholdValue());
        configModel.setNeIp(Global.neKey_nmsNeDetail_map.get(message.getNeKey()).getNeIp());
        return configModel;
    }

    private ConfigModel setHDDThreshold(ThresholdDevice message){

        HDDConfigPK hddConfigPK = new HDDConfigPK();
        hddConfigPK.setNekey(message.getNeKey());
        hddConfigPK.setMounton(message.getMountOn());
        Optional<HDDConfig> hddConfig = hddConfigRepository.findById(hddConfigPK);
        if(hddConfig.isPresent()){
            hddConfig.get().setThreshold(Integer.parseInt(message.getThresholdValue()));
            hddConfig.get().setUpdatingTime(AppNmsUtility.returnCurrUtilDate_Sec());
            hddConfigRepository.save(hddConfig.get());
        } else {
            HDDConfig hddConfigObj = new HDDConfig();
            HDDConfigPK key = new HDDConfigPK();
            key.setNekey(message.getNeKey());
            key.setMounton(message.getMountOn());
            hddConfigObj.setHddConfigPK(key);
            hddConfigObj.setThreshold(Integer.parseInt(message.getThresholdValue()));
            hddConfigObj.setUpdatingTime(AppNmsUtility.returnCurrUtilDate_Sec());
            hddConfigRepository.save(hddConfigObj);
        }
        ConfigModel configModel = new ConfigModel();
        configModel.setNeKey(message.getNeKey());
        configModel.setMountOn(message.getMountOn());
        configModel.setThreshold(message.getThresholdValue());
        configModel.setNeIp(Global.neKey_nmsNeDetail_map.get(message.getNeKey()).getNeIp());
        return configModel;
    }

    public void addDeviceLink(AddProcess object) {

        NmsDeviceLink nmsObj = new NmsDeviceLink();
        nmsObj.setDeviceLink(object.getDeviceLink());
        nmsObj.setNekey(object.getNeKey());
        nmsDeviceLinkRepo.save(nmsObj);
    }

    public void userLogDeviceLink(EmsWebUserVO user, AddProcess object) {

        String activityDesc = (user.getFirstname() + " Added Device Link " + object.getDeviceLink() + " for " + object.getDeviceName()).toUpperCase();
        NmsInfoEvents infoObj = new NmsInfoEvents();
        infoObj.setActivityDesc(activityDesc);
        infoObj.setAckFlag(AppConstant.UNSEEN);
        NmsInfoEventsPK infoPKObj = new NmsInfoEventsPK();
        infoPKObj.setRecvDatetime(AppNmsUtility.returnCurrUtilDate_Sec());
        infoPKObj.setEmail(user.getEmail());
        infoObj.setNmsInfoEventsPK(infoPKObj);
        infoObj.setFirstname(user.getFirstname());
        infoObj.setLastname(user.getLastname());
        nmsInfoEventRepo.save(infoObj);
    }

    public Valid validateDeviceLink(String neKey) {

        Optional<NmsDeviceLink> link = nmsDeviceLinkRepo.findById(neKey);
        Valid obj = new Valid();
        obj.setValid(link.isEmpty());
        return obj;
    }

    public void userLogRemoteShutDown(EmsWebUserVO user, RemoteShutdown rmt) {

        Optional<NmsNeDetail> neDetail = nmsNeDetailRepo.findById(rmt.getDevicename());
        String op = null;
        short t = Short.parseShort(rmt.getOperationtype());
        switch (t) {
            case AppConstant.SHUTDOWN:
                op = "SHUTDOWN";
                break;
            case AppConstant.REBOOT:
                op = "REBOOT";
                break;
            default:
                break;
        }
        if (neDetail.isPresent()) {
            String activityDesc = (user.getFirstname() + " request for " + op + " of " + neDetail.get().getNeDesc()).toUpperCase();
            NmsInfoEvents infoObj = new NmsInfoEvents();
            infoObj.setActivityDesc(activityDesc);
            infoObj.setAckFlag(AppConstant.UNSEEN);
            NmsInfoEventsPK infoPKObj = new NmsInfoEventsPK();
            infoPKObj.setRecvDatetime(AppNmsUtility.returnCurrUtilDate_Sec());
            infoPKObj.setEmail(user.getEmail());
            infoObj.setNmsInfoEventsPK(infoPKObj);
            infoObj.setFirstname(user.getFirstname());
            infoObj.setLastname(user.getLastname());
            nmsInfoEventRepo.save(infoObj);
        }
    }

    public Map<Integer, String> getNodeList() {

        List<TopologyDetails> allTopology = topologyDetailsRepo.findAll();
        Map<Integer, String> mapList = new LinkedHashMap<>();
        for (TopologyDetails topologyDetails : allTopology) {
            if (topologyDetails.getNodeLevel() == 6 || topologyDetails.getNodeLevel() == 5 || topologyDetails.getNodeLevel() == 4 || topologyDetails.getNodeLevel() == 3 || topologyDetails.getNodeLevel() == 2 || topologyDetails.getNodeLevel() == 1) {
                mapList.put(topologyDetails.getNodeId(), topologyDetails.getNodeName() + " " + topologyDetails.getLocation() + "(" + topologyDetails.getLocCode() + ")");
            }
        }
        return mapList;
    }

    public String submitConfigureNode(String NodeName) {

        List<NmsLevel> lst = nmsLevelRepo.findAll();
        NmsLevel nms = lst.get(0);
        Optional<TopologyDetails> topologyDetail = topologyDetailsRepo.findById(Integer.parseInt(NodeName));
        if (topologyDetail.isPresent()) {
            List<NmsLevel> update = nmsLevelRepo.findBynmsLevelPKNodeId(nms.getNmsLevelPK().getNodeId());
            for (NmsLevel nmsLevel : update) {
                NmsLevelPK key = new NmsLevelPK();
                key.setNodeId(Integer.parseInt(NodeName));
                key.setNmsIp(topologyDetail.get().getNmsIp());
                nmsLevel.setNmsLevelPK(key);
                //nmsLevel.setNodeKey(topologyDetail.get().getNodeKey());
                nmsLevelRepo.save(nmsLevel);
            }
        }
        return NodeName;
    }

    public void userLogDevice(EmsWebUserVO user, AddDeviceModel object, String operation) {

        String activityDesc = (user.getFirstname() + " " + operation + " " + object.getDeviceIP() + " device ").toUpperCase();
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

    public void userLogAlarmConfiguration(EmsWebUserVO user, AlarmConfiguration object, String operation) {

        String activityDesc = (user.getFirstname() + " " + operation + " " + object.getAlarmName() + " Alarm Configuration ").toUpperCase();
        NmsInfoEvents infoObj = new NmsInfoEvents();
        infoObj.setActivityDesc(activityDesc);
        infoObj.setNekey("NA");
        infoObj.setAckFlag(AppConstant.UNSEEN);
        NmsInfoEventsPK infoPKObj = new NmsInfoEventsPK();
        infoPKObj.setRecvDatetime(AppNmsUtility.returnCurrUtilDate_Sec());
        infoPKObj.setEmail(user.getEmail());
        infoObj.setNmsInfoEventsPK(infoPKObj);
        infoObj.setFirstname(user.getFirstname());
        infoObj.setLastname(user.getLastname());
        nmsInfoEventRepo.save(infoObj);
    }

    public void userLogCriticalServerAlarms(EmsWebUserVO user, Alarms object, String operation) {

        for (String alarmName : object.getItemsAlarms()) {
            String activityDesc = (user.getFirstname() + " " + operation + " " + alarmName + " Critical Server Alarm ").toUpperCase();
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
    }

    public void setCoordinate(List<CoordinateModel> message) {

        for (CoordinateModel coordinate : message) {
            Optional<NmsNeDetail> nmsNeDetail = nmsNeDetailRepo.findById(coordinate.getKey());
            if (nmsNeDetail.isPresent()) {
                nmsNeDetail.get().setXPos(coordinate.getXcoordinate());
                nmsNeDetail.get().setYPos(coordinate.getYcoordinate());
                nmsNeDetailRepo.save(nmsNeDetail.get());
            }
        }
    }

    public void addTopologyGroup(List<TopologyGroupVO> message) {

        TopologyGroup topologyGroupObj = new TopologyGroup();
        for (TopologyGroupVO topologyGroup : message) {
            topologyGroupObj.setGroupName(topologyGroup.getGroupName());
            topologyGroupObj.setXcoordinate(topologyGroup.getXcoordinate());
            topologyGroupObj.setYcoordinate(topologyGroup.getYcoordinate());
            topologyGroupObj.setWidth(topologyGroup.getWidth());
            topologyGroupObj.setHeight(topologyGroup.getHeight());
            topologyGroupRepo.save(topologyGroupObj);
        }
    }

    public void updateTopologyGroup(List<TopologyGroupVO> message) {

        for (TopologyGroupVO topologyGroup : message) {
            Optional<TopologyGroup> topologyGroupObj = topologyGroupRepo.findById(topologyGroup.getGroupName());
            if (topologyGroupObj.isPresent()) {
                topologyGroupObj.get().setXcoordinate(topologyGroup.getXcoordinate());
                topologyGroupObj.get().setYcoordinate(topologyGroup.getYcoordinate());
                topologyGroupObj.get().setHeight(topologyGroup.getHeight());
                topologyGroupObj.get().setWidth(topologyGroup.getWidth());
                topologyGroupRepo.save(topologyGroupObj.get());
            }
        }
    }

    public void deleteTopologyGroup(String groupName) {

        List<NmsNeDetail> nmsNeDetailList = nmsNeDetailRepo.findByNeGroup(groupName);
        for (NmsNeDetail nmsNeDetail : nmsNeDetailList) {
            nmsNeDetail.setNeGroup(null);
            nmsNeDetailRepo.save(nmsNeDetail);
        }
        topologyGroupRepo.deleteById(groupName);
    }

    public boolean editTopologyGroupName(GroupNameModel message) {

        List<TopologyGroup> topoGroupObjList = topologyGroupRepo.findAll();
        Optional<TopologyGroup> topologyObj = topologyGroupRepo.findById(message.getGroupName());
        List<String> groupNameList = new ArrayList<>();
        for (TopologyGroup topologyGroupObj : topoGroupObjList) {
            groupNameList.add(topologyGroupObj.getGroupName());
        }
        if (!groupNameList.contains(message.getUpdatedGroupName())) {
            if (topologyObj.isPresent()) {
                topologyGroupRepo.updateGroupName(message.getUpdatedGroupName(), topologyObj.get().getGroupName());
                nmsNeDetailRepo.updateGroupName(message.getUpdatedGroupName(), topologyObj.get().getGroupName());
                return true;
            }
        }
        return false;
    }

    public DeviceResponseModel getFilteredDeviceList(FilterDeviceModel message) {

        DeviceResponseModel deviceResponseModel = new DeviceResponseModel();
        try {
            PageRequest pageable = PageRequest.of(Integer.parseInt(message.getOffset()), Integer.parseInt(message.getLimit()));

            Page<NmsNeDetail> nmsNeDetailList = nmsNeDetailRepo.findAll(NmsDeviceSpecification.filterBy(message.getFromDownTime(), message.getToDownTime(),
                    message.getFromUpTime(), message.getToUpTime(),
                    message.getDeviceIp(), message.getDeviceName(),
                    message.getDeviceType(), message.getNodeId(),
                    message.getStatus(), message.getSortBy(), message.getSortOrder()), pageable);

            List<DeviceDashboardModel> deviceDashboardModelList = new ArrayList<>();
            for (NmsNeDetail nmsNeDetail : nmsNeDetailList.getContent()) {
                DeviceDashboardModel deviceDashboardModel = new DeviceDashboardModel();
                deviceDashboardModel.setDeviceName(nmsNeDetail.getNeDesc());
                deviceDashboardModel.setDeviceType(nmsNeDetail.getNeType().getNeType().toString());
                deviceDashboardModel.setDeviceTypeStr(nmsNeDetail.getNeType().getNeDesc());
                deviceDashboardModel.setDeviceIp(nmsNeDetail.getNeIp());
                deviceDashboardModel.setDeviceStatus(nmsNeDetail.getNeStatus().toString());
                deviceDashboardModel.setDeviceStatusClr(Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()) != null ? Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()).getColor() : Global.id_deviceStatusMap.get("-1").getColor());
                deviceDashboardModel.setDeviceStatusStr(Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()) != null ? Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()).getDescription() : Global.id_deviceStatusMap.get("-1").getColor());
                deviceDashboardModel.setNekey(nmsNeDetail.getNekey());
                deviceDashboardModel.setNodeId(String.valueOf(nmsNeDetail.getNodeId()));
                deviceDashboardModel.setNodeName(Global.nodeId_detail_map.get(nmsNeDetail.getNodeId()) != null ? Global.nodeId_detail_map.get(nmsNeDetail.getNodeId()).getNodeName() : "UNKNOWN");
                deviceDashboardModel.setDownTime(nmsNeDetail.getNeDowntime().toString());
                deviceDashboardModel.setUpTime(nmsNeDetail.getNeUptime().toString());
                deviceDashboardModel.setUrl(nmsNeDetail.getURL());
                deviceDashboardModelList.add(deviceDashboardModel);
            }
            deviceResponseModel.setData(deviceDashboardModelList);
            long count = nmsNeDetailRepo.count(NmsDeviceSpecification.filterBy(message.getFromDownTime(), message.getToDownTime(),
                    message.getFromUpTime(), message.getToUpTime(),
                    message.getDeviceIp(), message.getDeviceName(),
                    message.getDeviceType(), message.getNodeId(),
                    message.getStatus(), message.getSortBy(), message.getSortOrder()));
            deviceResponseModel.setTotal(String.valueOf(count));
            deviceResponseModel.setType("SUCCESS");
            deviceResponseModel.setRemarks("SUCCESSFULLY SENT");
            return deviceResponseModel;
        } catch (Exception ex) {
            deviceResponseModel.setData(null);
            deviceResponseModel.setTotal("0");
            deviceResponseModel.setType("ERROR");
            deviceResponseModel.setRemarks("INCORRECT API");
            return deviceResponseModel;
        }

    }

    public List<NmsNeTypeImage> getNmsNeTypeImage() {

        return nmsNeTypeImageRepo.findAll();
    }

    public List<NmsNeTypesPojo> getNeTypeList() {

        List<NmsNeTypes> nmsNeTypesList = nmsNeTypesRepo.findAll();
        List<NmsNeTypesPojo> returnData = new ArrayList<>();
        for (NmsNeTypes nmsNeTypes : nmsNeTypesList) {
            returnData.add(convertNmsNeTypesToNmsNeTypesPojo(nmsNeTypes));
        }
        return returnData;
    }

    private NmsNeTypesPojo convertNmsNeTypesToNmsNeTypesPojo(NmsNeTypes nmsNeTypes) {

        NmsNeTypesPojo nmsNeTypesPojo = new NmsNeTypesPojo();
        nmsNeTypesPojo.setPollType(nmsNeTypes.getPollType());
        nmsNeTypesPojo.setNeType(nmsNeTypes.getNeType());
        nmsNeTypesPojo.setGroupNo(nmsNeTypes.getGroupNo());
        nmsNeTypesPojo.setIpFlg(nmsNeTypes.getIpFlg());
        nmsNeTypesPojo.setNeDesc(nmsNeTypes.getNeDesc());
        nmsNeTypesPojo.setNeIcon(nmsNeTypes.getNeIcon());
        nmsNeTypesPojo.setIsSnmpDevice(nmsNeTypes.getIsSnmpDevice());
        nmsNeTypesPojo.setPollingInterval(nmsNeTypes.getPollingInterval());
        nmsNeTypesPojo.setSnmpPort(nmsNeTypes.getSnmpPort());
        nmsNeTypesPojo.setSpecificHw(nmsNeTypes.getSpecificHw());
        nmsNeTypesPojo.setIsHddApplicable(nmsNeTypes.getIsHddApplicable());
        nmsNeTypesPojo.setIsCpuApplicable(nmsNeTypes.getIsCpuApplicable());
        nmsNeTypesPojo.setIsRamApplicable(nmsNeTypes.getIsRamApplicable());
        nmsNeTypesPojo.setIsPortApplicable(nmsNeTypes.getIsPortApplicable());
        return nmsNeTypesPojo;
    }

    public DeviceDashboardDataVO getDeviceListByNeType(String neType) {

        DeviceDashboardDataVO deviceData = new DeviceDashboardDataVO();
        List<NmsNeDetail> allNe = nmsNeDetailRepo.findAll();
        List<NmsNeDetail> lst = new ArrayList<>();
        List<NmsDeviceLink> allLink = nmsDeviceLinkRepo.findAll();
        List<NmsDeviceLink> linkList = new ArrayList<>();
        for (NmsNeDetail nmsNeDetail : allNe) {
            if (nmsNeDetail.getNeType().getNeType() == Short.parseShort(neType) && Global.nodeList.contains(nmsNeDetail.getNodeId())) {
                lst.add(nmsNeDetail);
            }
        }
        List<DeviceDashboardVO> deviceList = new ArrayList<>();
        for (NmsNeDetail dbObj : lst) {
            DeviceDashboardVO devObj = new DeviceDashboardVO();
            NmsNeTypes nmsNeType;
            nmsNeType = dbObj.getNeType();
            short neType1 = nmsNeType.getNeType();
            String loc = "";
            String nodeName = "NA";
            Optional<TopologyDetails> topologyDetail = topologyDetailsRepo.findById(dbObj.getNodeId());
            if (topologyDetail.isPresent()) {
                loc = topologyDetail.get().getLocation();
                nodeName = topologyDetail.get().getNodeName();
            }
            if (nmsNeType.getNeType() == AppConstant.VM) {
                for (NmsDeviceLink nmsDeviceLink : allLink) {
                    if (nmsDeviceLink.getNmsNeDetail().getNekey().equals(dbObj.getNekey())) {
                        linkList.add(nmsDeviceLink);
                    }
                }
                for (NmsDeviceLink dbList : linkList) {
                    devObj.setEmsLink(dbList.getDeviceLink());
                }
            } else {
                devObj.setEmsLink("");
            }
            logger.info("Location : " + loc);
            devObj.setDeviceName(dbObj.getNeDesc());
            devObj.setNodename(nodeName + " " + loc);
            devObj.setDeviceIp(dbObj.getNeIp());
            devObj.setDeviceType(neType1 + "");
            devObj.setDeviceTypeStr(AppNmsUtility.getDeviceTypeStr(neType1));
            devObj.setDeviceStatusStr(AppNmsUtility.getStatusStr(dbObj.getNeStatus()));
            devObj.setDeviceStatusClr(AppNmsUtility.getStatusColor(dbObj.getNeStatus()));
            devObj.setNekey(dbObj.getNekey());
            deviceList.add(devObj);
        }
        deviceData.setData(deviceList);
        deviceData.setTotalCount(String.valueOf(deviceList.size()));
        return deviceData;
    }

    public List<DeviceStatusEnum> getDeviceStatusList() {

        return deviceStatusEnumRepo.findAll();
    }

    public List<ProcessStateEnum> getProcessStateEnum() {

        return processStateEnumRepo.findAll();
    }

    public List<NmsNeTypesPojo> getSnmpProfileDeviceTypes() {

        List<NmsNeTypes> nmsNeTypesList = nmsNeTypesRepo.findSnmpDevice();
        List<NmsNeTypesPojo> returnData = new ArrayList<>();
        for (NmsNeTypes nmsNeTypes : nmsNeTypesList) {
            returnData.add(convertNmsNeTypesToNmsNeTypesPojo(nmsNeTypes));
        }
        return returnData;
    }

    public void addDeviceType(NmsNeTypesPojo message) {

        NmsNeTypes nmsNeTypes = new NmsNeTypes();
        nmsNeTypes.setNeType(message.getNeType());
        nmsNeTypes.setNeDesc(message.getNeDesc());
        nmsNeTypes.setNeIcon(message.getNeIcon());
        nmsNeTypes.setSpecificHw((short) 0);
        nmsNeTypes.setPollType(message.getPollType());
        nmsNeTypes.setIpFlg(message.getIpFlg());
        nmsNeTypes.setPollingInterval(message.getPollingInterval());
        nmsNeTypes.setGroupNo(message.getGroupNo());
        nmsNeTypes.setSnmpPort(message.getSnmpPort());
        nmsNeTypes.setIsSnmpDevice(message.getIsSnmpDevice());
        nmsNeTypes.setIsRamApplicable(message.getIsRamApplicable());
        nmsNeTypes.setIsCpuApplicable(message.getIsCpuApplicable());
        nmsNeTypes.setIsHddApplicable(message.getIsHddApplicable());
        nmsNeTypes.setIsPortApplicable(message.getIsPortApplicable());
        nmsNeTypes.setIsConnectivityApplicable(message.getIsConnectivityApplicable());
        nmsNeTypesRepo.save(nmsNeTypes);
    }

    public GenericResponse<?> addDeviceLinkConnectivity(DeviceConnectivityRequest message) {
        try {
            var destinationNeOp = nmsNeDetailRepo.findById(message.getDestinationNekey());
            var sourceNeOp = nmsNeDetailRepo.findById(message.getSourceNekey());
            if (destinationNeOp.isEmpty() || sourceNeOp.isEmpty()) {
                throw new Exception(MessageStringConstants.PROVIDE_VALID_NEKEY);
            }
            var destinationNe = destinationNeOp.get();
            var sourceNe = sourceNeOp.get();
            neConnectivityRepo.save(new NeConnectivity(
                    new NeConnectivityPK(sourceNe.getNekey(), message.getSourcePort(), destinationNe.getNekey(), message.getDestinationPort()),
                    String.valueOf(sourceNe.getNodeId()),
                    sourceNe.getNeIp(),
                    null,
                    String.valueOf(destinationNe.getNodeId()),
                    destinationNe.getNeIp(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    new Date(),
                    SecurityUtils.getCurrentUsername()
            ));
            return new GenericResponse<>(MessageStringConstants.SUCCESS, MessageStringConstants.DATA_ADDED, message);
        } catch (Exception ex) {
            return new GenericResponse<>(MessageStringConstants.FAILED, ex.getMessage(), message);
        }
    }

    public GenericResponse<?> getDeviceLinkConnectivity() {
        try {
            var resFromDb = neConnectivityRepo.findAll();
            var dataToBeSent = new ArrayList<>();

            for (NeConnectivity row : resFromDb) {
                var destinationNeOp = nmsNeDetailRepo.findById(row.getNeConnectivityPK().getDestNekey());
                var sourceNeOp = nmsNeDetailRepo.findById(row.getNeConnectivityPK().getSrcNekey());
                dataToBeSent.add(new DeviceLinkConnectivityPojo(
                        row.getNeConnectivityPK().getDestNekey(),
                        destinationNeOp.map(NmsNeDetail::getNeDesc).orElse(null),
                        row.getNeConnectivityPK().getDestPort(),
                        row.getDestNeip(),
                        row.getNeConnectivityPK().getSrcNekey(),
                        sourceNeOp.map(NmsNeDetail::getNeDesc).orElse(null),
                        row.getNeConnectivityPK().getSrcPort(),
                        row.getSrcNeip()
                ));
            }
            return new GenericResponse<>(MessageStringConstants.SUCCESS, MessageStringConstants.DATA_FETCHED, dataToBeSent);
        } catch (Exception ex) {
            return new GenericResponse<>(MessageStringConstants.FAILED, ex.getMessage(), null);
        }
    }

    public GenericResponse<?> deleteDeviceLinkConnectivity(DeviceConnectivityRequest message) {
        try {
            neConnectivityRepo.deleteById(new NeConnectivityPK(
                    message.getSourceNekey(),
                    message.getSourcePort(),
                    message.getDestinationNekey(),
                    message.getDestinationPort()
            ));
            return new GenericResponse<>(MessageStringConstants.SUCCESS, MessageStringConstants.DATA_DELETED, message);
        } catch (Exception ex) {
            return new GenericResponse<>(MessageStringConstants.FAILED, ex.getMessage(), message);
        }
    }

    public List<SnmpProfileTemplate> getSnmpProfileByNeType(String neType){

        return snmpProfileTemplateRepo.findByneType(Short.parseShort(neType));
    }

    public List<String> getBackupTypeList() {

        List<String> backTypeList = new ArrayList<>();
        backTypeList.add("AUTO");
        backTypeList.add("MANUAL");
        return backTypeList;
    }

    public Map<String, Object> updateDeviceType(EditDeviceTypeModel message){

        Map<String, Object> response = new HashMap<>();
        try{
            Optional<NmsNeTypes> nmsNeTypes = nmsNeTypesRepo.findById(Short.parseShort(message.getNeType()));
            if(nmsNeTypes.isPresent()){
                nmsNeTypes.get().setSpecificHw(Short.parseShort(message.getSpecificHw()));
                nmsNeTypes.get().setPollType(Short.parseShort(message.getPollType()));
                nmsNeTypes.get().setPollingInterval(Short.parseShort(message.getPollingInterval()));
                nmsNeTypes.get().setSnmpPort(Integer.parseInt(message.getSnmpPort()));
                nmsNeTypes.get().setIsSnmpDevice(Short.parseShort(message.getIsSnmpDevice()));
                nmsNeTypes.get().setIsRamApplicable(Short.parseShort(message.getIsRamApplicable()));
                nmsNeTypes.get().setIsCpuApplicable(Short.parseShort(message.getIsCpuApplicable()));
                nmsNeTypes.get().setIsHddApplicable(Short.parseShort(message.getIsHddApplicable()));
                nmsNeTypes.get().setIsPortApplicable(Short.parseShort(message.getIsPortApplicable()));
                nmsNeTypesRepo.save(nmsNeTypes.get());
                response.put(MessageStringConstants.DATA, nmsNeTypes.get());
                response.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_UPDATED);
                response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            } else {
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, "DEVICE TYPE IS INCORRECT !!!");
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

    public Map<String, Object> getHDDListByDeviceKey(String neKey) {

        Map<String, Object> responseMap = new HashMap<>();
        try{
            List<NmsNeHdd> nmsNeHddList = nmsNeHddRepo.findBynekeyNekey(neKey);
            List<String> mountOnList = new ArrayList<>();
            for(NmsNeHdd nmsNeHdd : nmsNeHddList){
                if(!mountOnList.contains(nmsNeHdd.getMounton())){
                    mountOnList.add(nmsNeHdd.getMounton());
                }
            }
            if(!mountOnList.isEmpty()) {
                responseMap.put(MessageStringConstants.DATA, mountOnList);
                responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
                responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            } else {
                responseMap.put(MessageStringConstants.DATA, "DISK HAS NOT BEEN FETCHED. SET THE THRESHOLD LATER !!");
                responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
                responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            }
        } catch (Exception ex){
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
        }
        return responseMap;
    }

    public Map<String, Object> getDeviceListByIsConnectivityAvailable() {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            List<NmsNeTypes> nmsNeTypesList = nmsNeTypesRepo.findConnectivityType();
            List<NmsNeDetail> nmsNeDetailList = nmsNeDetailRepo.findByNeTypeIn(nmsNeTypesList);
            List<DeviceDashboardModel> deviceDashboardModelList = new ArrayList<>();
            for (NmsNeDetail nmsNeDetail : nmsNeDetailList) {
                DeviceDashboardModel deviceDashboardModel = new DeviceDashboardModel();
                deviceDashboardModel.setDeviceName(nmsNeDetail.getNeDesc());
                deviceDashboardModel.setDeviceType(nmsNeDetail.getNeType().getNeType().toString());
                deviceDashboardModel.setDeviceTypeStr(nmsNeDetail.getNeType().getNeDesc());
                deviceDashboardModel.setDeviceIp(nmsNeDetail.getNeIp());
                deviceDashboardModel.setDeviceStatus(nmsNeDetail.getNeStatus().toString());
                deviceDashboardModel.setDeviceStatusClr(Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()) != null ? Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()).getColor() : Global.id_deviceStatusMap.get("-1").getColor());
                deviceDashboardModel.setDeviceStatusStr(Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()) != null ? Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()).getDescription() : Global.id_deviceStatusMap.get("-1").getColor());
                deviceDashboardModel.setNekey(nmsNeDetail.getNekey());
                deviceDashboardModel.setNodeId(String.valueOf(nmsNeDetail.getNodeId()));
                //deviceDashboardModel.setNodeName(nmsNeDetail.getNodeKey().getDescription());
                deviceDashboardModel.setDownTime(nmsNeDetail.getNeDowntime().toString());
                deviceDashboardModel.setUpTime(nmsNeDetail.getNeUptime().toString());
                deviceDashboardModel.setUrl(nmsNeDetail.getURL());
                deviceDashboardModelList.add(deviceDashboardModel);
            }
            responseMap.put(MessageStringConstants.DATA, deviceDashboardModelList);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
        }
        return responseMap;
    }

    public Map<String, Object> getDeviceListForDestination(String srcNeKey) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            List<NmsNeDetail> nmsNeDetailList = nmsNeDetailRepo.getDeviceListNotByNeKey(srcNeKey);
            List<DeviceDashboardModel> deviceDashboardModelList = new ArrayList<>();
            for (NmsNeDetail nmsNeDetail : nmsNeDetailList) {
                DeviceDashboardModel deviceDashboardModel = new DeviceDashboardModel();
                deviceDashboardModel.setDeviceName(nmsNeDetail.getNeDesc());
                deviceDashboardModel.setDeviceType(nmsNeDetail.getNeType().getNeType().toString());
                deviceDashboardModel.setDeviceTypeStr(nmsNeDetail.getNeType().getNeDesc());
                deviceDashboardModel.setDeviceIp(nmsNeDetail.getNeIp());
                deviceDashboardModel.setDeviceStatus(nmsNeDetail.getNeStatus().toString());
                deviceDashboardModel.setDeviceStatusClr(Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()) != null ? Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()).getColor() : Global.id_deviceStatusMap.get("-1").getColor());
                deviceDashboardModel.setDeviceStatusStr(Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()) != null ? Global.id_deviceStatusMap.get(nmsNeDetail.getNeStatus().toString()).getDescription() : Global.id_deviceStatusMap.get("-1").getColor());
                deviceDashboardModel.setNekey(nmsNeDetail.getNekey());
                deviceDashboardModel.setNodeId(String.valueOf(nmsNeDetail.getNodeId()));
                //deviceDashboardModel.setNodeName(nmsNeDetail.getNodeKey().getDescription());
                deviceDashboardModel.setDownTime(nmsNeDetail.getNeDowntime().toString());
                deviceDashboardModel.setUpTime(nmsNeDetail.getNeUptime().toString());
                deviceDashboardModel.setUrl(nmsNeDetail.getURL());
                deviceDashboardModelList.add(deviceDashboardModel);
            }
            responseMap.put(MessageStringConstants.DATA, deviceDashboardModelList);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
        }
        return responseMap;
    }

    public Map<String, Object> getPortListByNeKey(String neKey) {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            NmsNeDetail nmsNeDetail = Global.neKey_nmsNeDetail_map.get(neKey);
            List<Integer> portList = new ArrayList<>();
            if(nmsNeDetail.getNeType().getIsConnectivityApplicable().equals((short) 1)){
                portList = nmsPerfIftableRepo.findPorts(neKey);
            } else {
                portList.add(1);
            }
            responseMap.put(MessageStringConstants.DATA, portList);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
        }
        return responseMap;
    }

    public Map<String, Object> getCPUThresholdTable() {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            List<ThresholdConfigModel> thresholdConfigModelList = new ArrayList<>();
            List<CPUConfig> cpuConfigList = cpuConfigRepo.findAll();
            for (CPUConfig cpuConfig : cpuConfigList) {
                ThresholdConfigModel thresholdConfigModel = new ThresholdConfigModel();
                thresholdConfigModel.setNeKey(cpuConfig.getNekey());
                thresholdConfigModel.setDeviceName(Global.neKey_nmsNeDetail_map.get(cpuConfig.getNekey()).getNeDesc());
                thresholdConfigModel.setCurrentValue(cpuConfig.getCurrentValue());
                thresholdConfigModel.setThreshold(cpuConfig.getThreshold());
                thresholdConfigModel.setUpdateTime(cpuConfig.getUpdatingTime());
                thresholdConfigModelList.add(thresholdConfigModel);
            }
            responseMap.put(MessageStringConstants.DATA, thresholdConfigModelList);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
        }
        return responseMap;
    }

    public Map<String, Object> getRAMThresholdTable() {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            List<ThresholdConfigModel> thresholdConfigModelList = new ArrayList<>();
            List<RAMConfig> ramConfigList = ramConfigRepo.findAll();
            for (RAMConfig ramConfig : ramConfigList) {
                ThresholdConfigModel thresholdConfigModel = new ThresholdConfigModel();
                thresholdConfigModel.setNeKey(ramConfig.getNekey());
                thresholdConfigModel.setDeviceName(Global.neKey_nmsNeDetail_map.get(ramConfig.getNekey()).getNeDesc());
                thresholdConfigModel.setCurrentValue(ramConfig.getCurrentValue());
                thresholdConfigModel.setThreshold(ramConfig.getThreshold());
                thresholdConfigModel.setUpdateTime(ramConfig.getUpdatingTime());
                thresholdConfigModelList.add(thresholdConfigModel);
            }
            responseMap.put(MessageStringConstants.DATA, thresholdConfigModelList);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
        }
        return responseMap;
    }

    public Map<String, Object> getHDDThresholdTable() {

        Map<String, Object> responseMap = new HashMap<>();
        try {
            Map<String, List<ThresholdHddConfigInfo>> neKey_thresholdHddConfigInfo_map = new HashMap<>();
            List<HDDConfig> hddConfigList = hddConfigRepository.findAll();
            for(HDDConfig hddConfig : hddConfigList) {
                ThresholdHddConfigInfo thresholdHddConfigInfo = new ThresholdHddConfigInfo();
                thresholdHddConfigInfo.setMountOn(hddConfig.getHddConfigPK().getMounton());
                thresholdHddConfigInfo.setThreshold(hddConfig.getThreshold());
                thresholdHddConfigInfo.setCurrentValue(hddConfig.getCurrentValue());
                thresholdHddConfigInfo.setUpdateTime(hddConfig.getUpdatingTime());
                List<ThresholdHddConfigInfo> tempList;
                if(neKey_thresholdHddConfigInfo_map.containsKey(hddConfig.getHddConfigPK().getNekey())) {
                    tempList = neKey_thresholdHddConfigInfo_map.get(hddConfig.getHddConfigPK().getNekey());
                } else {
                    tempList = new ArrayList<>();
                }
                tempList.add(thresholdHddConfigInfo);
                neKey_thresholdHddConfigInfo_map.put(hddConfig.getHddConfigPK().getNekey(),tempList);
            }
            List<ThresholdHddConfigModel> thresholdHddConfigModelList = new ArrayList<>();
            for(Map.Entry<String, List<ThresholdHddConfigInfo>> entry : neKey_thresholdHddConfigInfo_map.entrySet()) {
                ThresholdHddConfigModel thresholdHddConfigModel = new ThresholdHddConfigModel();
                thresholdHddConfigModel.setNeKey(entry.getKey());
                thresholdHddConfigModel.setDeviceName(Global.neKey_nmsNeDetail_map.get(entry.getKey()).getNeDesc());
                thresholdHddConfigModel.setMountOnList(entry.getValue());
                thresholdHddConfigModelList.add(thresholdHddConfigModel);
            }
            responseMap.put(MessageStringConstants.DATA, thresholdHddConfigModelList);
            responseMap.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
        } catch (Exception ex) {
            responseMap.put(MessageStringConstants.DATA, null);
            responseMap.put(MessageStringConstants.REMARK, ex.getMessage());
            responseMap.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
        }
        return responseMap;
    }

    public Map<String, Object> addGUIDashboardConfigurationData(NmsGuiDashboardConfigurationData message){

        Map<String, Object> response = new HashMap<>();
        try{
            Optional<NmsGuiDashboardConfigurationData> guiDataList = nmsGuiDashboardConfigurationDataRepo.findById(message.getKey());
            if(guiDataList.isPresent()){
                guiDataList.get().setValue(message.getValue());
                guiDataList.get().setName(message.getName());
                nmsGuiDashboardConfigurationDataRepo.save(guiDataList.get());
                response.put(MessageStringConstants.DATA, guiDataList.get());
                response.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_UPDATED);
                response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            } else {
                nmsGuiDashboardConfigurationDataRepo.save(message);
                response.put(MessageStringConstants.DATA, message);
                response.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_ADDED);
                response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            }
            return response;
        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.REMARK, ex.getMessage());
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            return response;
        }
    }

    public Map<String, Object> deleteGUIDashboardConfigurationData(String key){

        Map<String, Object> response = new HashMap<>();
        try{
            nmsGuiDashboardConfigurationDataRepo.deleteById(key);
            response.put(MessageStringConstants.DATA, key);
            response.put(MessageStringConstants.REMARK, MessageStringConstants.DATA_DELETED);
            response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            return response;
        } catch (Exception ex){
            response.put(MessageStringConstants.DATA, null);
            response.put(MessageStringConstants.REMARK, ex.getMessage());
            response.put(MessageStringConstants.TYPE, MessageStringConstants.ERROR);
            return response;
        }
    }

    public Map<String, Object> getGUIDashboardConfigurationDataById(String key){

        Map<String, Object> response = new HashMap<>();
        try{
            Optional<NmsGuiDashboardConfigurationData> guiDataList = nmsGuiDashboardConfigurationDataRepo.findById(key);
            if(guiDataList.isPresent()){
                response.put(MessageStringConstants.DATA, guiDataList.get());
                response.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
                response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            } else {
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, "NO SUCH KEY IS PRESENT. PLEASE ENTER THE CORRECT KEY !!");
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

    public Map<String, Object> getGUIDashboardConfigurationDataByName(String name){

        Map<String, Object> response = new HashMap<>();
        try{
            List<NmsGuiDashboardConfigurationData> guiDataList = nmsGuiDashboardConfigurationDataRepo.findByName(name);
            if(!guiDataList.isEmpty()){
                response.put(MessageStringConstants.DATA, guiDataList);
                response.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
                response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            } else {
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, "NO SUCH NAME IS PRESENT. PLEASE ENTER THE CORRECT NAME !!");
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

    public Map<String, Object> getGUIDashboardConfigurationDataByUserId(String userId){

        Map<String, Object> response = new HashMap<>();
        try{
            List<NmsGuiDashboardConfigurationData> guiDataList = nmsGuiDashboardConfigurationDataRepo.findByUserId(userId);
            if(!guiDataList.isEmpty()){
                response.put(MessageStringConstants.DATA, guiDataList);
                response.put(MessageStringConstants.REMARK, MessageStringConstants.SENT);
                response.put(MessageStringConstants.TYPE, MessageStringConstants.SUCCESS);
            } else {
                response.put(MessageStringConstants.DATA, null);
                response.put(MessageStringConstants.REMARK, "NO SUCH USER ID IS PRESENT. PLEASE ENTER THE CORRECT USER ID !!");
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

    public void handleNeProcessHealthUpdate(String neIP, Short status) {

        try {
            var device = nmsNeDetailRepo.findByneIp(neIP);

            if (device.isEmpty()) {
                throw new Exception("IP does not exist");
            }
            if (status.equals(AppConstant.DISCONNECTED)) {
                nmsNeProcessesRepo.updateProcessByNekey(AppConstant.PROCESS_DOWN, AppConstant.PROCESS_DOWN, device.getFirst().getNekey());
            } else if (status.equals(AppConstant.CONNECTED)) {
                nmsNeProcessesRepo.updateProcessByNekey(AppConstant.PROCESS_UP, AppConstant.PROCESS_UP, device.getFirst().getNekey());
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage());
        }
    }
}
