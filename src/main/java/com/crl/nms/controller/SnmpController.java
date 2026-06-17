package com.crl.nms.controller;

import com.crl.nms.databases.AuthenticationProtocolEnum;
import com.crl.nms.databases.NmsSnmpEnterPriseDataPK;
import com.crl.nms.databases.PrivacyProtocolEnum;
import com.crl.nms.global.Global;
import com.crl.nms.model.*;
import com.crl.nms.services.KafkaMessage;
import com.crl.nms.services.SnmpServices;
import com.crl.nms.utility.MessageStringConstants;
import com.crl.nms.vo.EmsWebUserVO;
import com.crl.nms.vo.SnmpProfileDetailsDataVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 *
 * @author Sneha Prajapati
 */

@RestController
@RequestMapping("/NMS_UI_SERVICE/snmp")
public class SnmpController {

    @Autowired
    SnmpServices snmpServices;

    @Autowired
    KafkaMessage kafkaMessage;

    @GetMapping("/getIfAdminStatus")
    public ResponseEntity<?> getIfAdminStatus() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfAdminStatus();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfAdminStatusPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfAdminStatusPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfAdminStatusPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfDescription")
    public ResponseEntity<?> getIfDescription() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfDescription();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfDescriptionPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfDescriptionPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfDescriptionPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfIndex")
    public ResponseEntity<?> getIfIndex() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfIndex();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfIndexPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfIndexPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfIndexPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfInDiscards")
    public ResponseEntity<?> getIfInDiscards() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfInDiscards();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfInDiscardsPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfInDiscardsPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfInDiscardsPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfInErrors")
    public ResponseEntity<?> getIfInErrors() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfInErrors();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfInErrorsPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfInErrorsPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfInErrorsPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfInNUcastPkts")
    public ResponseEntity<?> getIfInNUcastPkts() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfInNUcastPkts();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfInNUcastPktsPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfInNUcastPktsPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfInNUcastPktsPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfInOctets")
    public ResponseEntity<?> getIfInOctets() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfInOctets();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfInOctetsPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfInOctetsPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfInOctetsPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfInUcastPkts")
    public ResponseEntity<?> getIfInUcastPkts() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfInUcastPkts();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfInUcastPktsPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfInUcastPktsPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfInUcastPktsPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfInUnknownProtos")
    public ResponseEntity<?> getIfInUnknownProtos() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfInUnknownProtos();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfInUnknownProtosPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfInUnknownProtosPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfInUnknownProtosPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfLastChange")
    public ResponseEntity<?> getIfLastChange() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfLastChange();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfLastChangePage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfLastChangePage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfLastChangePage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfMtu")
    public ResponseEntity<?> getIfMtu() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfMtu();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfMtuPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfMtuPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfMtuPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOperStatus")
    public ResponseEntity<?> getIfOperStatus() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfOperStatus();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOperStatusPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfOperStatusPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfOperStatusPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOutDiscards")
    public ResponseEntity<?> getIfOutDiscards() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfOutDiscards();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOutDiscardsPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfOutDiscardsPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfOutDiscardsPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOutErrors")
    public ResponseEntity<?> getIfOutErrors() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfOutErrors();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOutErrorsPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfOutErrorsPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfOutErrorsPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOutNUcastPkts")
    public ResponseEntity<?> getIfOutNUcastPkts() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfOutNUcastPkts();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOutNUcastPktsPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfOutNUcastPktsPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfOutNUcastPktsPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOutOctets")
    public ResponseEntity<?> getIfOutOctets() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfOutOctets();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOutOctetsPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfOutOctetsPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfOutOctetsPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOutQlen")
    public ResponseEntity<?> getIfOutQlen() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfOutQlen();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOutQlenPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfOutQlenPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfOutQlenPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOutUcastPkts")
    public ResponseEntity<?> getIfOutUcastPkts() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfOutUcastPkts();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfOutUcastPktsPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfOutUcastPktsPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfOutUcastPktsPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfPhysAddress")
    public ResponseEntity<?> getIfPhysAddress() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfPhysAddress();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfPhysAddressPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfPhysAddressPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfPhysAddressPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfSpecific")
    public ResponseEntity<?> getIfSpecific() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfSpecific();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfSpecificPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfSpecificPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfSpecificPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfSpeed")
    public ResponseEntity<?> getIfSpeed() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfSpeed();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfSpeedPage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfSpeedPage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfSpeedPage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfType")
    public ResponseEntity<?> getIfType() {

        try {
            List<SnmpDetailsModel> returnData = snmpServices.getIfType();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getIfTypePage/{pageNo}/{totalItem}")
    public  ResponseEntity<?> getIfTypePage(@PathVariable Integer pageNo, @PathVariable Integer totalItem) {

        try {
            PageRequest pagerequest = PageRequest.of(pageNo, totalItem);
            List<SnmpDetailsModel> returnData = snmpServices.getIfTypePage(pagerequest);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getPortCount/{nekey}")
    public  ResponseEntity<?> getPortCount(@PathVariable String nekey) {

        try {
            Map<Integer, String> returnData = snmpServices.getPortCount(nekey);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }



    @GetMapping("/getDeviceTypeForBulkSnmpProfile")
    public ResponseEntity<?> getDeviceTypeForBulkSnmpProfile() {

        try {
            Map<String, String> returnData = snmpServices.getDeviceTypeForBulkSnmpProfile();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getSnmpProfile")
    public ResponseEntity<?> getSnmpProfile() {

        try {
            List<ResponseInfoModel> returnData = snmpServices.getSnmpProfile();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/submitAddNEwithSNMPProfile", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitAddNEwithSNMPProfile(@RequestBody AddDeviceModel message, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if(Global.token_user_map.containsKey(token)){
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            snmpServices.submitAddNEwithSNMPProfile(message);
            snmpServices.userLogSNMPProfile(user, message,"Added");
            kafkaMessage.sendMsgToNeHealthSubmitAddNEwithSNMPProfile(message);
            return ResponseEntity.ok(MessageStringConstants.DATA_ADDED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/submitAddNEwithBulkSNMPProfile", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitAddNEwithBulkSNMPProfile(@RequestBody AddDeviceModel message, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if(Global.token_user_map.containsKey(token)){
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            snmpServices.submitAddNEwithBulkSNMPProfile(message);
            snmpServices.userLogSNMPProfile(user, message, "Added");
            kafkaMessage.sendMsgToNeHealthSubmitAddNEwithBulkSNMPProfile(message);
            return ResponseEntity.ok(MessageStringConstants.DATA_ADDED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getSnmpProfileCount")
    public ResponseEntity<?> getSnmpProfileCount() {

        try {
            String returnData = snmpServices.getSnmpProfileCount();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/submitlinkBulkSnmpProfile", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitlinkBulkSnmpProfile(@RequestBody AddLink message, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if(Global.token_user_map.containsKey(token)){
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            snmpServices.submitlinkBulkSnmpProfile(message);
            snmpServices.userLogLinkSNMPProfile(user, message,"Added");
            kafkaMessage.sendMsgToNeHealthSubmitlinkBulkSnmpProfile(message);
            return ResponseEntity.ok(MessageStringConstants.DATA_ADDED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getSnmpDetailsbyProfileId/{snmpType}")
    public ResponseEntity<?> getSnmpDetailsbyProfileId(@PathVariable String snmpType) {

        try {
            AddDeviceModel returnData = snmpServices.getSnmpDetailsbyProfileId(snmpType);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getSnmpDeviceList")
    public ResponseEntity<?> getSnmpDeviceList() {

        try {
            SnmpProfileDetailsDataVO returnData = snmpServices.getSnmpDeviceList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getFilteredSnmpTemplateList", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getFilteredSnmpTemplateList(@RequestBody FilterSnmpModel message) {

        try {
            FetchingTemplateModel<?> returnData = snmpServices.getFilteredSnmpTemplateList(message);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/deleteSnmpProfile/{profileId}")
    public ResponseEntity<?> deleteSnmpProfile(@PathVariable String profileId) {

        try {
            snmpServices.deleteSnmpProfile(profileId);
            return ResponseEntity.ok("Deleted");
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/submitEditNEwithSNMPProfile", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> submitEditNEwithSNMPProfile(@RequestBody AddDeviceModel message, HttpServletRequest request) {

        try {
            String authorizationHeader = request.getHeader("Authorization");
            String token;
            EmsWebUserVO user;
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.substring("Bearer ".length());
                if(Global.token_user_map.containsKey(token)){
                    user = Global.token_user_map.get(token);
                } else {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.UNAUTHORIZED);
                }
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageStringConstants.NO_TOKEN);
            }
            snmpServices.submitEditNEwithSNMPProfile(message);
            snmpServices.userLogSNMPProfile(user, message, "Edited");
            kafkaMessage.sendMsgToNeHealthSubmitEditNEwithSNMPProfile(message);
            return ResponseEntity.ok(MessageStringConstants.DATA_UPDATED);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/validateEditProfileName")
    public ResponseEntity<?> validateEditProfileName(@RequestParam String snmpNameEditSnmpProfile) {

        try {
            Valid returnData = snmpServices.validateProfileName(snmpNameEditSnmpProfile);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/validateProfileName/{profileName}")
    public ResponseEntity<?> validateProfileName(@PathVariable String profileName) {

        try {
            Valid returnData = snmpServices.validateProfileName(profileName);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/validateEditProfileNamePost/{currentValue}")
    public ResponseEntity<?> validateEditProfileNamePost(@PathVariable String currentValue) {

        try {
            Valid returnData = snmpServices.validateProfileName(currentValue);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/setDefaultSnmpProfileTemplate/{profileId}/{neType}")
    public ResponseEntity<?> setDefaultSnmpProfileTemplate(@PathVariable String profileId, @PathVariable String neType) {

        try {
            ResponseModel returnData = snmpServices.setDefaultSnmpProfileTemplate(profileId, neType);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getAuthenticationProtocolList")
    public ResponseEntity<?> getAuthenticationProtocolList() {

        try {
            List<AuthenticationProtocolEnum> returnData = snmpServices.getAuthenticationProtocolList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/getPrivacyProtocolList")
    public ResponseEntity<?> getPrivacyProtocolList() {

        try {
            List<PrivacyProtocolEnum> returnData = snmpServices.getPrivacyProtocolList();
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @GetMapping("/validateSnmpProfileName/{profileName}")
    public ResponseEntity<?> validateSnmpProfileName(@PathVariable String profileName) {

        try {
            Valid returnData = snmpServices.validateSnmpProfileName(profileName);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/deLinkDeviceSNMP", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> deLinkDeviceSNMP(@RequestBody SnmpProfileDeviceDeLink message) {

        try {
            SnmpProfileDetailsDataVO returnData = snmpServices.deLinkDeviceSNMP(message);
            kafkaMessage.sendMsgToBackendForDeLinkSNMP(returnData);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }

    @PostMapping(value = "/getEnterpriseTableInfoByKey", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> getEnterpriseTableInfoByKey(@RequestBody EnterpriseTableInfoRequestModel message) {

        try {
            Map<String, Object> returnData = snmpServices.getEnterpriseTableInfoByKey(message);
            kafkaMessage.sendMsgToBackendForDeLinkSNMP(returnData);
            return ResponseEntity.ok(returnData);
        } catch (Exception ex) {
            String errorMessage = MessageStringConstants.ERROR_OCCURRED + ex.getMessage();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
        }
    }
}
