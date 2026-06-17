package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class EditDeviceTypeModel {

    private String neType;

    private String specificHw;

    private String pollType;

    private String pollingInterval;

    private String snmpPort;

    private String isSnmpDevice;

    private String isRamApplicable;

    private String isCpuApplicable;

    private String isHddApplicable;

    private String isPortApplicable;
}
