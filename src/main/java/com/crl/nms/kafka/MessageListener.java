package com.crl.nms.kafka;

import com.crl.nms.connection.WebSocketUtility;
import com.crl.nms.databases.NmsNeDetail;
import com.crl.nms.global.Global;
import com.crl.nms.model.AddDeviceModel;
import com.crl.nms.services.AppNmsUtilityService;
import com.crl.nms.utility.AppConstant;
import com.crl.nms.utility.KafkaConstant;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author Sneha Prajapati
 *
 */
@Configuration
public class MessageListener {

    private static final Logger logger = LoggerFactory.getLogger(MessageListener.class);

    @Autowired
    AppNmsUtilityService appNmsUtilityService;

    @Autowired
    WebSocketUtility webSocketUtility;

    ObjectMapper objectMapper=new ObjectMapper();

    ExecutorService executorService = Executors.newCachedThreadPool();

    public static String getDynamicGroupId(String name) {

        String groupId = name + "_" + System.currentTimeMillis();
        System.out.println("Assigned Kafka groupId: " + groupId);
        return groupId;
    }

    @KafkaListener(topics = {KafkaConstant.NODE_GET_SNMP_INFO_BACKEND,
            KafkaConstant.BACKEND_MIB_TEMPLATE_LINKED_DATABASE,
            KafkaConstant.BACKEND_MIB_DE_LINKED_DATABASE,
            KafkaConstant.BACKEND_SNMP_DE_LINKED,
            KafkaConstant.AUTO_DISCOVERY_COMPLETED_BACKEND,
            KafkaConstant.BACKEND_MIB_EDITED_DATABASE},
            groupId = "#{T(com.crl.nms.kafka.MessageListener).getDynamicGroupId(\"snmpCommand\")}",
            containerFactory = "kafkaListenerContainerFactory")
    public void listenGroupFunction(String message) throws IOException {

        appNmsUtilityService.createSnmpCommandsSwitch();
        appNmsUtilityService.createSnmpCommandsRouter();
        appNmsUtilityService.createSnmpCommandsUps();
        appNmsUtilityService.createSnmpJSONSwitch();
        appNmsUtilityService.createSnmpJSONRouter();
        appNmsUtilityService.createSnmpJSONUps();
        appNmsUtilityService.createSnmpJSONRadio();
        logger.info("Received Message get SNMP info message: {}", message);

    }

    @KafkaListener(topics = {KafkaConstant.BACKEND_ADD_DEVICE_DATABASE,
            KafkaConstant.BACKEND_DELETE_DEVICE_DATABASE,
            KafkaConstant.BACKEND_EDIT_DEVICE_DATABASE,
            KafkaConstant.BACKEND_ADD_PROCESS_NE_DETAIL,
            KafkaConstant.BACKEND_EDIT_PROCESS_NE_DETAIL,
            KafkaConstant.BACKEND_DELETE_PROCESS_NE_DETAIL,
            KafkaConstant.BACKEND_SUBMIT_LINK_BULK_SNMP_PROFILE,
            KafkaConstant.BACKEND_PUBLISH_AUTO_DISCOVERY},
            groupId = "#{T(com.crl.nms.kafka.MessageListener).getDynamicGroupId(\"systemAndProcessInfo\")}",
            containerFactory = "kafkaListenerContainerFactory")
    public void listenDeviceCRUDInfo(String message, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) throws IOException {

        logger.info("Device CRUD : {}", message);
        AddDeviceModel addDevice = objectMapper.readValue(message,AddDeviceModel.class);
        if (KafkaConstant.BACKEND_ADD_DEVICE_DATABASE.equals(topic)) {
            logger.info("ADD_DEVICE detected. Adding ip to pool...!!");
            if(Short.parseShort(addDevice.getDeviceType()) == AppConstant.WORKSTATION || Short.parseShort(addDevice.getDeviceType()) == AppConstant.SERVER){
                executorService.submit(() -> webSocketUtility.connectToWebSocketServer(addDevice.getDeviceIP()));
            }
        }
        if (KafkaConstant.BACKEND_EDIT_DEVICE_DATABASE.equals(topic)) {
            logger.info("EDIT_DEVICE detected. Adding ip to pool...!!");
            if(Short.parseShort(addDevice.getDeviceType()) == AppConstant.WORKSTATION || Short.parseShort(addDevice.getDeviceType()) == AppConstant.SERVER){
                NmsNeDetail nmsNeDetail = Global.neKey_nmsNeDetail_map.get(addDevice.getNeKey());
                Global.webSocketStatusModelMap_Disconnected.remove(nmsNeDetail.getNeIp());
                Global.webSocketStatusModelMap_Connected.remove(nmsNeDetail.getNeIp());
                executorService.submit(() -> webSocketUtility.connectToWebSocketServer(addDevice.getDeviceIP()));
            }
        }
        if (KafkaConstant.BACKEND_DELETE_DEVICE_DATABASE.equals(topic)) {
            logger.info("DELETE_DEVICE detected. Executing delete logic...!!");
            if(Short.parseShort(addDevice.getDeviceType()) == AppConstant.WORKSTATION || Short.parseShort(addDevice.getDeviceType()) == AppConstant.SERVER){
                Global.webSocketStatusModelMap_Disconnected.remove(addDevice.getDeviceIP());
                Global.webSocketStatusModelMap_Connected.remove(addDevice.getDeviceIP());
            }
        }
        appNmsUtilityService.getNEDetailsList();
        appNmsUtilityService.initializeNeTypeNeKeysMap();
        appNmsUtilityService.initializeSNMPNeDetail();
        appNmsUtilityService.initializeIpBasedNeDetail();
        appNmsUtilityService.initializeNeKeyBasedNeDetail();
        appNmsUtilityService.initializeNeKeyNodeIdIpNeKeyMap();
        appNmsUtilityService.createSnmpCommandsSwitch();
        appNmsUtilityService.createSnmpCommandsRouter();
        appNmsUtilityService.createSnmpCommandsUps();
        appNmsUtilityService.createSnmpJSONSwitch();
        appNmsUtilityService.createSnmpJSONRouter();
        appNmsUtilityService.createSnmpJSONUps();
        appNmsUtilityService.createSnmpJSONRadio();
    }

    @KafkaListener(topics = KafkaConstant.NODE_GET_DB_DATA_MAPS_BACKEND,
            groupId = "#{T(com.crl.nms.kafka.MessageListener).getDynamicGroupId(\"dbEndPointMapInfo\")}",
            containerFactory = "kafkaListenerContainerFactory")
    public void sendDBDataToEndpointClient(String message) {

        appNmsUtilityService.initializeNeKeyNodeIdIpNeKeyMap();
        logger.info("Send IP and NeKey map : {}", message);

    }
}
