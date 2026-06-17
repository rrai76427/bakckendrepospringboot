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
public class UtilizationInfoModel {

    String device;

    String deviceType;

    String deviceIp;

    String deviceHealth;

    String receivedData;

    String transmittedData;
}
