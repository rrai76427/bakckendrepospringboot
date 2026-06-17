package com.crl.nms.connection;

import com.crl.nms.global.Global;
import com.crl.nms.model.KafkaIPModel;
import com.crl.nms.utility.EndPointConstant;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.ClientEndpoint;
import jakarta.websocket.*;
import jakarta.websocket.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 *
 * @author Sneha Prajapati
 */
@Component
@ClientEndpoint
public class WebSocketClient {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger logger = LoggerFactory.getLogger(WebSocketClient.class);

    private Session session;
    @OnOpen
    public void onOpen(Session session) {
        this.session = session;
        logger.info("Connected to WebSocket server");
    }

    @OnMessage
    public void onMessage(String neIp) {

        logger.info("Received clientIp from server: " + neIp);

        KafkaIPModel kafkaIPModel;
        if(Global.KafkaIp != null)
        {
            System.out.println(Global.KafkaIp);
            kafkaIPModel = new KafkaIPModel();
            kafkaIPModel.setKafkaIp(Global.KafkaIp);
            kafkaIPModel.setMessageType(EndPointConstant.SET_KAFKA_IP);
            kafkaIPModel.setClientIp(neIp);
            sendMessage(kafkaIPModel, this.session);
        }
        else{
            logger.error("Error in getting the IP");
        }
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {

        String deviceIp = session.getUserProperties().get("DeviceIp").toString();
        WebSocketUtility.addToMap(deviceIp);
        logger.info("Disconnected from WebSocket server. Reason: " + closeReason.getReasonPhrase());
    }

    @OnError
    public void onError(Throwable e) {

        System.err.println("WebSocket error: " + e.getMessage());
    }

    public void sendMessage(Object messageObject, Session session) {
        try {
            if (session != null && session.isOpen()) {
                logger.info(messageObject.toString());
                String jsonMessage = objectMapper.writeValueAsString(messageObject);
                session.getAsyncRemote().sendText(jsonMessage);
            }
        } catch (Exception e) {
            logger.error("Error sending message to WebSocket server: " + e.getMessage());
        }
    }
}
