package com.crl.nms.services;

import com.crl.nms.connection.WebSocketClient;
import com.crl.nms.databases.NmsNeDetail;
import com.crl.nms.global.Global;
import com.crl.nms.model.EndPointCommandModel;
import com.crl.nms.model.SendCommandToEndpointModel;
import com.crl.nms.repository.NmsNeDetailRepo;
import com.crl.nms.utility.EndPointConstant;
import jakarta.transaction.Transactional;
import jakarta.websocket.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

/**
 *
 * @author Sneha Prajapati
 */
@Service
@Transactional
public class EndPointService {

    @Autowired
    NmsNeDetailRepo neDetailRepo;

    @Autowired
    WebSocketClient webSocketClient;

    private static final Logger logger = LoggerFactory.getLogger(EndPointService.class);

    public void sendCommandToWebSocket(EndPointCommandModel message){

        Optional<NmsNeDetail> neDetail = neDetailRepo.findById(message.getNeKey());
        if(neDetail.isPresent()){
            if(Global.webSocketStatusModelMap_Connected.containsKey(neDetail.get().getNeIp())) {
                Session session = Global.webSocketStatusModelMap_Connected.get(neDetail.get().getNeIp());
                SendCommandToEndpointModel sendCommandToEndpointModel;
                switch (message.getCommand()){
                    case EndPointConstant.START_PROCESS_INFO_SERVICE:
                        sendCommandToEndpointModel = new SendCommandToEndpointModel(neDetail.get().getNeIp(), EndPointConstant.START_PROCESS_INFO_SERVICE);
                        break;
                    case EndPointConstant.STOP_PROCESS_INFO_SERVICE:
                        sendCommandToEndpointModel = new SendCommandToEndpointModel(neDetail.get().getNeIp(), EndPointConstant.STOP_PROCESS_INFO_SERVICE);
                        break;
                    case EndPointConstant.START_SYSTEM_INFO_SERVICE:
                        sendCommandToEndpointModel = new SendCommandToEndpointModel(neDetail.get().getNeIp(), EndPointConstant.START_SYSTEM_INFO_SERVICE);
                        break;
                    case EndPointConstant.STOP_SYSTEM_INFO_SERVICE:
                        sendCommandToEndpointModel = new SendCommandToEndpointModel(neDetail.get().getNeIp(), EndPointConstant.STOP_SYSTEM_INFO_SERVICE);
                        break;
                    case EndPointConstant.START_FIREWALL_SERVICE:
                        sendCommandToEndpointModel = new SendCommandToEndpointModel(neDetail.get().getNeIp(), EndPointConstant.START_FIREWALL_SERVICE);
                        break;
                    case EndPointConstant.STOP_FIREWALL_SERVICE:
                        sendCommandToEndpointModel = new SendCommandToEndpointModel(neDetail.get().getNeIp(), EndPointConstant.STOP_FIREWALL_SERVICE);
                        break;
                    case EndPointConstant.START_SWITCH_AND_ROUTER_INFO_SERVICE:
                        sendCommandToEndpointModel = new SendCommandToEndpointModel(neDetail.get().getNeIp(), EndPointConstant.START_SWITCH_AND_ROUTER_INFO_SERVICE);
                        break;
                    case EndPointConstant.STOP_SWITCH_AND_ROUTER_INFO_SERVICE:
                        sendCommandToEndpointModel = new SendCommandToEndpointModel(neDetail.get().getNeIp(), EndPointConstant.STOP_SWITCH_AND_ROUTER_INFO_SERVICE);
                        break;
                    case EndPointConstant.START_UPS_INFO_SERVICE:
                        sendCommandToEndpointModel = new SendCommandToEndpointModel(neDetail.get().getNeIp(), EndPointConstant.START_UPS_INFO_SERVICE);
                        break;
                    case EndPointConstant.STOP_UPS_INFO_SERVICE:
                        sendCommandToEndpointModel = new SendCommandToEndpointModel(neDetail.get().getNeIp(), EndPointConstant.STOP_UPS_INFO_SERVICE);
                        break;
                    default:
                        sendCommandToEndpointModel = null;
                        logger.info("NO SUCH MESSAGE TYPE FOUND!!!");
                }
                webSocketClient.sendMessage(sendCommandToEndpointModel, session);
            }
        }
    }
}
