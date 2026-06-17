package com.crl.nms.services;

import com.crl.nms.model.*;
import com.crl.nms.utility.KafkaConstant;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.io.IOException;

/**
 *
 * @author Sneha Prajapati
 */

@Service
public class KafkaMessage {

    @Autowired
    KafkaTemplate<String, String> kafkaJSONStringMessageSender;
    ObjectMapper obj = new ObjectMapper();

    public void sendMsgToKafkaAddDevice(AddDeviceModel message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_ADD_DEVICE_DATABASE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToNeHealthSubmitAddNEwithSNMPProfile(AddDeviceModel message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_SUBMIT_ADD_NE_WITH_SNMP_PROFILE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToNeHealthSubmitAddNEwithBulkSNMPProfile(AddDeviceModel message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_SUBMIT_ADD_NE_WITH_BULK_SNMP_PROFILE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToNeHealthSubmitlinkBulkSnmpProfile(AddLink message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_SUBMIT_LINK_BULK_SNMP_PROFILE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToKafkaDeleteDevice(AddDeviceModel message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_DELETE_DEVICE_DATABASE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToKafkaDeleteDeviceToAll(AddDeviceModel message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_DELETE_DEVICE_ALL, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToKafkaEditDevice(AddDeviceModel message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_EDIT_DEVICE_DATABASE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToNeHealthSubmitEditNEwithSNMPProfile(AddDeviceModel message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.SUBMIT_EDIT_NE_WITH_SNMP_PROFILE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToNeHealthSubmitAlarmConfiguration(AlarmConfiguration message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.SUBMIT_ALARM_CONFIGURATION, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToNeHealthSubmitCriticalServerAlarms(Alarms message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.SUBMIT_CRITICAL_SERVER_ALARMS, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToNeHealthClearCriticalServer() {

        try {
            String addNeMsg = obj.writeValueAsString("DELETED THE CRITICAL SERVER");
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.CLEAR_CRITICAL_SERVER, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToNeHealthSubmitDeviceLink(AddProcess message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.SUBMIT_DEVICE_LINK, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToNeHealthSendRemoteShutdown(RemoteShutdown message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.SEND_REMOTE_SHUTDOWN, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToKafkaAddProcess(Object message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_ADD_PROCESS_NE_DETAIL, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToKafkaEditProcess(Object message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_EDIT_PROCESS_NE_DETAIL, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToKafkaDeleteProcess(Object message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_DELETE_PROCESS_NE_DETAIL, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendRouterMsgToNodeJs(Object message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_ROUTER_INFO_NODE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendRouterJSONToNodeJs(Object message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_ROUTER_INFO_JSON_NODE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendSwitchJSONToNodeJs(Object message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_SWITCH_INFO_JSON_NODE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendRadioJSONToNodeJs(Object message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_RADIO_INFO_JSON_NODE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendUpsJSONToNodeJs(Object message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_UPS_INFO_JSON_NODE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendSwitchMsgToNodeJs(Object message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_SWITCH_INFO_NODE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendUpsMsgToNodeJs(Object message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_UPS_INFO_NODE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }


    public void sendDBDataToEndpointClient(Object message) {

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_SET_DB_DATA_MAPS_NODE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToNeDetailSubmitCPUConfig(Object message){

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_SET_THRESHOLD_NE_DETAIL, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToNeDetailSubmitRAMConfig(Object message){

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_SET_THRESHOLD_NE_DETAIL, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToNeDetailSubmitHDDConfig(Object message){

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_SET_THRESHOLD_NE_DETAIL, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToBackendForLinkAddition(Object message){

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_MIB_TEMPLATE_LINKED_DATABASE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToBackendForDeLinkMIB(Object message){

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_MIB_DE_LINKED_DATABASE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToBackendForDeLinkSNMP(Object message){

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_SNMP_DE_LINKED, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToAutoDiscovery(Object message){

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.START_AUTO_DISCOVERY, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgForBackup(Object message){

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.CREATE_BACKUP, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendAlarmClassificationEditedMsg(Object message){

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.ALARM_CLASSIFICATION_EDIT_INFO, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToBackendForMIBEdited(Object message){

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_MIB_EDITED_DATABASE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public void sendMsgToKafkaForNeConnectivity(Object message){

        try {
            String addNeMsg = obj.writeValueAsString(message);
            System.out.println(addNeMsg);
            kafkaJSONStringMessageSender.send(KafkaConstant.BACKEND_LINK_CONNECTIVITY_DATABASE, addNeMsg);
        } catch (IOException ex) {
            System.out.println(ex.getMessage());
        }
    }
}