package com.crl.nms.controller;

import com.crl.nms.messages.TerminalSSHConnection;
import com.crl.nms.model.TerminalSSHResponse;
import com.crl.nms.utility.MessageStringConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 *
 * @author Sneha Prajapati
 */

@RestController
@RequestMapping("/NMS_UI_SERVICE/terminal")
public class TerminalSSHController {


    @Value(value = "${socketio.ip}")
    private String SocketIOAddress;

    @Value(value = "${socketio.port}")
    private String SocketIOPort;

    private Mono<?> makeNextRequestPost(String url, Object message) {

        WebClient webClient = WebClient.create();
        return webClient.post()
                .uri(url)
                .body(BodyInserters.fromValue(message))
                .retrieve()
                .onStatus(TerminalSSHController::is4xxClientError, clientResponse -> Mono.error(new RuntimeException(MessageStringConstants.CLIENT_ERROR)))
                .onStatus(TerminalSSHController::is5xxServerError, clientResponse -> Mono.error(new RuntimeException(MessageStringConstants.SERVER_ERROR)))
                .bodyToMono(Object.class);
    }
    private static boolean is4xxClientError(HttpStatusCode status) {

        return status.is4xxClientError();
    }

    private static boolean is5xxServerError(HttpStatusCode status) {

        return status.is5xxServerError();
    }

    @PostMapping(value = "/onConnect", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> onConnect(@RequestBody TerminalSSHConnection message) {

        try {
            TerminalSSHResponse returnData = new TerminalSSHResponse(MessageStringConstants.CONNECTED, "");
            String url = "http://" + SocketIOAddress + ":"+SocketIOPort+"/NMS_UI_SERVICE/terminal/onConnectSSH";
            return ResponseEntity.ok(makeNextRequestPost(url,message)
                    .switchIfEmpty(Mono.error(new RuntimeException(MessageStringConstants.EMPTY_AUTHENTICATION)))
                    .doOnError(error -> System.err.println("Error during authentication: " + error.getMessage()))
                    .block());
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
