package com.crl.nms.model;

import lombok.*;
import java.util.Map;

/**
 *
 * @author Sneha Prajapati
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SnmpCollectorModel {

    private String snmpVersion;

    private String snmpPort;

    private String snmpRetries;

    private String snmpTimeout;

    private String snmpCommunity;

    private String snmpV3User;

    private String snmpV3Pass;

    private String snmpV3PrivacyPass;

    private String snmpV3AuthProtocol;

    private String snmpV3PrivacyProtocol;

    private String snmpV3Security;

    private String contextName;

    private String profileName;

    private String neIp;

    private String neKey;

    private String isWalk;

    private String trapOid;

    private String paramName;

    private String customParameter;

    private String templateName;

    private String mibDataType;

    private Map<String, String> templateTableData;
}
