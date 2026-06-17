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
public class DeviceTypeFilterRequestModel {

    String limit;

    String offset;

    String neType;

    String groupNo;

    String ipFlg;

    String isSnmpDevice;

    String sortBy;

    String sortOrder;
}
