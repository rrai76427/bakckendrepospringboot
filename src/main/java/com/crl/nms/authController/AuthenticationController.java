package com.crl.nms.authController;

import com.crl.nms.authModel.AuthenticationRequest;
import com.crl.nms.authModel.AuthenticationResponse;
import com.crl.nms.authServices.AuthenticationService;
import com.crl.nms.authModel.RegisterRequest;
import com.crl.nms.utility.MessageStringConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

  private final AuthenticationService service;

  private static final Logger logger = LoggerFactory.getLogger(AuthenticationController.class);

  @PostMapping("/register")
  public ResponseEntity<AuthenticationResponse> register(@RequestBody RegisterRequest request) {

    return ResponseEntity.ok(service.register(request));
  }

  @PostMapping("/authenticate")
  public ResponseEntity<AuthenticationResponse> authenticate(@RequestBody AuthenticationRequest request) {

    logger.info("AUTHENTICATION SERVICE !!!");
    try {
      AuthenticationResponse response = service.authenticate(request);
      return ResponseEntity.ok(response);
    } catch (RuntimeException e) {
      System.out.println(e.getMessage());
      return ResponseEntity.status(HttpStatus.OK).body(
              AuthenticationResponse.builder()
                      .type(MessageStringConstants.FAILED)
                      .remarks(MessageStringConstants.INVALID)
                      .build()
      );
    }
  }

  @PostMapping("/logout")
  public ResponseEntity<String> logout(@RequestBody AuthenticationRequest authRequest, HttpServletRequest httpRequest) {

    logger.info("LOGOUT SERVICE !!");
    service.logout(authRequest, httpRequest);
    return ResponseEntity.ok(MessageStringConstants.LOGGED_OUT);
  }

  @PostMapping("/refresh-token")
  public void refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {

    logger.info("REFRESH SERVICE !!");
    service.refreshToken(request, response);
  }
}
