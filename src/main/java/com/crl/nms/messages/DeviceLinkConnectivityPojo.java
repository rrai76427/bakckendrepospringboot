package com.crl.nms.messages;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author Satwik Anmol
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DeviceLinkConnectivityPojo {

    private String destinationNekey;

    private String destinationNeName;

    private Long destinationPort;

    private String destinationNeIp;

    private String sourceNekey;

    private String sourceNeName;

    private Long sourcePort;

    private String sourceNeIp;
}
