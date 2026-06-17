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
public class DeviceConnectivityRequest {

    private String destinationNekey;

    private Long destinationPort;

    private String sourceNekey;

    private Long sourcePort;
}
