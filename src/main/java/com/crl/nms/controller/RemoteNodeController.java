package com.crl.nms.controller;

import com.crl.nms.authModel.AuthenticationResponse;
import com.crl.nms.global.Global;
import com.crl.nms.model.NmsNeDetailModel;
import com.crl.nms.utility.MessageStringConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 *
 * @author Sneha Prajapati
 */

@RestController
@RequestMapping("/NMS_UI_SERVICE/remoteNode")
public class RemoteNodeController {

    @Value(value = "${server.port}")
    private String portAddress;

    private static final Logger logger = LoggerFactory.getLogger(RemoteNodeController.class);

    private Mono<?> makeNextRequest(AuthenticationResponse authenticationResponse, String url) {

        WebClient webClient = WebClient.create();
        String token = authenticationResponse.getAccessToken();
        return webClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .onStatus(RemoteNodeController::is4xxClientError, clientResponse -> Mono.error(new RuntimeException(MessageStringConstants.CLIENT_ERROR)))
                .onStatus(RemoteNodeController::is5xxServerError, clientResponse -> Mono.error(new RuntimeException(MessageStringConstants.SERVER_ERROR)))
                .bodyToMono(Object.class);
    }

    private static boolean is4xxClientError(HttpStatusCode status) {
        return status.is4xxClientError();
    }

    private static boolean is5xxServerError(HttpStatusCode status) {
        return status.is5xxServerError();
    }

    @GetMapping("/getRamUtilLineChart/{neKey}")
    public ResponseEntity<?> getRamUtilLineChart(@PathVariable String neKey) {

        try {
            NmsNeDetailModel neObj = Global.neDetailsViewInfo.get(neKey);
            if (neObj != null) {
                String nodeIp = Global.topoDetailsViewInfo.get(neObj.getNodeId());
                if (nodeIp != null) {
                    logger.info("nodeIp " + nodeIp);
                    String url = "http://" + nodeIp + ":"+portAddress+"/NMS_UI_SERVICE/dashboard/getRamUtilLineChart/" + neKey;
                    logger.info("getRamUtilLineChart remote");
                    AuthenticationResponse authenticationResponse1=Global.ip_managertokenresponse.get(nodeIp);

                    return ResponseEntity.ok(makeNextRequest(authenticationResponse1,url)
                            .switchIfEmpty(Mono.error(new RuntimeException(MessageStringConstants.EMPTY_AUTHENTICATION)))
                            .doOnError(error -> logger.error("Error during authentication: " + error.getMessage()))
                            .block());
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NODE_IP);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NE_DETAIL);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCPUUtilLineChart/{neKey}")
    public ResponseEntity<?> getCPUUtilLineChart(@PathVariable String neKey) {

        try {
            NmsNeDetailModel neObj= Global.neDetailsViewInfo.get(neKey);
            if(neObj!=null) {
                String nodeIp=Global.topoDetailsViewInfo.get(neObj.getNodeId());
                if(nodeIp!=null) {
                    logger.info("nodeIp " + nodeIp);
                    String url = "http://" + nodeIp + ":"+portAddress+"/NMS_UI_SERVICE/dashboard/getCPUUtilLineChart/" + neKey;
                    logger.info("getCPUUtilLineChart remote");
                    AuthenticationResponse authenticationResponse1=Global.ip_managertokenresponse.get(nodeIp);
                    return ResponseEntity.ok(makeNextRequest(authenticationResponse1,url)
                            .switchIfEmpty(Mono.error(new RuntimeException(MessageStringConstants.EMPTY_AUTHENTICATION)))
                            .doOnError(error -> logger.error("Error during authentication: " + error.getMessage()))
                            .block());
                }else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NODE_IP);
                }
            }else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NE_DETAIL);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/updateCPUUtilLineChart/{neKey}")
    public ResponseEntity<?> updateCPUUtilLineChart(@PathVariable String neKey) {

        try {
            NmsNeDetailModel neObj= Global.neDetailsViewInfo.get(neKey);
            if(neObj!=null) {
                String nodeIp=Global.topoDetailsViewInfo.get(neObj.getNodeId());
                if(nodeIp!=null) {
                    logger.info("nodeIp " + nodeIp);
                    String url = "http://" + nodeIp + ":"+portAddress+"/NMS_UI_SERVICE/dashboard/updateCPUUtilLineChart/" + neKey;
                    logger.info("updateCPUUtilLineChart remote");
                    AuthenticationResponse authenticationResponse1=Global.ip_managertokenresponse.get(nodeIp);
                    return ResponseEntity.ok(makeNextRequest(authenticationResponse1,url)
                            .switchIfEmpty(Mono.error(new RuntimeException(MessageStringConstants.EMPTY_AUTHENTICATION)))
                            .doOnError(error -> logger.error("Error during authentication: " + error.getMessage()))
                            .block());
                }else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NODE_IP);
                }
            }else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NE_DETAIL);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/updateRAMUtilLineChart/{neKey}")
    public ResponseEntity<?> updateRAMUtilLineChart(@PathVariable String neKey) {

        try {
            NmsNeDetailModel neObj= Global.neDetailsViewInfo.get(neKey);
            if(neObj!=null) {
                String nodeIp=Global.topoDetailsViewInfo.get(neObj.getNodeId());
                if(nodeIp!=null) {
                    logger.info("nodeIp "+nodeIp);
                    String url = "http://" + nodeIp + ":"+portAddress+"/NMS_UI_SERVICE/dashboard/updateRAMUtilLineChart/" + neKey;
                    logger.info("updateRAMUtilLineChart remote");
                    AuthenticationResponse authenticationResponse1=Global.ip_managertokenresponse.get(nodeIp);
                    return ResponseEntity.ok(makeNextRequest(authenticationResponse1,url)
                            .switchIfEmpty(Mono.error(new RuntimeException(MessageStringConstants.EMPTY_AUTHENTICATION)))
                            .doOnError(error -> logger.error("Error during authentication: " + error.getMessage()))
                            .block());
                }else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NODE_IP);
                }
            }else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NE_DETAIL);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getHDDStackChart/{neKey}")
    public ResponseEntity<?> getHDDStackChart(@PathVariable String neKey) {

        try {
            NmsNeDetailModel neObj= Global.neDetailsViewInfo.get(neKey);
            if(neObj!=null) {
                String nodeIp=Global.topoDetailsViewInfo.get(neObj.getNodeId());
                if(nodeIp!=null) {
                    logger.info("nodeIp "+nodeIp);
                    String url = "http://" + nodeIp + ":"+portAddress+"/NMS_UI_SERVICE/dashboard/getHDDStackChart/" + neKey;
                    logger.info("getHDDStackChart remote");
                    AuthenticationResponse authenticationResponse1=Global.ip_managertokenresponse.get(nodeIp);
                    return ResponseEntity.ok(makeNextRequest(authenticationResponse1,url)
                            .switchIfEmpty(Mono.error(new RuntimeException(MessageStringConstants.EMPTY_AUTHENTICATION)))
                            .doOnError(error -> logger.error("Error during authentication: " + error.getMessage()))
                            .block());
                }else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NODE_IP);
                }
            }else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NE_DETAIL);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCpuUtilInfo/{neKey}")
    public ResponseEntity<?> getCpuUtilInfo(@PathVariable String neKey) {

        try {
            NmsNeDetailModel neObj= Global.neDetailsViewInfo.get(neKey);
            if(neObj!=null) {
                String nodeIp=Global.topoDetailsViewInfo.get(neObj.getNodeId());
                if(nodeIp!=null) {
                    logger.info("nodeIp "+nodeIp);
                    String url = "http://" + nodeIp + ":"+portAddress+"/NMS_UI_SERVICE/dashboard/getCpuUtilInfo/" + neKey;
                    logger.info("getCpuUtilInfo remote");
                    AuthenticationResponse authenticationResponse1=Global.ip_managertokenresponse.get(nodeIp);
                    return ResponseEntity.ok(makeNextRequest(authenticationResponse1,url)
                            .switchIfEmpty(Mono.error(new RuntimeException(MessageStringConstants.EMPTY_AUTHENTICATION)))
                            .doOnError(error -> logger.error("Error during authentication: " + error.getMessage()))
                            .block());
                }else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NODE_IP);
                }
            }else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NE_DETAIL);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getRamUtilInfo/{neKey}")
    public ResponseEntity<?> getRamUtilInfo(@PathVariable String neKey) {

        try {
            NmsNeDetailModel neObj= Global.neDetailsViewInfo.get(neKey);
            if(neObj!=null) {
                String nodeIp=Global.topoDetailsViewInfo.get(neObj.getNodeId());
                if(nodeIp!=null) {
                    logger.info("nodeIp "+nodeIp);
                    String url = "http://" + nodeIp + ":"+portAddress+"/NMS_UI_SERVICE/dashboard/getRamUtilInfo/" + neKey;
                    logger.info("getRamUtilInfo remote");
                    AuthenticationResponse authenticationResponse1=Global.ip_managertokenresponse.get(nodeIp);
                    return ResponseEntity.ok(makeNextRequest(authenticationResponse1,url)
                            .switchIfEmpty(Mono.error(new RuntimeException(MessageStringConstants.EMPTY_AUTHENTICATION)))
                            .doOnError(error -> logger.error("Error during authentication: " + error.getMessage()))
                            .block());
                }else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NODE_IP);
                }
            }else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NE_DETAIL);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getHddUtilInfo/{neKey}")
    public ResponseEntity<?> getHddUtilInfo(@PathVariable String neKey) {

        try {
            NmsNeDetailModel neObj= Global.neDetailsViewInfo.get(neKey);
            if(neObj!=null) {
                String nodeIp=Global.topoDetailsViewInfo.get(neObj.getNodeId());
                if(nodeIp!=null) {
                    logger.info("nodeIp "+nodeIp);
                    String url = "http://" + nodeIp + ":"+portAddress+"/NMS_UI_SERVICE/dashboard/getHddUtilInfo/" + neKey;
                    logger.info("getHddUtilInfo remote");
                    AuthenticationResponse authenticationResponse1=Global.ip_managertokenresponse.get(nodeIp);
                    return ResponseEntity.ok(makeNextRequest(authenticationResponse1,url)
                            .switchIfEmpty(Mono.error(new RuntimeException(MessageStringConstants.EMPTY_AUTHENTICATION)))
                            .doOnError(error -> logger.error("Error during authentication: " + error.getMessage()))
                            .block());
                }else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NODE_IP);
                }
            }else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NE_DETAIL);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getdefInfoDetails/{neKey}")
    public ResponseEntity<?> getdefInfoDetails(@PathVariable String neKey) {

        try {
            NmsNeDetailModel neObj= Global.neDetailsViewInfo.get(neKey);
            if(neObj!=null) {
                String nodeIp=Global.topoDetailsViewInfo.get(neObj.getNodeId());
                if(nodeIp!=null) {
                    logger.info("nodeIp "+nodeIp);
                    String url = "http://" + nodeIp + ":"+portAddress+"/NMS_UI_SERVICE/dashboard/getdefInfoDetails/" + neKey;
                    logger.info("getdefInfoDetails remote");
                    AuthenticationResponse authenticationResponse1=Global.ip_managertokenresponse.get(nodeIp);
                    return ResponseEntity.ok(makeNextRequest(authenticationResponse1,url)
                            .switchIfEmpty(Mono.error(new RuntimeException(MessageStringConstants.EMPTY_AUTHENTICATION)))
                            .doOnError(error -> logger.error("Error during authentication: " + error.getMessage()))
                            .block());
                }else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NODE_IP);
                }
            }else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NE_DETAIL);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getUserProcInfo/{neKey}")
    public ResponseEntity<?> getUserProcInfo(@PathVariable String neKey) {

        try {
            NmsNeDetailModel neObj= Global.neDetailsViewInfo.get(neKey);
            if(neObj!=null) {
                String nodeIp=Global.topoDetailsViewInfo.get(neObj.getNodeId());
                if(nodeIp!=null) {
                    logger.info("nodeIp "+nodeIp);
                    String url = "http://" + nodeIp + ":"+portAddress+"/NMS_UI_SERVICE/dashboard/getUserProcInfo/" + neKey;
                    logger.info("getUserProcInfo remote");
                    AuthenticationResponse authenticationResponse1=Global.ip_managertokenresponse.get(nodeIp);
                    return ResponseEntity.ok(makeNextRequest(authenticationResponse1,url)
                            .switchIfEmpty(Mono.error(new RuntimeException(MessageStringConstants.EMPTY_AUTHENTICATION)))
                            .doOnError(error -> logger.error("Error during authentication: " + error.getMessage()))
                            .block());
                }else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NODE_IP);
                }
            }else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NE_DETAIL);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getCriticalProcInfo/{neKey}")
    public ResponseEntity<?> getCriticalProcInfo(@PathVariable String neKey) {

        try {
            NmsNeDetailModel neObj= Global.neDetailsViewInfo.get(neKey);
            if(neObj!=null) {
                String nodeIp=Global.topoDetailsViewInfo.get(neObj.getNodeId());
                if(nodeIp!=null) {
                    logger.info("nodeIp "+nodeIp);
                    String url = "http://" + nodeIp + ":"+portAddress+"/NMS_UI_SERVICE/dashboard/getCriticalProcInfo/" + neKey;
                    logger.info("getCriticalProcInfo remote");
                    AuthenticationResponse authenticationResponse1=Global.ip_managertokenresponse.get(nodeIp);
                    return ResponseEntity.ok(makeNextRequest(authenticationResponse1,url)
                            .switchIfEmpty(Mono.error(new RuntimeException(MessageStringConstants.EMPTY_AUTHENTICATION)))
                            .doOnError(error -> logger.error("Error during authentication: " + error.getMessage()))
                            .block());
                }else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NODE_IP);
                }
            }else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NULL_NE_DETAIL);
            }
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
