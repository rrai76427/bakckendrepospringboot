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
public class FilterDeviceModel {

    String fromDownTime;

    String toDownTime;

    String fromUpTime;

    String toUpTime;

    String deviceIp;

    String deviceName;

    String deviceType;

    String nodeId;

    String status;

    String limit;

    String offset;

    String sortBy;

    String sortOrder;

}
