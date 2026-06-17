package com.crl.nms.vo;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SnmpProfileDetailsVO {

    private String snmpVersion;

    private String port;

    private String retries;

    private String timeout;

    private String usernameSNMP;

    private String snmpContext;

    private String authPassphrase;

    private String privacyPassPhrase;

    private String securityType;

    private String authProtocol;

    private String authProtocolStr;

    private String privacyProtocol;

    private String privacyProtocolStr;

    private String community;

    private String profileId;

    private String profileName;

    private Object linked;

    private String deviceType;

    private String deviceTypeStr;

}
