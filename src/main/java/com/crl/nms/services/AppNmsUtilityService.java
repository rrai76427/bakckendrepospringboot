package com.crl.nms.services;

import com.crl.nms.authServices.AuthenticationService;
import com.crl.nms.databases.*;
import com.crl.nms.global.Global;
import com.crl.nms.messages.NmsNeDetailPojo;
import com.crl.nms.model.*;
import com.crl.nms.repository.*;
import com.crl.nms.token.Token;
import com.crl.nms.token.TokenRepository;
import com.crl.nms.utility.*;
import com.crl.nms.vo.D3HierarchicalVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

/**
 * @author Sneha Prajapati
 */
@Service
@Transactional
public class AppNmsUtilityService {

    @Value(value = "${server.port}")
    private String portAddress;
    @Autowired
    NmsNeDetailRepo neDetailRepo;

    @Autowired
    NmsNeSnmpConfigRepo snmpConfigRepo;

    @Autowired
    SnmpProfileTemplateRepo snmpProfileTemplateRepo;

    @Autowired
    TopologyDetailsRepo topologyRepo;

    @Autowired
    NmsLevelRepo levelRepo;

    @Autowired
    NmsNeTypesRepo typeRepo;

    @Autowired
    EnterpriseRepositoryRepo enterpriseRepo;

    @Autowired
    EnterpriseParamTemplateRepo enterpriseParamTemplateRepo;

    @Autowired
    KafkaMessage kafkaMessage;

    @Autowired
    CustomDashboardService customDashboardService;

    @Autowired
    NmsDurationConfigRepo nmsDurationConfigRepo;

    @Autowired
    DeviceStatusEnumRepo deviceStatusEnumRepo;

    @Autowired
    AlarmSeverityEnumRepo alarmSeverityEnumRepo;

    @Autowired
    TokenRepository tokenRepository;

    @Autowired
    ProcessStateEnumRepo processStateEnumRepo;

    @Autowired
    ProcessStatusEnumRepo processStatusEnumRepo;

    @Autowired
    AuthenticationService authenticationService;

    @Autowired
    LinkStatusEnumRepo linkStatusEnumRepo;

    @Autowired
    GeoMapTypeListRepo geoMapTypeListRepo;

    @Autowired
    TopologyService topologyService;

    @Autowired
    AuthenticationProtocolEnumRepo authenticationProtocolEnumRepo;

    @Autowired
    PrivacyProtocolEnumRepo privacyProtocolEnumRepo;

    private static final Logger logger = LoggerFactory.getLogger(AppNmsUtilityService.class);

    private final ObjectMapper objectMapper=new ObjectMapper();

    public void initializeService() {

        try {
            getNMSLevelInfo();
            getNEDetailsList();
            topologyService.treeHierarchyInit();
            AppNmsUtility.initNeTypeList();
            initializeNEType();
            initializeGeoMapType();
            initializeNeKeyNodeIdIpNeKeyMap();
            customDashboardService.initializeCustomDashboard();
            AppNmsUtility.initFaultOpenCloseList();
            D3HierarchicalVO obj = getHierarchicalView();
            initializeNeTypeNeKeysMap();
            initializeDurationMap();
            initializeSNMPNeDetail();
            getKafkaIp();
            getNodeDetail();
            getAuthenticationProtocolList();
            getPrivacyProtocolList();
            initializeIpBasedNeDetail();
            initializeNeKeyBasedNeDetail();
            initializeAlarmSeverityEnum();
            initializeProcessStateEnum();
            initializeProcessStatusEnum();
            initializeLinkStatusEnum();
            initializeValidToken();
            initializeDeviceStatusEnum();
            initializeDeviceType();
            createSnmpCommandsRouter();
            createSnmpCommandsSwitch();
            createSnmpCommandsUps();
            createSnmpJSONSwitch();
            createSnmpJSONRouter();
            createSnmpJSONUps();
            createSnmpJSONRadio();
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }

    public void getKafkaIp() {

        List<NmsLevel> nmsLevelList = levelRepo.findAll();
        if (!nmsLevelList.isEmpty()) {
            Global.KafkaIp = nmsLevelList.getFirst().getNmsLevelPK().getNmsIp();
        }
    }

    public void getNEDetailsList() {

        List<NmsNeDetail> nedetailsList = neDetailRepo.findAll();
        for (NmsNeDetail nmsNeDetail : nedetailsList) {
            NmsNeDetailModel ObjList = new NmsNeDetailModel();
            ObjList.setNeKey(nmsNeDetail.getNekey());
            ObjList.setNeDesc(nmsNeDetail.getNeDesc());
            ObjList.setNeIp(nmsNeDetail.getNeIp());
            ObjList.setNeStatus(nmsNeDetail.getNeStatus() + "");
            ObjList.setNeType(nmsNeDetail.getNeType().getNeType());
            //ObjList.setNodeKey(nmsNeDetail.getNodeKey().getNodeKey());
            ObjList.setNodeId(nmsNeDetail.getNodeId());
            synchronized (Global.neDetailsViewInfo) {
                Global.neDetailsViewInfo.put(nmsNeDetail.getNekey().trim(), ObjList);
            }
        }
    }

    public void getNMSLevelInfo() {

        List<NmsLevel> level = levelRepo.findAll();
        NmsLevel nmsLevel = null;
        if (level.size() == 1) {
            nmsLevel = level.get(0);
        }
        Global.nmsLevel = nmsLevel;
        if (Global.nmsLevel == null) {
            if (Global.DEBUG) {
                logger.error(" initializeUIService  Error = NmsLevel Row empty");
            }
        }
        logger.info("InitializeUIService  Global.nmsLevel = " + Global.nmsLevel);
    }

    public void createSnmpCommandsRouter() {
        Map<String, List<Short>> profileIdMap = new HashMap<>();
        List<NmsNeSnmpConfig> snmpConfigList = snmpConfigRepo.findAll();
        for (NmsNeSnmpConfig lst : snmpConfigList) {
            String neKey = lst.getNmsNeSnmpConfigPK().getNekey();
            if (neKey.contains(String.valueOf(AppConstant.ROUTER))) {
                List<Short> profileList;
                if (profileIdMap.containsKey(lst.getNmsNeSnmpConfigPK().getNekey())) {
                    profileList = profileIdMap.get(lst.getNmsNeSnmpConfigPK().getNekey());
                } else {
                    profileList = new ArrayList<>();
                }
                profileList.add(lst.getNmsNeSnmpConfigPK().getProfileId());
                profileIdMap.put(lst.getNmsNeSnmpConfigPK().getNekey(), profileList);
            }
        }
        logger.info("Router map :" + profileIdMap);
        if (!profileIdMap.isEmpty()) {
            List<SnmpInfo> snmpInfoList = new ArrayList<>();
            for (Map.Entry<String, List<Short>> entry : profileIdMap.entrySet()) {
                String neKey = entry.getKey();
                Optional<NmsNeDetail> neDetail = neDetailRepo.findById(neKey);
                List<EnterpriseParamTemplate> enterpriseParamTemplateList = enterpriseParamTemplateRepo.findByenterpriseParamTemplatePKNekey(neKey);
                List<EnterpriseRepository> enterpriseRepositories = new ArrayList<>();
                List<String> templateNameList = new ArrayList<>();
                for (EnterpriseParamTemplate enterpriseParamTemplate : enterpriseParamTemplateList) {
                    if (!templateNameList.contains(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName())) {
                        templateNameList.add(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName());
                    }
                }
                for (String templateName : templateNameList) {
                    List<EnterpriseRepository> enterpriseRepositoryList = enterpriseRepo.findByenterpriseRepositoryPKTemplateName(templateName);
                    enterpriseRepositories.addAll(enterpriseRepositoryList);
                }
                if (neDetail.isPresent()) {
                    List<LeafModel> leafObjectList = new ArrayList<>();
                    List<TableModel> tableObjectList = new ArrayList<>();
                    String walkCommand = "";
                    List<Short> profileIds = entry.getValue();
                    for (Short profileId : profileIds) {
                        Optional<SnmpProfileTemplate> snmpProfile = snmpProfileTemplateRepo.findById(profileId);
                        if (snmpProfile.isPresent()) {
                            String getCommand = "";
                            walkCommand = createWalkCommand(snmpProfile.get(), neDetail.get());
                            for (EnterpriseRepository enterpriseRepository : enterpriseRepositories) {
                                if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_LEAF)) {
                                    getCommand = createGetCommand(snmpProfile.get(), neDetail.get(), enterpriseRepository);
                                    LeafModel leafModel = LeafModel.builder()
                                            .getCommand(getCommand)
                                            .oid(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid())
                                            .paramName(enterpriseRepository.getParamName())
                                            .build();
                                    leafObjectList.add(leafModel);
                                } else if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_TABLE)) {
                                    getCommand = createTableCommand(snmpProfile.get(), neDetail.get(), enterpriseRepository);
                                    TableModel tableModel = TableModel.builder()
                                            .oid(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid())
                                            .walkCommand(getCommand)
                                            .paramName(enterpriseRepository.getParamName())
                                            .build();
                                    tableObjectList.add(tableModel);
                                }
                            }
                        }
                    }
                    SnmpInfo snmpInfo = SnmpInfo.builder()
                            .neKey(neKey)
                            .ipAddress(neDetail.get().getNeIp())
                            .leafObjectList(leafObjectList)
                            .tableObjectList(tableObjectList)
                            .walkCommand(walkCommand)
                            .build();
                    snmpInfoList.add(snmpInfo);
                }
            }
            SnmpMessageInfo snmpMessageInfo = SnmpMessageInfo.builder().snmpInfo(snmpInfoList).build();
            Global.snmpInfoList.add(snmpMessageInfo);
            kafkaMessage.sendRouterMsgToNodeJs(snmpMessageInfo);
        }
    }

    public void createSnmpCommandsSwitch() {

        Map<String, List<Short>> profileIdMap = new HashMap<>();
        List<NmsNeSnmpConfig> snmpConfigList = snmpConfigRepo.findAll();
        for (NmsNeSnmpConfig lst : snmpConfigList) {
            String neKey = lst.getNmsNeSnmpConfigPK().getNekey();
            if (neKey.contains(String.valueOf(AppConstant.SWITCH))) {
                List<Short> profileList;
                if (profileIdMap.containsKey(lst.getNmsNeSnmpConfigPK().getNekey())) {
                    profileList = profileIdMap.get(lst.getNmsNeSnmpConfigPK().getNekey());
                } else {
                    profileList = new ArrayList<>();
                }
                profileList.add(lst.getNmsNeSnmpConfigPK().getProfileId());
                profileIdMap.put(lst.getNmsNeSnmpConfigPK().getNekey(), profileList);
            }
        }
        logger.info("Switch map :" + profileIdMap);
        if (!profileIdMap.isEmpty()) {
            List<SnmpInfo> snmpInfoList = new ArrayList<>();
            for (Map.Entry<String, List<Short>> entry : profileIdMap.entrySet()) {
                String neKey = entry.getKey();
                Optional<NmsNeDetail> neDetail = neDetailRepo.findById(neKey);
                List<EnterpriseParamTemplate> enterpriseParamTemplateList = enterpriseParamTemplateRepo.findByenterpriseParamTemplatePKNekey(neKey);
                List<EnterpriseRepository> enterpriseRepositories = new ArrayList<>();
                List<String> templateNameList = new ArrayList<>();
                for (EnterpriseParamTemplate enterpriseParamTemplate : enterpriseParamTemplateList) {
                    if (!templateNameList.contains(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName())) {
                        templateNameList.add(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName());
                    }
                }
                for (String templateName : templateNameList) {
                    List<EnterpriseRepository> enterpriseRepositoryList = enterpriseRepo.findByenterpriseRepositoryPKTemplateName(templateName);
                    enterpriseRepositories.addAll(enterpriseRepositoryList);
                }
                if (neDetail.isPresent()) {
                    List<LeafModel> leafObjectList = new ArrayList<>();
                    List<TableModel> tableObjectList = new ArrayList<>();
                    String walkCommand = "";
                    List<Short> profileIds = entry.getValue();
                    for (Short profileId : profileIds) {
                        Optional<SnmpProfileTemplate> snmpProfile = snmpProfileTemplateRepo.findById(profileId);
                        if (snmpProfile.isPresent()) {
                            String getCommand = "";
                            walkCommand = createWalkCommand(snmpProfile.get(), neDetail.get());
                            for (EnterpriseRepository enterpriseRepository : enterpriseRepositories) {
                                if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_LEAF)) {
                                    getCommand = createGetCommand(snmpProfile.get(), neDetail.get(), enterpriseRepository);
                                    LeafModel leafModel = LeafModel.builder()
                                            .getCommand(getCommand)
                                            .oid(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid())
                                            .paramName(enterpriseRepository.getParamName())
                                            .build();
                                    leafObjectList.add(leafModel);
                                } else if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_TABLE)) {
                                    getCommand = createTableCommand(snmpProfile.get(), neDetail.get(), enterpriseRepository);
                                    TableModel tableModel = TableModel.builder()
                                            .oid(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid())
                                            .walkCommand(getCommand)
                                            .paramName(enterpriseRepository.getParamName())
                                            .build();
                                    tableObjectList.add(tableModel);
                                }
                            }
                        }
                    }
                    SnmpInfo snmpInfo = SnmpInfo.builder()
                            .neKey(neKey)
                            .ipAddress(neDetail.get().getNeIp())
                            .leafObjectList(leafObjectList)
                            .tableObjectList(tableObjectList)
                            .walkCommand(walkCommand)
                            .build();
                    snmpInfoList.add(snmpInfo);
                }
            }
            SnmpMessageInfo snmpMessageInfo = SnmpMessageInfo.builder().snmpInfo(snmpInfoList).build();
            Global.snmpInfoList.add(snmpMessageInfo);
            kafkaMessage.sendSwitchMsgToNodeJs(snmpMessageInfo);
        }
    }


    public void createSnmpCommandsUps() {

        Map<String, List<Short>> profileIdMap = new HashMap<>();
        List<NmsNeSnmpConfig> snmpConfigList = snmpConfigRepo.findAll();
        for (NmsNeSnmpConfig lst : snmpConfigList) {
            String neKey = lst.getNmsNeSnmpConfigPK().getNekey();
            if (neKey.contains(String.valueOf(AppConstant.UPS))) {
                List<Short> profileList;
                if (profileIdMap.containsKey(lst.getNmsNeSnmpConfigPK().getNekey())) {
                    profileList = profileIdMap.get(lst.getNmsNeSnmpConfigPK().getNekey());
                } else {
                    profileList = new ArrayList<>();
                }
                profileList.add(lst.getNmsNeSnmpConfigPK().getProfileId());
                profileIdMap.put(lst.getNmsNeSnmpConfigPK().getNekey(), profileList);
            }
        }
        logger.info("UPS map :" + profileIdMap);
        if (!profileIdMap.isEmpty()) {
            List<SnmpInfo> snmpInfoList = new ArrayList<>();
            for (Map.Entry<String, List<Short>> entry : profileIdMap.entrySet()) {
                String neKey = entry.getKey();
                Optional<NmsNeDetail> neDetail = neDetailRepo.findById(neKey);
                List<EnterpriseParamTemplate> enterpriseParamTemplateList = enterpriseParamTemplateRepo.findByenterpriseParamTemplatePKNekey(neKey);
                List<EnterpriseRepository> enterpriseRepositories = new ArrayList<>();
                List<String> templateNameList = new ArrayList<>();
                for (EnterpriseParamTemplate enterpriseParamTemplate : enterpriseParamTemplateList) {
                    if (!templateNameList.contains(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName())) {
                        templateNameList.add(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName());
                    }
                }
                for (String templateName : templateNameList) {
                    List<EnterpriseRepository> enterpriseRepositoryList = enterpriseRepo.findByenterpriseRepositoryPKTemplateName(templateName);
                    enterpriseRepositories.addAll(enterpriseRepositoryList);
                }
                if (neDetail.isPresent()) {
                    List<LeafModel> leafObjectList = new ArrayList<>();
                    List<TableModel> tableObjectList = new ArrayList<>();
                    String walkCommand = "";
                    List<Short> profileIds = entry.getValue();
                    for (Short profileId : profileIds) {
                        Optional<SnmpProfileTemplate> snmpProfile = snmpProfileTemplateRepo.findById(profileId);
                        if (snmpProfile.isPresent()) {
                            String getCommand = "";
                            walkCommand = createWalkCommand(snmpProfile.get(), neDetail.get());
                            for (EnterpriseRepository enterpriseRepository : enterpriseRepositories) {
                                if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_LEAF)) {
                                    getCommand = createGetCommand(snmpProfile.get(), neDetail.get(), enterpriseRepository);
                                    LeafModel leafModel = LeafModel.builder()
                                            .getCommand(getCommand)
                                            .oid(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid())
                                            .paramName(enterpriseRepository.getParamName())
                                            .build();
                                    leafObjectList.add(leafModel);
                                } else if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_TABLE)) {
                                    getCommand = createTableCommand(snmpProfile.get(), neDetail.get(), enterpriseRepository);
                                    TableModel tableModel = TableModel.builder()
                                            .oid(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid())
                                            .walkCommand(getCommand)
                                            .paramName(enterpriseRepository.getParamName())
                                            .build();
                                    tableObjectList.add(tableModel);
                                }
                            }
                        }
                    }
                    SnmpInfo snmpInfo = SnmpInfo.builder()
                            .neKey(neKey)
                            .ipAddress(neDetail.get().getNeIp())
                            .leafObjectList(leafObjectList)
                            .tableObjectList(tableObjectList)
                            .walkCommand(walkCommand)
                            .build();
                    snmpInfoList.add(snmpInfo);
                }
            }
            SnmpMessageInfo snmpMessageInfo = SnmpMessageInfo.builder().snmpInfo(snmpInfoList).build();
            Global.snmpInfoList.add(snmpMessageInfo);
            kafkaMessage.sendUpsMsgToNodeJs(snmpMessageInfo);
        }
    }

    private String createWalkCommand(SnmpProfileTemplate snmpProfile, NmsNeDetail neDetail) {

        String command = "";
        if (snmpProfile.getSnmpVersion().equals(AppConstant.SNMP_VER1)) {
            command = new StringBuilder()
                    .append("snmpwalk -v ").append(snmpProfile.getSnmpVersion())
                    .append(" -On ")
                    .append(" -c ").append(snmpProfile.getSnmpCommunity()).append(" ")
                    .append(neDetail.getNeIp())
                    .append(":").append(snmpProfile.getSnmpPort())
                    .append(" 1.3")
                    .toString();
        } else if (snmpProfile.getSnmpVersion().equals(AppConstant.SNMP_VER2)) {
            command = new StringBuilder()
                    .append("snmpwalk -v").append(snmpProfile.getSnmpVersion())
                    .append("c ")
                    .append(" -On ")
                    .append(" -c ").append(snmpProfile.getSnmpCommunity()).append(" ")
                    .append(neDetail.getNeIp())
                    .append(":").append(snmpProfile.getSnmpPort())
                    .append(" 1.3")
                    .toString();
        } else if (snmpProfile.getSnmpVersion().equals(AppConstant.SNMP_VER3)) {
            command = new StringBuilder()
                    .append("snmpwalk -v").append(snmpProfile.getSnmpVersion())
                    .append(" -On ")
                    .append(" -u ").append(snmpProfile.getSnmpV3User()).append(" ")
                    .append(" -l ").append(AppNmsUtility.getSecurityString(snmpProfile.getSnmpV3Security())).append(" ")
                    .append(" -a ").append(Global.id_authentication_map.get(snmpProfile.getSnmpV3Authprotocol()).getProtocol()).append(" ")
                    .append(" -A ").append(snmpProfile.getSnmpV3Pass()).append(" ")
                    .append(" -x ").append(Global.id_privacy_map.get(snmpProfile.getSnmpV3Privacyprotocol()).getProtocol()).append(" ")
                    .append(" -X ").append(snmpProfile.getSnmpV3Privacypass()).append(" ")
                    .append(neDetail.getNeIp())
                    .append(":").append(snmpProfile.getSnmpPort())
                    .append(" 1.3")
                    .toString();
        }
        return command;
    }

    private String createGetCommand(SnmpProfileTemplate snmpProfile, NmsNeDetail neDetail, EnterpriseRepository enterpriseRepository) {

        String command = "";
        if (snmpProfile.getSnmpVersion().equals(AppConstant.SNMP_VER1)) {
            command = new StringBuilder()
                    .append("snmpget -v ").append(snmpProfile.getSnmpVersion())
                    .append(" -On ")
                    .append(" -c ").append(snmpProfile.getSnmpCommunity()).append(" ")
                    .append(neDetail.getNeIp())
                    .append(":").append(snmpProfile.getSnmpPort())
                    .append(" ")
                    .append(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid())
                    .toString();
        } else if (snmpProfile.getSnmpVersion().equals(AppConstant.SNMP_VER2)) {
            command = new StringBuilder()
                    .append("snmpget -v").append(snmpProfile.getSnmpVersion())
                    .append("c")
                    .append(" -On ")
                    .append(" -c ").append(snmpProfile.getSnmpCommunity()).append(" ")
                    .append(neDetail.getNeIp())
                    .append(":").append(snmpProfile.getSnmpPort())
                    .append(" ")
                    .append(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid())
                    .toString();
        } else if (snmpProfile.getSnmpVersion().equals(AppConstant.SNMP_VER3)) {
            command = new StringBuilder()
                    .append("snmpget -v").append(snmpProfile.getSnmpVersion())
                    .append(" -On ")
                    .append(" -u ").append(snmpProfile.getSnmpV3User()).append(" ")
                    .append(" -l ").append(AppNmsUtility.getSecurityString(snmpProfile.getSnmpV3Security())).append(" ")
                    .append(" -a ").append(Global.id_authentication_map.get(snmpProfile.getSnmpV3Authprotocol()).getProtocol()).append(" ")
                    .append(" -A ").append(snmpProfile.getSnmpV3Pass()).append(" ")
                    .append(" -x ").append(Global.id_privacy_map.get(snmpProfile.getSnmpV3Privacyprotocol()).getProtocol()).append(" ")
                    .append(" -X ").append(snmpProfile.getSnmpV3Privacypass()).append(" ")
                    .append(neDetail.getNeIp())
                    .append(":").append(snmpProfile.getSnmpPort())
                    .append(" ")
                    .append(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid())
                    .toString();
        }
        return command;
    }

    private String createTableCommand(SnmpProfileTemplate snmpProfile, NmsNeDetail neDetail, EnterpriseRepository enterpriseRepository) {

        String command = "";
        if (snmpProfile.getSnmpVersion().equals(AppConstant.SNMP_VER1)) {
            command = new StringBuilder()
                    .append("snmpwalk -v ").append(snmpProfile.getSnmpVersion())
                    .append(" -On ")
                    .append(" -c ").append(snmpProfile.getSnmpCommunity()).append(" ")
                    .append(neDetail.getNeIp())
                    .append(":").append(snmpProfile.getSnmpPort())
                    .append(" ")
                    .append(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid())
                    .toString();
        } else if (snmpProfile.getSnmpVersion().equals(AppConstant.SNMP_VER2)) {
            command = new StringBuilder()
                    .append("snmpwalk -v").append(snmpProfile.getSnmpVersion())
                    .append("c")
                    .append(" -On ")
                    .append(" -c ").append(snmpProfile.getSnmpCommunity()).append(" ")
                    .append(neDetail.getNeIp())
                    .append(":").append(snmpProfile.getSnmpPort())
                    .append(" ")
                    .append(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid())
                    .toString();
        } else if (snmpProfile.getSnmpVersion().equals(AppConstant.SNMP_VER3)) {
            command = new StringBuilder()
                    .append("snmpwalk -v").append(snmpProfile.getSnmpVersion())
                    .append(" -On ")
                    .append(" -u ").append(snmpProfile.getSnmpV3User()).append(" ")
                    .append(" -l ").append(AppNmsUtility.getSecurityString(snmpProfile.getSnmpV3Security())).append(" ")
                    .append(" -a ").append(Global.id_authentication_map.get(snmpProfile.getSnmpV3Authprotocol()).getProtocol()).append(" ")
                    .append(" -A ").append(snmpProfile.getSnmpV3Pass()).append(" ")
                    .append(" -x ").append(Global.id_privacy_map.get(snmpProfile.getSnmpV3Privacyprotocol()).getProtocol()).append(" ")
                    .append(" -X ").append(snmpProfile.getSnmpV3Privacypass()).append(" ")
                    .append(neDetail.getNeIp())
                    .append(":").append(snmpProfile.getSnmpPort())
                    .append(" ")
                    .append(enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid())
                    .toString();
        }
        return command;
    }

    public D3HierarchicalVO getHierarchicalView() {

        Global.nodeList.clear();
        int key = 0;
        HashMap<Integer, TopologyDetails> nodeMap = new HashMap<>();
        List<NmsLevel> selfNode = levelRepo.findAll();
        if (selfNode.size() == 1) {
            NmsLevel nmsObj = selfNode.get(0);
            key = nmsObj.getNmsLevelPK().getNodeId();
            List<TopologyDetails> allNodes = topologyRepo.findAll();
            for (TopologyDetails node : allNodes) {
                nodeMap.put(node.getNodeId(), node);
            }
        }
        Global.nodeList.add(key);
        return getTree(key, nodeMap);
    }

    private D3HierarchicalVO getTree(Integer key, HashMap<Integer, TopologyDetails> nodeMap) {

        TopologyDetails nodeObj = nodeMap.get(key);
        if (nodeObj != null) {
            D3HierarchicalVO VO = convertToVO(nodeObj);
            List<TopologyDetails> children = getChild(nodeObj.getNodeId(), nodeMap);
            List<D3HierarchicalVO> childrenVO = new ArrayList<>();
            for (TopologyDetails child : children) {
                D3HierarchicalVO childVO = getTree(child.getNodeId(), nodeMap);
                if (childVO != null) {
                    childVO.setName(child.getNodeName());
                    childVO.setNodeId(String.valueOf(child.getNodeId()));
                    childVO.setLinkStatus("green");
                    childVO.setNodeStatus("lightgreen");
                    childVO.setIcon("static/icon_lib/ne_icon/amcs_aspg_server.png");
                    Global.nodeList.add(child.getNodeId());
                    childrenVO.add(childVO);
                }
            }
            VO.setChildren(childrenVO);
            logger.info("CHILD IN HIERARCHY : " + VO.getChildren().toString());
            logger.info("NODE ID : " + VO.getNodeId());
            return VO;
        }
        return null;
    }

    private List<TopologyDetails> getChild(Integer parentId, HashMap<Integer, TopologyDetails> nodeMap) {

        List<TopologyDetails> children = new ArrayList<>();
        for (TopologyDetails node : nodeMap.values()) {
            if (parentId.equals(node.getParentNodeId())) {
                children.add(node);
            }
        }
        return children;
    }

    private D3HierarchicalVO convertToVO(TopologyDetails topologyDetail) {

        D3HierarchicalVO VO = new D3HierarchicalVO();
        VO.setName(topologyDetail.getNodeName());
        VO.setNodeId(String.valueOf(topologyDetail.getNodeId()));
        VO.setLinkStatus("blue");
        short nodeColor = topologyDetail.getNodeStatus();
        switch (nodeColor) {
            case AppConstant.HEALTHY:
                VO.setNodeStatus("green");
                break;
            case AppConstant.PARTIALLY_HEALTHY:
                VO.setNodeStatus("orange");
                break;
            case AppConstant.NOT_HEALTHY:
                VO.setNodeStatus("red");
                break;
            default:
                VO.setNodeStatus("grey");
                break;
        }
        VO.setIcon("static/icon_lib/ne_icon/amcs_aspg_server.png");
        return VO;
    }

    public void initializeNEType() {

        List<NmsNeTypes> neTypesList = typeRepo.findAll();
        for (NmsNeTypes nmsNeTypes : neTypesList) {
            BeanInfo.NETypeInfo neObj = new BeanInfo.NETypeInfo();
            neObj.neName = nmsNeTypes.getNeDesc();
            neObj.neType = nmsNeTypes.getNeType();
            neObj.icon = nmsNeTypes.getNeIcon();
            neObj.pollType = nmsNeTypes.getPollType();
            neObj.ipFlag = nmsNeTypes.getIpFlg();
            neObj.groupNo = nmsNeTypes.getGroupNo();
            neObj.snmpPort = nmsNeTypes.getSnmpPort();
            neObj.isSnmpDevice = nmsNeTypes.getIsSnmpDevice();
            Global.neTypeInfoHash_KeyNeName.put(neObj.neName, neObj);
            Global.neTypeInfoHash_KeyNeType.put(neObj.neType, neObj);
        }
        if (Global.neTypeInfoHash_KeyNeType.isEmpty()) {
            if (Global.DEBUG) {
                logger.info("InitializeUIService Error Global.neInfoHash.size() OR Global.neTypeToNameHash.size() is Empty !!!");
            }
        }
    }

    public void initializeNeTypeNeKeysMap() {

        List<NmsNeDetail> neDetailsList = neDetailRepo.findAll();
        for (NmsNeDetail nmsNeDetail : neDetailsList) {
            List<String> neKeyList;
            if (Global.neType_neKey_map.containsKey(nmsNeDetail.getNeType().getNeType().toString())) {
                neKeyList = Global.neType_neKey_map.get(nmsNeDetail.getNeType().getNeType().toString());
            } else {
                neKeyList = new ArrayList<>();
            }
            neKeyList.add(nmsNeDetail.getNekey());
            Global.neType_neKey_map.put(nmsNeDetail.getNeType().getNeType().toString(), neKeyList);
        }
        logger.info("NE_TYPE -> NE_KEY map : " + Global.neType_neKey_map.toString());
    }

    public void initializeDurationMap() {

        List<NmsDurationConfig> durationConfigList = nmsDurationConfigRepo.findAll();
        for (NmsDurationConfig nmsDurationConfig : durationConfigList) {
            Global.duration_map.put(nmsDurationConfig.getDurationId().toString(), nmsDurationConfig.getDurationType());
        }
        logger.info("ID -> DURATION_CONFIG map : " + Global.duration_map.toString());
    }

    public void initializeSNMPNeDetail() {

        Global.snmpNeDetailList.clear();
        List<NmsNeDetail> nmsNeDetailList = neDetailRepo.findBySnmpProfileStatus(AppConstant.SNMP_STATUS_SET);
        Global.snmpNeDetailList.addAll(nmsNeDetailList);
        logger.info("NE_DETAILS with SNMP STATUS set list: " + Global.snmpNeDetailList.toString());
    }

    public void initializeIpBasedNeDetail() {

        List<NmsNeDetail> neDetailList = neDetailRepo.findAll();
        for (NmsNeDetail nmsNeDetail : neDetailList) {
            Global.ip_nmsNeDetail_map.put(nmsNeDetail.getNeIp(), nmsNeDetail);
        }
    }

    public void initializeNeKeyBasedNeDetail() {

        List<NmsNeDetail> neDetailList = neDetailRepo.findAll();
        for (NmsNeDetail nmsNeDetail : neDetailList) {
            Global.neKey_nmsNeDetail_map.put(nmsNeDetail.getNekey(), nmsNeDetail);
        }
    }

    public void initializeAlarmSeverityEnum() {

        List<AlarmSeverityEnum> alarmSeverityEnumList = alarmSeverityEnumRepo.findAll();
        for (AlarmSeverityEnum alarmSeverityEnum : alarmSeverityEnumList) {
            Global.id_alarmSeverityMap.put(alarmSeverityEnum.getId().toString(), alarmSeverityEnum);
        }
    }

    public void initializeDeviceStatusEnum() {

        List<DeviceStatusEnum> deviceStatusEnumList = deviceStatusEnumRepo.findAll();
        for (DeviceStatusEnum deviceStatusEnum : deviceStatusEnumList) {
            if (!Global.id_deviceStatusMap.containsKey(deviceStatusEnum.getId().toString())) {
                Global.id_deviceStatusMap.put(deviceStatusEnum.getId().toString(), deviceStatusEnum);
            }

            if (!Global.description_deviceStatusMap.containsKey(deviceStatusEnum.getDescription())) {
                Global.description_deviceStatusMap.put(deviceStatusEnum.getDescription(), deviceStatusEnum);
            }
        }
    }

    public void initializeDeviceType() {

        List<NmsNeTypes> nmsNeTypesList = typeRepo.findAll();
        for (NmsNeTypes nmsNeTypes : nmsNeTypesList) {
            if (!Global.neType_NmsNeType_map.containsKey(nmsNeTypes.getNeType().toString())) {
                Global.neType_NmsNeType_map.put(nmsNeTypes.getNeType().toString(), nmsNeTypes);
            }
        }
    }

    public void initializeValidToken() {

        List<Token> tokenList = tokenRepository.findAllValidToken();
        for (Token token : tokenList) {
            if (!Global.token_user_map.containsKey(token.getToken())) {
                Global.token_user_map.put(token.getToken(), authenticationService.emsWebUserToEmsWebUserVO(token.getUser()));
            }
        }
        logger.info("TOKEN -> USER map : " + Global.token_user_map.size());
    }

    public void initializeProcessStateEnum() {

        List<ProcessStateEnum> processStateEnumList = processStateEnumRepo.findAll();
        for (ProcessStateEnum processStateEnum : processStateEnumList) {
            if (!Global.id_processStateMap.containsKey(processStateEnum.getId().toString())) {
                Global.id_processStateMap.put(processStateEnum.getId().toString(), processStateEnum);
            }
        }
    }

    public void initializeProcessStatusEnum() {

        List<ProcessStatusEnum> processStatusEnumList = processStatusEnumRepo.findAll();
        for (ProcessStatusEnum processStatusEnum : processStatusEnumList) {
            if (!Global.id_processStatusMap.containsKey(processStatusEnum.getId().toString())) {
                Global.id_processStatusMap.put(processStatusEnum.getId().toString(), processStatusEnum);
            }
        }
    }

    public void initializeLinkStatusEnum() {

        List<LinkStatusEnum> linkStatusEnumList = linkStatusEnumRepo.findAll();
        for (LinkStatusEnum linkStatusEnum : linkStatusEnumList) {
            if (!Global.id_linkStatusMap.containsKey(linkStatusEnum.getId().toString())) {
                Global.id_linkStatusMap.put(linkStatusEnum.getId().toString(), linkStatusEnum);
            }
        }
    }

    public void initializeNeKeyNodeIdIpNeKeyMap() {

        var nmsNeDetailList = neDetailRepo.findAll();
        for (NmsNeDetail nmsNeDetail : nmsNeDetailList) {
            Global.ip_ne_detail_map.put(nmsNeDetail.getNeIp(), new NmsNeDetailPojo(
                    nmsNeDetail.getNekey(),
                    nmsNeDetail.getNodeId(),
                    nmsNeDetail.getNeId(),
                    nmsNeDetail.getHardwareId(),
                    nmsNeDetail.getIsCriticalServer(),
                    nmsNeDetail.getNeDesc()
            ));
        }
        List<DeviceStatusEnum> deviceStatusEnumList = deviceStatusEnumRepo.findAll();
        for (DeviceStatusEnum deviceStatusEnum : deviceStatusEnumList) {
            if (!Global.id_deviceStatusDescriptionMap.containsKey(deviceStatusEnum.getDescription())) {
                Global.id_deviceStatusDescriptionMap.put(deviceStatusEnum.getDescription(), deviceStatusEnum);
            }
        }
        logger.info("DEVICE STATUS DESCRIPTION -> DEVICE STATUS OBJECT map : " + Global.ip_ne_detail_map.toString());
        var finalData = new HashMap<String, Object>();
        finalData.put(KafkaConstant.IP_NE_DETAIL_MAP, Global.ip_ne_detail_map);
        finalData.put(KafkaConstant.ID_DEVICE_STATUS_ENUM_MAP, Global.id_deviceStatusDescriptionMap);
        kafkaMessage.sendDBDataToEndpointClient(finalData);
    }

    public void initializeGeoMapType() {

        List<GeoMapTypeList> geoMapTypeLists = geoMapTypeListRepo.findAll();
        for (GeoMapTypeList geoMapTypeList : geoMapTypeLists) {
            if (!Global.id_geomapTypeMap.containsKey(geoMapTypeList.getId().toString())) {
                Global.id_geomapTypeMap.put(geoMapTypeList.getId().toString(), geoMapTypeList);
            }
        }
    }

    public void createSnmpJSONRouter() throws IOException {

        Map<String, List<Short>> profileIdMap = new HashMap<>();
        List<NmsNeSnmpConfig> snmpConfigList = snmpConfigRepo.findAll();
        for (NmsNeSnmpConfig lst : snmpConfigList) {
            String neKey = lst.getNmsNeSnmpConfigPK().getNekey();
            if (neKey.contains(String.valueOf(AppConstant.ROUTER))) {
                List<Short> profileList;
                if (profileIdMap.containsKey(lst.getNmsNeSnmpConfigPK().getNekey())) {
                    profileList = profileIdMap.get(lst.getNmsNeSnmpConfigPK().getNekey());
                } else {
                    profileList = new ArrayList<>();
                }
                profileList.add(lst.getNmsNeSnmpConfigPK().getProfileId());
                profileIdMap.put(lst.getNmsNeSnmpConfigPK().getNekey(), profileList);
            }
        }
        if (!profileIdMap.isEmpty()) {
            List<SnmpCollectorModel> snmpCollectorModelList = new ArrayList<>();
            for (Map.Entry<String, List<Short>> entry : profileIdMap.entrySet()) {
                String neKey = entry.getKey();
                Optional<NmsNeDetail> neDetail = neDetailRepo.findById(neKey);
                List<EnterpriseParamTemplate> enterpriseParamTemplateList = enterpriseParamTemplateRepo.findByenterpriseParamTemplatePKNekey(neKey);
                List<EnterpriseRepository> enterpriseRepositories = new ArrayList<>();
                List<String> templateNameList = new ArrayList<>();
                for (EnterpriseParamTemplate enterpriseParamTemplate : enterpriseParamTemplateList) {
                    if (!templateNameList.contains(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName())) {
                        templateNameList.add(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName());
                    }
                }
                for (String templateName : templateNameList) {
                    List<EnterpriseRepository> enterpriseRepositoryList = enterpriseRepo.findByenterpriseRepositoryPKTemplateName(templateName);
                    enterpriseRepositories.addAll(enterpriseRepositoryList);
                }
                if (neDetail.isPresent()) {
                    List<Short> profileIds = entry.getValue();
                    for (Short profileId : profileIds) {
                        Optional<SnmpProfileTemplate> snmpProfile = snmpProfileTemplateRepo.findById(profileId);
                        if (snmpProfile.isPresent()) {
                            for (EnterpriseRepository enterpriseRepository : enterpriseRepositories) {
                                SnmpCollectorModel snmpCollectorModel = new SnmpCollectorModel();
                                snmpCollectorModel.setSnmpVersion(snmpProfile.get().getSnmpVersion().toString());
                                snmpCollectorModel.setSnmpPort(snmpProfile.get().getSnmpPort().toString());
                                snmpCollectorModel.setSnmpRetries(snmpProfile.get().getSnmpRetries().toString());
                                snmpCollectorModel.setSnmpTimeout(snmpProfile.get().getSnmpTimeout().toString());
                                snmpCollectorModel.setSnmpCommunity(snmpProfile.get().getSnmpCommunity());
                                snmpCollectorModel.setSnmpV3User(snmpProfile.get().getSnmpV3User());
                                snmpCollectorModel.setSnmpV3Pass(snmpProfile.get().getSnmpV3Pass());
                                snmpCollectorModel.setSnmpV3PrivacyPass(snmpProfile.get().getSnmpV3Privacypass());
                                snmpCollectorModel.setSnmpV3AuthProtocol(Global.id_authentication_map.get(snmpProfile.get().getSnmpV3Authprotocol()) != null ?
                                        Global.id_authentication_map.get(snmpProfile.get().getSnmpV3Authprotocol()).getProtocol() : null);
                                snmpCollectorModel.setSnmpV3PrivacyProtocol(Global.id_privacy_map.get(snmpProfile.get().getSnmpV3Privacyprotocol()) != null ?
                                        Global.id_privacy_map.get(snmpProfile.get().getSnmpV3Privacyprotocol()).getProtocol() : null);
                                snmpCollectorModel.setSnmpV3Security(AppNmsUtility.getSecurityString(snmpProfile.get().getSnmpV3Security()));
                                snmpCollectorModel.setContextName(snmpProfile.get().getContextName());
                                snmpCollectorModel.setProfileName(snmpProfile.get().getProfileName());
                                snmpCollectorModel.setNeIp(neDetail.get().getNeIp());
                                snmpCollectorModel.setNeKey(neDetail.get().getNekey());
                                snmpCollectorModel.setTrapOid((enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid()));
                                snmpCollectorModel.setParamName(enterpriseRepository.getParamName());
                                snmpCollectorModel.setTemplateName(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName());
                                snmpCollectorModel.setMibDataType(enterpriseRepository.getMibDataType());
                                if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_LEAF)) {
                                    snmpCollectorModel.setIsWalk("false");
                                } else if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_TABLE)) {
                                    snmpCollectorModel.setIsWalk("true");
                                    if(enterpriseRepository.getTemplateTableData() != null) {
                                        snmpCollectorModel.setCustomParameter("true");
                                        Map<String, String> templateMap = new HashMap<>();
                                        List<TemplateTableDataModel> templateTableDataModelList = objectMapper.readValue(enterpriseRepository.getTemplateTableData().traverse(), new TypeReference<>() {
                                        });
                                        for (TemplateTableDataModel templateTableDataModel : templateTableDataModelList) {
                                            templateMap.put(templateTableDataModel.getParameterId(), templateTableDataModel.getParameterName());
                                        }
                                        snmpCollectorModel.setTemplateTableData(templateMap);
                                    } else {
                                        snmpCollectorModel.setCustomParameter("false");
                                    }
                                }
                                snmpCollectorModelList.add(snmpCollectorModel);
                            }
                        }
                    }
                }
            }
            logger.info("ROUTER JSON : " + snmpCollectorModelList);
            kafkaMessage.sendRouterJSONToNodeJs(snmpCollectorModelList);
        }
    }

    public void createSnmpJSONSwitch() throws IOException {

        Map<String, List<Short>> profileIdMap = new HashMap<>();
        List<NmsNeSnmpConfig> snmpConfigList = snmpConfigRepo.findAll();
        for (NmsNeSnmpConfig lst : snmpConfigList) {
            String neKey = lst.getNmsNeSnmpConfigPK().getNekey();
            if (neKey.contains(String.valueOf(AppConstant.SWITCH))) {
                List<Short> profileList;
                if (profileIdMap.containsKey(lst.getNmsNeSnmpConfigPK().getNekey())) {
                    profileList = profileIdMap.get(lst.getNmsNeSnmpConfigPK().getNekey());
                } else {
                    profileList = new ArrayList<>();
                }
                profileList.add(lst.getNmsNeSnmpConfigPK().getProfileId());
                profileIdMap.put(lst.getNmsNeSnmpConfigPK().getNekey(), profileList);
            }
        }
        if (!profileIdMap.isEmpty()) {
            List<SnmpCollectorModel> snmpCollectorModelList = new ArrayList<>();
            for (Map.Entry<String, List<Short>> entry : profileIdMap.entrySet()) {
                String neKey = entry.getKey();
                Optional<NmsNeDetail> neDetail = neDetailRepo.findById(neKey);
                List<EnterpriseParamTemplate> enterpriseParamTemplateList = enterpriseParamTemplateRepo.findByenterpriseParamTemplatePKNekey(neKey);
                List<EnterpriseRepository> enterpriseRepositories = new ArrayList<>();
                List<String> templateNameList = new ArrayList<>();
                for (EnterpriseParamTemplate enterpriseParamTemplate : enterpriseParamTemplateList) {
                    if (!templateNameList.contains(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName())) {
                        templateNameList.add(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName());
                    }
                }
                for (String templateName : templateNameList) {
                    List<EnterpriseRepository> enterpriseRepositoryList = enterpriseRepo.findByenterpriseRepositoryPKTemplateName(templateName);
                    enterpriseRepositories.addAll(enterpriseRepositoryList);
                }
                if (neDetail.isPresent()) {
                    List<Short> profileIds = entry.getValue();
                    for (Short profileId : profileIds) {
                        Optional<SnmpProfileTemplate> snmpProfile = snmpProfileTemplateRepo.findById(profileId);
                        if (snmpProfile.isPresent()) {
                            for (EnterpriseRepository enterpriseRepository : enterpriseRepositories) {
                                SnmpCollectorModel snmpCollectorModel = new SnmpCollectorModel();
                                snmpCollectorModel.setSnmpVersion(snmpProfile.get().getSnmpVersion().toString());
                                snmpCollectorModel.setSnmpPort(snmpProfile.get().getSnmpPort().toString());
                                snmpCollectorModel.setSnmpRetries(snmpProfile.get().getSnmpRetries().toString());
                                snmpCollectorModel.setSnmpTimeout(snmpProfile.get().getSnmpTimeout().toString());
                                snmpCollectorModel.setSnmpCommunity(snmpProfile.get().getSnmpCommunity());
                                snmpCollectorModel.setSnmpV3User(snmpProfile.get().getSnmpV3User());
                                snmpCollectorModel.setSnmpV3Pass(snmpProfile.get().getSnmpV3Pass());
                                snmpCollectorModel.setSnmpV3PrivacyPass(snmpProfile.get().getSnmpV3Privacypass());
                                snmpCollectorModel.setSnmpV3AuthProtocol(Global.id_authentication_map.get(snmpProfile.get().getSnmpV3Authprotocol()) != null ?
                                        Global.id_authentication_map.get(snmpProfile.get().getSnmpV3Authprotocol()).getProtocol() : null);
                                snmpCollectorModel.setSnmpV3PrivacyProtocol(Global.id_privacy_map.get(snmpProfile.get().getSnmpV3Privacyprotocol()) != null ?
                                        Global.id_privacy_map.get(snmpProfile.get().getSnmpV3Privacyprotocol()).getProtocol() : null);snmpCollectorModel.setSnmpV3Security(AppNmsUtility.getSecurityString(snmpProfile.get().getSnmpV3Security()));
                                snmpCollectorModel.setContextName(snmpProfile.get().getContextName());
                                snmpCollectorModel.setProfileName(snmpProfile.get().getProfileName());
                                snmpCollectorModel.setNeIp(neDetail.get().getNeIp());
                                snmpCollectorModel.setNeKey(neDetail.get().getNekey());
                                snmpCollectorModel.setTrapOid((enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid()));
                                snmpCollectorModel.setParamName(enterpriseRepository.getParamName());
                                snmpCollectorModel.setTemplateName(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName());
                                snmpCollectorModel.setMibDataType(enterpriseRepository.getMibDataType());
                                if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_LEAF)) {
                                    snmpCollectorModel.setIsWalk("false");
                                } else if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_TABLE)) {
                                    snmpCollectorModel.setIsWalk("true");
                                    if(enterpriseRepository.getTemplateTableData() != null) {
                                        snmpCollectorModel.setCustomParameter("true");
                                        Map<String, String> templateMap = new HashMap<>();
                                        List<TemplateTableDataModel> templateTableDataModelList = objectMapper.readValue(enterpriseRepository.getTemplateTableData().traverse(), new TypeReference<>() {
                                        });
                                        for (TemplateTableDataModel templateTableDataModel : templateTableDataModelList) {
                                            templateMap.put(templateTableDataModel.getParameterId(), templateTableDataModel.getParameterName());
                                        }
                                        snmpCollectorModel.setTemplateTableData(templateMap);
                                    } else {
                                        snmpCollectorModel.setCustomParameter("false");
                                    }
                                }
                                snmpCollectorModelList.add(snmpCollectorModel);
                            }
                        }
                    }
                }
            }
            logger.info("SWITCH JSON : " + snmpCollectorModelList);
            kafkaMessage.sendSwitchJSONToNodeJs(snmpCollectorModelList);
        }
    }


    public void createSnmpJSONRadio() throws IOException {

        Map<String, List<Short>> profileIdMap = new HashMap<>();
        List<NmsNeSnmpConfig> snmpConfigList = snmpConfigRepo.findAll();
        for (NmsNeSnmpConfig lst : snmpConfigList) {
            String neKey = lst.getNmsNeSnmpConfigPK().getNekey();
            String neKeys[]=neKey.split("_");
            if (neKeys[2].contains(String.valueOf(AppConstant.RADIO))) {
                List<Short> profileList;
                if (profileIdMap.containsKey(lst.getNmsNeSnmpConfigPK().getNekey())) {
                    profileList = profileIdMap.get(lst.getNmsNeSnmpConfigPK().getNekey());
                } else {
                    profileList = new ArrayList<>();
                }
                profileList.add(lst.getNmsNeSnmpConfigPK().getProfileId());
                profileIdMap.put(lst.getNmsNeSnmpConfigPK().getNekey(), profileList);
            }
        }
        if (!profileIdMap.isEmpty()) {
            List<SnmpCollectorModel> snmpCollectorModelList = new ArrayList<>();
            for (Map.Entry<String, List<Short>> entry : profileIdMap.entrySet()) {
                String neKey = entry.getKey();
                Optional<NmsNeDetail> neDetail = neDetailRepo.findById(neKey);
                List<EnterpriseParamTemplate> enterpriseParamTemplateList = enterpriseParamTemplateRepo.findByenterpriseParamTemplatePKNekey(neKey);
                List<EnterpriseRepository> enterpriseRepositories = new ArrayList<>();
                List<String> templateNameList = new ArrayList<>();
                for (EnterpriseParamTemplate enterpriseParamTemplate : enterpriseParamTemplateList) {
                    if (!templateNameList.contains(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName())) {
                        templateNameList.add(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName());
                    }
                }
                for (String templateName : templateNameList) {
                    List<EnterpriseRepository> enterpriseRepositoryList = enterpriseRepo.findByenterpriseRepositoryPKTemplateName(templateName);
                    enterpriseRepositories.addAll(enterpriseRepositoryList);
                }
                if (neDetail.isPresent()) {
                    List<Short> profileIds = entry.getValue();
                    for (Short profileId : profileIds) {
                        Optional<SnmpProfileTemplate> snmpProfile = snmpProfileTemplateRepo.findById(profileId);
                        if (snmpProfile.isPresent()) {
                            for (EnterpriseRepository enterpriseRepository : enterpriseRepositories) {
                                SnmpCollectorModel snmpCollectorModel = new SnmpCollectorModel();
                                snmpCollectorModel.setSnmpVersion(snmpProfile.get().getSnmpVersion().toString());
                                snmpCollectorModel.setSnmpPort(snmpProfile.get().getSnmpPort().toString());
                                snmpCollectorModel.setSnmpRetries(snmpProfile.get().getSnmpRetries().toString());
                                snmpCollectorModel.setSnmpTimeout(snmpProfile.get().getSnmpTimeout().toString());
                                snmpCollectorModel.setSnmpCommunity(snmpProfile.get().getSnmpCommunity());
                                snmpCollectorModel.setSnmpV3User(snmpProfile.get().getSnmpV3User());
                                snmpCollectorModel.setSnmpV3Pass(snmpProfile.get().getSnmpV3Pass());
                                snmpCollectorModel.setSnmpV3PrivacyPass(snmpProfile.get().getSnmpV3Privacypass());
                                snmpCollectorModel.setSnmpV3AuthProtocol(Global.id_authentication_map.get(snmpProfile.get().getSnmpV3Authprotocol()) != null ?
                                        Global.id_authentication_map.get(snmpProfile.get().getSnmpV3Authprotocol()).getProtocol() : null);
                                snmpCollectorModel.setSnmpV3PrivacyProtocol(Global.id_privacy_map.get(snmpProfile.get().getSnmpV3Privacyprotocol()) != null ?
                                        Global.id_privacy_map.get(snmpProfile.get().getSnmpV3Privacyprotocol()).getProtocol() : null);
                                snmpCollectorModel.setSnmpV3Security(AppNmsUtility.getSecurityString(snmpProfile.get().getSnmpV3Security()));
                                snmpCollectorModel.setContextName(snmpProfile.get().getContextName());
                                snmpCollectorModel.setProfileName(snmpProfile.get().getProfileName());
                                snmpCollectorModel.setNeIp(neDetail.get().getNeIp());
                                snmpCollectorModel.setNeKey(neDetail.get().getNekey());
                                snmpCollectorModel.setTrapOid((enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid()));
                                snmpCollectorModel.setParamName(enterpriseRepository.getParamName());
                                snmpCollectorModel.setTemplateName(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName());
                                snmpCollectorModel.setMibDataType(enterpriseRepository.getMibDataType());
                                if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_LEAF)) {
                                    snmpCollectorModel.setIsWalk("false");
                                } else if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_TABLE)) {
                                    snmpCollectorModel.setIsWalk("true");
                                    if(enterpriseRepository.getTemplateTableData() != null) {
                                        snmpCollectorModel.setCustomParameter("true");
                                        Map<String, String> templateMap = new HashMap<>();
                                        List<TemplateTableDataModel> templateTableDataModelList = objectMapper.readValue(enterpriseRepository.getTemplateTableData().traverse(), new TypeReference<>() {
                                        });
                                        for (TemplateTableDataModel templateTableDataModel : templateTableDataModelList) {
                                            templateMap.put(templateTableDataModel.getParameterId(), templateTableDataModel.getParameterName());
                                        }
                                        snmpCollectorModel.setTemplateTableData(templateMap);
                                    } else {
                                        snmpCollectorModel.setCustomParameter("false");
                                    }
                                }
                                snmpCollectorModelList.add(snmpCollectorModel);
                            }
                        }
                    }
                }
            }
            logger.info("RADIO JSON : " + snmpCollectorModelList);
            kafkaMessage.sendRadioJSONToNodeJs(snmpCollectorModelList);
        }
    }

    public void createSnmpJSONUps() throws IOException {

        Map<String, List<Short>> profileIdMap = new HashMap<>();
        List<NmsNeSnmpConfig> snmpConfigList = snmpConfigRepo.findAll();
        for (NmsNeSnmpConfig lst : snmpConfigList) {
            String neKey = lst.getNmsNeSnmpConfigPK().getNekey();
            if (neKey.contains(String.valueOf(AppConstant.UPS))) {
                List<Short> profileList;
                if (profileIdMap.containsKey(lst.getNmsNeSnmpConfigPK().getNekey())) {
                    profileList = profileIdMap.get(lst.getNmsNeSnmpConfigPK().getNekey());
                } else {
                    profileList = new ArrayList<>();
                }
                profileList.add(lst.getNmsNeSnmpConfigPK().getProfileId());
                profileIdMap.put(lst.getNmsNeSnmpConfigPK().getNekey(), profileList);
            }
        }
        if (!profileIdMap.isEmpty()) {
            List<SnmpCollectorModel> snmpCollectorModelList = new ArrayList<>();
            for (Map.Entry<String, List<Short>> entry : profileIdMap.entrySet()) {
                String neKey = entry.getKey();
                Optional<NmsNeDetail> neDetail = neDetailRepo.findById(neKey);
                List<EnterpriseParamTemplate> enterpriseParamTemplateList = enterpriseParamTemplateRepo.findByenterpriseParamTemplatePKNekey(neKey);
                List<EnterpriseRepository> enterpriseRepositories = new ArrayList<>();
                List<String> templateNameList = new ArrayList<>();
                for (EnterpriseParamTemplate enterpriseParamTemplate : enterpriseParamTemplateList) {
                    if (!templateNameList.contains(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName())) {
                        templateNameList.add(enterpriseParamTemplate.getEnterpriseParamTemplatePK().getTemplateName());
                    }
                }
                for (String templateName : templateNameList) {
                    List<EnterpriseRepository> enterpriseRepositoryList = enterpriseRepo.findByenterpriseRepositoryPKTemplateName(templateName);
                    enterpriseRepositories.addAll(enterpriseRepositoryList);
                }
                if (neDetail.isPresent()) {
                    List<Short> profileIds = entry.getValue();
                    for (Short profileId : profileIds) {
                        Optional<SnmpProfileTemplate> snmpProfile = snmpProfileTemplateRepo.findById(profileId);
                        if (snmpProfile.isPresent()) {
                            for (EnterpriseRepository enterpriseRepository : enterpriseRepositories) {
                                SnmpCollectorModel snmpCollectorModel = new SnmpCollectorModel();
                                snmpCollectorModel.setSnmpVersion(snmpProfile.get().getSnmpVersion().toString());
                                snmpCollectorModel.setSnmpPort(snmpProfile.get().getSnmpPort().toString());
                                snmpCollectorModel.setSnmpRetries(snmpProfile.get().getSnmpRetries().toString());
                                snmpCollectorModel.setSnmpTimeout(snmpProfile.get().getSnmpTimeout().toString());
                                snmpCollectorModel.setSnmpCommunity(snmpProfile.get().getSnmpCommunity());
                                snmpCollectorModel.setSnmpV3User(snmpProfile.get().getSnmpV3User());
                                snmpCollectorModel.setSnmpV3Pass(snmpProfile.get().getSnmpV3Pass());
                                snmpCollectorModel.setSnmpV3PrivacyPass(snmpProfile.get().getSnmpV3Privacypass());
                                snmpCollectorModel.setSnmpV3AuthProtocol(Global.id_authentication_map.get(snmpProfile.get().getSnmpV3Authprotocol()) != null ?
                                        Global.id_authentication_map.get(snmpProfile.get().getSnmpV3Authprotocol()).getProtocol() : null);
                                snmpCollectorModel.setSnmpV3PrivacyProtocol(Global.id_privacy_map.get(snmpProfile.get().getSnmpV3Privacyprotocol()) != null ?
                                        Global.id_privacy_map.get(snmpProfile.get().getSnmpV3Privacyprotocol()).getProtocol() : null);
                                snmpCollectorModel.setSnmpV3Security(AppNmsUtility.getSecurityString(snmpProfile.get().getSnmpV3Security()));
                                snmpCollectorModel.setContextName(snmpProfile.get().getContextName());
                                snmpCollectorModel.setProfileName(snmpProfile.get().getProfileName());
                                snmpCollectorModel.setNeIp(neDetail.get().getNeIp());
                                snmpCollectorModel.setNeKey(neDetail.get().getNekey());
                                snmpCollectorModel.setTrapOid((enterpriseRepository.getEnterpriseRepositoryPK().getTrapOid()));
                                snmpCollectorModel.setParamName(enterpriseRepository.getParamName());
                                snmpCollectorModel.setTemplateName(enterpriseRepository.getEnterpriseRepositoryPK().getTemplateName());
                                snmpCollectorModel.setMibDataType(enterpriseRepository.getMibDataType());
                                if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_LEAF)) {
                                    snmpCollectorModel.setIsWalk("false");
                                } else if (enterpriseRepository.getMibDataType().equals(AppConstant.MIB_DATA_TYPE_TABLE)) {
                                    snmpCollectorModel.setIsWalk("true");
                                    if(enterpriseRepository.getTemplateTableData() != null) {
                                        snmpCollectorModel.setCustomParameter("true");
                                        Map<String, String> templateMap = new HashMap<>();
                                        List<TemplateTableDataModel> templateTableDataModelList = objectMapper.readValue(enterpriseRepository.getTemplateTableData().traverse(), new TypeReference<>() {
                                        });
                                        for (TemplateTableDataModel templateTableDataModel : templateTableDataModelList) {
                                            templateMap.put(templateTableDataModel.getParameterId(), templateTableDataModel.getParameterName());
                                        }
                                        snmpCollectorModel.setTemplateTableData(templateMap);
                                    } else {
                                        snmpCollectorModel.setCustomParameter("false");
                                    }
                                }
                                snmpCollectorModelList.add(snmpCollectorModel);
                            }
                        }
                    }
                }
            }
            logger.info("UPS JSON : " + snmpCollectorModelList);
            kafkaMessage.sendUpsJSONToNodeJs(snmpCollectorModelList);
        }
    }

    public void getAuthenticationProtocolList(){

        List<AuthenticationProtocolEnum> authenticationProtocolEnumList = authenticationProtocolEnumRepo.findAll();
        for(AuthenticationProtocolEnum authenticationProtocolEnum : authenticationProtocolEnumList) {
            Global.id_authentication_map.put(String.valueOf(authenticationProtocolEnum.getId()), authenticationProtocolEnum);
        }
    }

    public void getPrivacyProtocolList(){

        List<PrivacyProtocolEnum> privacyProtocolEnumList = privacyProtocolEnumRepo.findAll();
        for(PrivacyProtocolEnum privacyProtocolEnum : privacyProtocolEnumList) {
            Global.id_privacy_map.put(String.valueOf(privacyProtocolEnum.getId()), privacyProtocolEnum);
        }
    }

    public void getNodeDetail(){
        List<TopologyDetails> topologyDetailsList = topologyRepo.findAll();
        for(TopologyDetails topologyDetails : topologyDetailsList) {
            Global.nodeId_detail_map.put(topologyDetails.getNodeId(), topologyDetails);
        }
    }
}
