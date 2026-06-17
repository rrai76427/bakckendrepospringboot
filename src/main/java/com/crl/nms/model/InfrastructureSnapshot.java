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
public class InfrastructureSnapshot {

    String  deviceType;

    Long    alarms;

    Long    devices;

    String  status;

    Long    problematicDevices;

}
