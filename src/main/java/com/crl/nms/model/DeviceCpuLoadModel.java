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
public class DeviceCpuLoadModel {

    String processName;

    String device;

    String deviceType;

    String cpuUtilization;
}
