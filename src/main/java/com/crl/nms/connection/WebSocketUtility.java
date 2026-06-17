package com.crl.nms.connection;

import com.crl.nms.databases.NmsLevel;
import com.crl.nms.databases.NmsNeDetail;
import com.crl.nms.global.Global;
import com.crl.nms.model.KafkaIPModel;
import com.crl.nms.model.WebSocketStatusModel;
import com.crl.nms.repository.NmsLevelRepo;
import com.crl.nms.repository.NmsNeDetailRepo;
import com.crl.nms.services.ConfigurationService;
import com.crl.nms.utility.AppConstant;
import com.crl.nms.utility.EndPointConstant;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.ContainerProvider;
import jakarta.websocket.Session;
import jakarta.websocket.WebSocketContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author Sneha Prajapati
 */

@Component
public class WebSocketUtility {

    @Value("${client.port}")
    private String clientPort;

    @Autowired
    NmsNeDetailRepo neDetailRepo;

    @Autowired
    NmsLevelRepo nmsLevelRepo;

    @Autowired
    ConfigurationService configurationService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger logger = LoggerFactory.getLogger(WebSocketUtility.class);

    public static void addToMap(String deviceIp) {

        if (Global.webSocketStatusModelMap_Disconnected.containsKey(deviceIp)) {
            Global.webSocketStatusModelMap_Disconnected.get(deviceIp).setStatus(AppConstant.DISCONNECTED + "");
        } else {
            WebSocketStatusModel webSocketStatusModel = new WebSocketStatusModel();
            webSocketStatusModel.setStatus(AppConstant.DISCONNECTED + "");
            webSocketStatusModel.setNeIp(deviceIp);
            Global.webSocketStatusModelMap_Disconnected.put(webSocketStatusModel.getNeIp(), webSocketStatusModel);
        }
    }

    private WebSocketStatusModel containsIp(String neIp) {

        if (Global.webSocketStatusModelMap_Disconnected.containsKey(neIp)) {
            return Global.webSocketStatusModelMap_Disconnected.get(neIp);
        }
        return null;
    }

    public void connectToWebSocketServer(String neIp) {

        WebSocketStatusModel webSocketModel = containsIp(neIp);
        String websocketServerUrl = "ws://" + neIp.trim() + ":" + clientPort;
        if (webSocketModel == null) {
            webSocketModel = new WebSocketStatusModel();
        }
        try {
            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            URI uri = new URI(websocketServerUrl);
            Session session = container.connectToServer(WebSocketClient.class, uri);
            KafkaIPModel  kafkaIPModel = new KafkaIPModel();

            kafkaIPModel.setKafkaIp(Global.KafkaIp);
            kafkaIPModel.setMessageType(EndPointConstant.SET_KAFKA_IP);
            kafkaIPModel.setClientIp(neIp);
            String jsonMessage = objectMapper.writeValueAsString(kafkaIPModel);
            session.getBasicRemote().sendText(jsonMessage);
            session.getUserProperties().put("DeviceIp", neIp);
            webSocketModel.setStatus(AppConstant.CONNECTED + "");

            logger.info("connected to ip " + neIp);
            if (containsIp(webSocketModel.getNeIp()) != null) {
                Global.webSocketStatusModelMap_Disconnected.remove(webSocketModel.getNeIp());
                Global.webSocketStatusModelMap_Connected.put(webSocketModel.getNeIp(), session);
                if (!Global.deviceIpHealthMap.containsKey(webSocketModel.getNeIp()) ||
                        Global.deviceIpHealthMap.get(webSocketModel.getNeIp()).equals(AppConstant.DISCONNECTED)) {
                    Global.deviceIpHealthMap.put(webSocketModel.getNeIp(), AppConstant.CONNECTED);
                }
            }
        } catch (Exception e) {
            webSocketModel.setNeIp(neIp);
            webSocketModel.setStatus(AppConstant.DISCONNECTED + "");
            Global.webSocketStatusModelMap_Disconnected.put(webSocketModel.getNeIp(), webSocketModel);
            Global.webSocketStatusModelMap_Connected.remove(webSocketModel.getNeIp());
            if (!Global.deviceIpHealthMap.containsKey(webSocketModel.getNeIp()) ||
                    Global.deviceIpHealthMap.get(webSocketModel.getNeIp()).equals(AppConstant.CONNECTED)) {
                configurationService.handleNeProcessHealthUpdate(webSocketModel.getNeIp(), AppConstant.DISCONNECTED);
                Global.deviceIpHealthMap.put(webSocketModel.getNeIp(), AppConstant.DISCONNECTED);
            }
            Thread.currentThread().interrupt();
        }
    }

    public void createNeDetailThread() {

        ExecutorService executorService = Executors.newCachedThreadPool();
        List<Short> neTypeList = new ArrayList<>();
        neTypeList.add(AppConstant.WORKSTATION);
        neTypeList.add(AppConstant.SERVER);
        List<NmsLevel> nmsLevelList = nmsLevelRepo.findAll();
        List<NmsNeDetail> neDetailList = neDetailRepo.findByNeTypeNeTypeInAndNodeId(neTypeList, nmsLevelList.get(0).getNmsLevelPK().getNodeId());
        for (NmsNeDetail nmsNeDetail : neDetailList) {
            if (!nmsNeDetail.getNeIp().isEmpty()) {
                executorService.submit(() -> connectToWebSocketServer(nmsNeDetail.getNeIp()));
            }
        }
    }

    public void checkWebSocketStatus() {

        try {
            ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(50);
            scheduler.scheduleAtFixedRate(() -> {
                for (Map.Entry<String, WebSocketStatusModel> entry : Global.webSocketStatusModelMap_Disconnected.entrySet()) {
                    WebSocketStatusModel statusModel = entry.getValue();
                    Thread checkThread = new Thread(() -> {
                        connectToWebSocketServer(entry.getKey());
                        if (statusModel.getStatus().equals(AppConstant.CONNECTED + "")) {
                            Global.webSocketStatusModelMap_Disconnected.remove(entry.getKey());
                        }
                    });
                    checkThread.start();
                }
                System.out.println("\n---------------[WebSocketUtility] socket status update----------------");
                System.out.println("Total connected sockets: " + Global.webSocketStatusModelMap_Connected.size());
                System.out.println("Total disconnected sockets: " + Global.webSocketStatusModelMap_Disconnected.size());
                System.out.println("\n");
            }, 5, 5, TimeUnit.SECONDS);
        } catch (Exception ex) {
            logger.error(ex.getMessage());
        }
    }
}
