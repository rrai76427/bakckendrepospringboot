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
public class DeviceHddLoadModel {

    String device;

    String deviceType;

    String hddUtilization;
}
