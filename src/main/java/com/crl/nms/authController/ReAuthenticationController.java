package com.crl.nms.authController;

import com.crl.nms.authServices.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;

@RestController
@RequestMapping("/api/v1/reauth")
@RequiredArgsConstructor
public class ReAuthenticationController {

    private final AuthenticationService service;

    private static final Logger logger = LoggerFactory.getLogger(ReAuthenticationController.class);

    @PostMapping("/reauthenticate")
    public void reauthenticate(HttpServletRequest request, HttpServletResponse response) throws IOException {

        logger.info("RE-AUTHENTICATE SERVICE !!");
        service.reauthenticateToken(request, response);
    }
}
