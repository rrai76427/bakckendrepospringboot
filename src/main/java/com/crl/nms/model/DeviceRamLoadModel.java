package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Satwik Anmol
 */
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceRamLoadModel {

    String processName;

    String device;

    String deviceType;

    String ramUtilization;
}
