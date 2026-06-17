package com.crl.nms.model;

import lombok.*;

/**
 *
 * @author Sneha Prajapati
 */

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceAvailabilityModel {

    String device;

    String deviceType;

    String deviceIp;

    String deviceAvailability;

}
