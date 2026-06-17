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
public class DeviceTimelineInfoModel {

    String receivingDateTime;

    String deviceName;

    String healthStatus;

    String healthStatusStr;

    String deviceType;

    String deviceStr;

    String deviceDesc;
}

